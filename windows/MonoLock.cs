// Mono für Windows: zeigt die Web-App und sperrt den PC, solange der Fokus läuft.
// C# 5 / .NET Framework 4.8 – gebaut mit dem csc, der in Windows steckt (windows/build.sh).
//
// Ablauf: Mono ruft MonoAndroid.lock(Ende) auf (gleiche Schnittstelle wie die Android-App).
// Dann: Vollbild über allen Bildschirmen, immer vorne, Windows-Taste / Alt+Tab / Alt+F4 / Strg+Esc gesperrt,
// Task-Manager, Abmelden, Kennwort ändern und Herunterfahren per Richtlinie ausgeblendet, nach Neustart sofort wieder gesperrt.
// Zusätzlich kein Internet (Firewall) und kein Benutzerwechsel – über den Helfer (siehe Helper).
// Die Restzeit läuft über eine Stoppuhr, nicht über die Uhrzeit – Uhr verstellen hilft nicht.
//
// Milder: MonoAndroid.block(Ende) sperrt nur ablenkende Seiten (hosts-Datei) bis zum Ende der Fokuszeit, der PC bleibt benutzbar.
// Beides erledigt ein Helfer mit Systemrechten, der einmal eingerichtet wird (eine UAC-Abfrage, auch mit getrenntem Admin-Konto).
using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.Linq;
using System.Runtime.InteropServices;
using System.Threading;
using System.Windows.Forms;
using Microsoft.Win32;
using Microsoft.Web.WebView2.Core;
using Microsoft.Web.WebView2.WinForms;

static class Program {
    [STAThread]
    static int Main(string[] args) {
        if (args.Length > 0 && args[0] == "--setup") return Helper.RunSetup();     // einmalig mit Adminrechten: Helfer einrichten
        if (args.Length > 0 && args[0] == "--helper") return Helper.RunHelper();   // als SYSTEM: hosts-Datei und Firewall
        if (args.Length > 0 && (args[0] == "--net" || args[0] == "--block")) return 0;   // Aufrufe älterer Versionen
        bool first;
        using (var m = new Mutex(true, "MonoLock.UI", out first)) {
            if (!first) return 0;   // läuft schon
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            Application.Run(new MainForm());
        }
        return 0;
    }
}

/// <summary>Zustand der Sperre auf der Platte – überlebt Absturz und Neustart.</summary>
static class LockState {
    public static readonly string Dir = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "MonoLock");
    public static readonly string LockFile = Path.Combine(Dir, "lock.txt");        // gibt es nur während der Sperre: Restzeit in ms
    static readonly string PolicyFile = Path.Combine(Dir, "policies.txt");         // frühere Werte der Richtlinien
    const string RunKey = @"Software\Microsoft\Windows\CurrentVersion\Run";
    const string Sys = @"Software\Microsoft\Windows\CurrentVersion\Policies\System";
    const string Exp = @"Software\Microsoft\Windows\CurrentVersion\Policies\Explorer";
    // Strg+Alt+Entf-Bildschirm: kein Task-Manager, kein Abmelden, kein Kennwort ändern; kein Herunterfahren
    static readonly string[][] Policies = {
        new[] { Sys, "DisableTaskMgr" }, new[] { Sys, "DisableChangePassword" },
        new[] { Exp, "NoLogoff" }, new[] { Exp, "NoClose" },
    };

    public static long ReadLeft() {
        try { return File.Exists(LockFile) ? long.Parse(File.ReadAllText(LockFile).Trim()) : 0; } catch { return 0; }
    }
    public static void WriteLeft(long ms) {
        Directory.CreateDirectory(Dir);
        File.WriteAllText(LockFile, ms.ToString());
    }

    public static void Apply(long leftMs) {
        Directory.CreateDirectory(Dir);
        if (!File.Exists(PolicyFile)) {   // nur einmal sichern – sonst würden nach einem Neustart unsere eigenen Werte gesichert
            var lines = new List<string>();
            foreach (var p in Policies) {
                object v = null;
                using (var k = Registry.CurrentUser.OpenSubKey(p[0])) if (k != null) v = k.GetValue(p[1]);
                lines.Add(p[0] + "|" + p[1] + "|" + (v == null ? "-" : v.ToString()));
            }
            File.WriteAllLines(PolicyFile, lines);
        }
        foreach (var p in Policies) Quiet(() => { using (var k = Registry.CurrentUser.CreateSubKey(p[0])) k.SetValue(p[1], 1, RegistryValueKind.DWord); });
        // nach einem Neustart sofort wieder da
        Quiet(() => { using (var k = Registry.CurrentUser.CreateSubKey(RunKey)) k.SetValue("MonoLock", "\"" + Application.ExecutablePath + "\""); });
        WriteLeft(leftMs);
    }

    public static void Release() {
        Quiet(() => File.Delete(LockFile));
        Helper.Clear(Helper.NetFile);   // der Helfer merkt das und gibt Internet und Benutzerwechsel frei
        if (File.Exists(PolicyFile)) {
            foreach (var line in File.ReadAllLines(PolicyFile)) {
                var f = line.Split('|');
                if (f.Length != 3) continue;
                Quiet(() => {
                    using (var k = Registry.CurrentUser.CreateSubKey(f[0])) {
                        if (f[2] == "-") k.DeleteValue(f[1], false);
                        else k.SetValue(f[1], int.Parse(f[2]), RegistryValueKind.DWord);
                    }
                });
            }
            Quiet(() => File.Delete(PolicyFile));
        }
        Quiet(() => { using (var k = Registry.CurrentUser.CreateSubKey(RunKey)) k.DeleteValue("MonoLock", false); });
    }

    public static void Quiet(Action a) { try { a(); } catch { } }
}

/// <summary>
/// Helfer mit Systemrechten für „Seiten sperren“ (hosts-Datei) und den Internet-Block der Sperre (Firewall, kein Benutzerwechsel).
/// Wird einmal eingerichtet (eine UAC-Abfrage, --setup): Kopie nach C:\Program Files\MonoLock (nur Admins dürfen dort schreiben)
/// und Aufgabe „MonoLockHelper“, die beim Hochfahren als SYSTEM startet und dauerhaft läuft (--helper).
/// Mono schreibt nur kleine Dateien nach C:\ProgramData\MonoLock – so klappt es auch, wenn das Admin-Konto ein anderes ist als das eigene.
/// </summary>
static class Helper {
    public const string Version = "4";
    public static readonly string Shared = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.CommonApplicationData), "MonoLock");
    public static readonly string BlockFile = Path.Combine(Shared, "block.txt");   // Ende von „Seiten sperren“ (Unix-Zeit in ms)
    public static readonly string SitesFile = Path.Combine(Shared, "sites.txt");   // welche Seiten (Kürzel und eigene Namen durch Komma getrennt, leer/fehlt = alle)
    public static readonly string NetFile = Path.Combine(Shared, "net.txt");       // Ende des Internet-Blocks der Sperre (Unix-Zeit in ms)
    static readonly string Beat = Path.Combine(Shared, "helper.txt");             // Lebenszeichen: Version, Zeit, Seiten gesperrt (0/1)
    static readonly string InstallDir = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles), "MonoLock");
    static readonly string SaveFile = Path.Combine(InstallDir, "hklm.txt");       // früherer Wert von HideFastUserSwitching
    const string Task = "MonoLockHelper", Rule = "MonoLock Fokus";
    const string Hklm = @"SOFTWARE\Microsoft\Windows\CurrentVersion\Policies\System";
    const long MaxAhead = 3 * 3600 * 1000L;   // weiter in der Zukunft liegende Enden gelten nicht (Sicherung)
    const string Begin = "# MonoLock Anfang – wird nach der Fokuszeit entfernt", End = "# MonoLock Ende";
    static readonly string Hosts = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.System), @"drivers\etc\hosts");
    // Je Seite: Kürzel (wie in Mono, SITES; gleiche wie android/…/BlockVpn.java GROUPS) und Namen. Die hosts-Datei kennt keine Platzhalter,
    // darum je Seite die üblichen Unterseiten. Eigene Seiten aus sites.txt nimmt der Helfer nur als reine Namen (Valid), höchstens 100, nur als 0.0.0.0.
    static readonly string[][] Groups = {
        new[] { "yt", "youtube.com", "youtu.be", "youtube-nocookie.com", "music.youtube.com", "youtubei.googleapis.com", "youtube.googleapis.com", "i.ytimg.com", "s.ytimg.com" },
        new[] { "twitch", "twitch.tv", "gql.twitch.tv", "usher.ttvnw.net" },
        new[] { "kick", "kick.com" },
        new[] { "netflix", "netflix.com" },
        new[] { "prime", "primevideo.com" },
        new[] { "disney", "disneyplus.com" },
        new[] { "insta", "instagram.com" },
        new[] { "fb", "facebook.com", "fb.com" },
        new[] { "threads", "threads.net", "threads.com" },
        new[] { "tiktok", "tiktok.com" },
        new[] { "x", "x.com", "api.x.com", "twitter.com", "api.twitter.com", "mobile.twitter.com" },
        new[] { "reddit", "reddit.com", "old.reddit.com", "redd.it" },
        new[] { "snap", "snapchat.com" },
        new[] { "pin", "pinterest.com" },
        new[] { "9gag", "9gag.com" },
    };
    static readonly System.Text.RegularExpressions.Regex Name = new System.Text.RegularExpressions.Regex(@"^(?=.{4,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z0-9-]{2,63}\z");
    /// <summary>Eigene Seite: nur ein reiner Name wie spiegel.de (gleiche Regel wie siteHost in Mono und BlockVpn.valid auf Android)</summary>
    public static bool Valid(string d) { return d.Length <= 253 && Name.IsMatch(d) && !d.All(c => char.IsDigit(c) || c == '.'); }
    static string AllIds() { return string.Join(",", Groups.Select(g => g[0])); }
    static string ReadSites() { try { return File.Exists(SitesFile) ? File.ReadAllText(SitesFile).Trim() : ""; } catch { return ""; } }

    public static long Now() { return (long)(DateTime.UtcNow - new DateTime(1970, 1, 1, 0, 0, 0, DateTimeKind.Utc)).TotalMilliseconds; }
    static long ReadEnd(string f) {
        try { return File.Exists(f) ? long.Parse(File.ReadAllText(f).Trim()) : 0; } catch { return 0; }
    }
    static bool Active(string f) { long e = ReadEnd(f), n = Now(); return e > n && e <= n + MaxAhead; }

    /* ---------- Seite von Mono (normales Konto) ---------- */

    /// <summary>Seiten für „Seiten sperren“ eintragen. Läuft schon eine Sperre, kommen sie nur dazu (nie weniger, wie beim Ende). "" = alle.</summary>
    public static void RequestSites(string ids) {
        string old = Active(BlockFile) ? ReadSites() : null;
        if (ids == "") ids = AllIds();
        if (old == "") old = AllIds();
        var set = new SortedSet<string>(StringComparer.Ordinal);
        foreach (var id in (ids + "," + (old ?? "")).Split(',')) if (id.Trim() != "") set.Add(id.Trim());
        string list = string.Join(",", set);
        LockState.Quiet(() => { Directory.CreateDirectory(Shared); File.WriteAllText(SitesFile, list); });
    }

    /// <summary>Ende eintragen (bei „Seiten sperren“ nur verlängern) und dafür sorgen, dass der Helfer läuft.</summary>
    public static void Request(string file, long end, bool onlyExtend) {
        LockState.Quiet(() => {
            if (!onlyExtend || ReadEnd(file) < end) { Directory.CreateDirectory(Shared); File.WriteAllText(file, end.ToString()); }
        });
        if (!Alive()) Setup();
    }
    public static void Clear(string file) { LockState.Quiet(() => File.Delete(file)); }

    /// <summary>Läuft der Helfer in der passenden Version? (schreibt alle 2 s sein Lebenszeichen)</summary>
    public static bool Alive() { return BeatField(0) == Version && Now() - Parse(BeatField(1)) < 15000; }
    public static bool SitesBlocked() { return Alive() && BeatField(2) == "1"; }
    static string BeatField(int i) {
        try { var f = File.ReadAllText(Beat).Trim().Split(' '); return f.Length > i ? f[i] : ""; } catch { return ""; }
    }
    static long Parse(string s) { long v; return long.TryParse(s, out v) ? v : 0; }

    /// <summary>Einrichtung mit Adminrechten starten (UAC-Abfrage) und warten, bis der Helfer läuft. false = abgelehnt oder fehlgeschlagen.</summary>
    static bool Setup() {
        try {
            var p = Process.Start(new ProcessStartInfo(Application.ExecutablePath, "--setup") { UseShellExecute = true, Verb = "runas", WindowStyle = ProcessWindowStyle.Hidden });
            p.WaitForExit(60000);
        } catch { return false; }
        for (int i = 0; i < 20 && !Alive(); i++) Thread.Sleep(500);
        return Alive();
    }

    /* ---------- Einrichtung (--setup, mit Adminrechten) ---------- */

    public static int RunSetup() {
        Sh("schtasks", "/end /tn " + Task);
        Thread.Sleep(1500);
        string src = Path.GetDirectoryName(Application.ExecutablePath);
        if (!string.Equals(Path.GetFullPath(src).TrimEnd('\\'), Path.GetFullPath(InstallDir).TrimEnd('\\'), StringComparison.OrdinalIgnoreCase)) {
            Directory.CreateDirectory(InstallDir);
            foreach (var f in Directory.GetFiles(src)) {
                string to = Path.Combine(InstallDir, Path.GetFileName(f));
                for (int i = 0; i < 10; i++) { try { File.Copy(f, to, true); break; } catch { Thread.Sleep(500); } }   // alter Helfer gibt die Datei gleich frei
            }
        }
        Directory.CreateDirectory(Shared);
        Sh("icacls", "\"" + Shared + "\" /grant *S-1-5-32-545:(OI)(CI)M");   // alle Benutzer dürfen hier schreiben
        Sh("schtasks", "/delete /f /tn MonoBlock");     // Reste älterer Versionen
        Sh("schtasks", "/delete /f /tn MonoLockNet");
        string xml = Path.Combine(Path.GetTempPath(), "MonoLockHelper.xml");
        File.WriteAllText(xml, TaskXml(Path.Combine(InstallDir, "MonoLock.exe")), System.Text.Encoding.Unicode);
        Sh("schtasks", "/create /f /tn " + Task + " /xml \"" + xml + "\"");
        LockState.Quiet(() => File.Delete(xml));
        return Sh("schtasks", "/run /tn " + Task);
    }

    // Beim Hochfahren als SYSTEM, auch im Akkubetrieb, ohne Zeitlimit; nach einem Absturz neu starten
    static string TaskXml(string exe) {
        return "<?xml version=\"1.0\" encoding=\"UTF-16\"?>\r\n" +
            "<Task version=\"1.2\" xmlns=\"http://schemas.microsoft.com/windows/2004/02/mit/task\">" +
            "<RegistrationInfo><Description>Mono: sperrt während der Fokuszeit ablenkende Seiten</Description></RegistrationInfo>" +
            "<Triggers><BootTrigger><Enabled>true</Enabled></BootTrigger></Triggers>" +
            "<Principals><Principal id=\"Author\"><UserId>S-1-5-18</UserId><RunLevel>HighestAvailable</RunLevel></Principal></Principals>" +
            "<Settings><MultipleInstancesPolicy>IgnoreNew</MultipleInstancesPolicy><DisallowStartIfOnBatteries>false</DisallowStartIfOnBatteries>" +
            "<StopIfGoingOnBatteries>false</StopIfGoingOnBatteries><ExecutionTimeLimit>PT0S</ExecutionTimeLimit><StartWhenAvailable>true</StartWhenAvailable>" +
            "<RestartOnFailure><Interval>PT1M</Interval><Count>999</Count></RestartOnFailure><Enabled>true</Enabled></Settings>" +
            "<Actions Context=\"Author\"><Exec><Command>" + System.Security.SecurityElement.Escape(exe) + "</Command><Arguments>--helper</Arguments></Exec></Actions></Task>";
    }

    /* ---------- Helfer (--helper, als SYSTEM, läuft dauerhaft) ---------- */

    public static int RunHelper() {
        bool first;
        using (var m = new Mutex(true, @"Global\MonoLock.Helper", out first)) {
            if (!first) return 0;
            bool sites = false, net = false;
            string ids = "";
            SetSites(false, ""); SetNet(false);   // Reste von vorher (Absturz, Ausschalten mitten in der Sperre) aufräumen
            for (int n = 0; ; n++) {
                bool ws = Active(BlockFile), wn = Active(NetFile);
                string wi = ws ? ReadSites() : "";
                if (ws != sites || wi != ids || (ws && n % 5 == 0)) { SetSites(ws, wi); sites = ws; ids = wi; }   // neue Auswahl sofort, sonst alle 10 s nachsehen, ob die Einträge noch da sind
                if (wn != net) { SetNet(wn); net = wn; }
                if (!ws) Tidy(BlockFile);
                if (!wn) Tidy(NetFile);
                LockState.Quiet(() => File.WriteAllText(Beat, Version + " " + Now() + " " + (sites ? "1" : "0")));
                Thread.Sleep(2000);
            }
        }
    }
    static void Tidy(string f) { if (File.Exists(f) && ReadEnd(f) <= Now()) LockState.Quiet(() => File.Delete(f)); }

    /// <summary>Eigenen Abschnitt in der hosts-Datei setzen (nur die ausgewählten Seiten, "" = alle) oder entfernen; der Rest der Datei bleibt, wie er ist.</summary>
    static void SetSites(bool on, string ids) {
        LockState.Quiet(() => {
            var lines = new List<string>(File.Exists(Hosts) ? File.ReadAllLines(Hosts) : new string[0]);
            int b = lines.IndexOf(Begin), e = lines.IndexOf(End);
            bool has = b >= 0 && e > b;
            var want = new List<string>();
            if (on) {
                var pick = new HashSet<string>(ids.Split(','));
                want.Add(Begin);
                var names = new List<string>();
                foreach (var g in Groups) if (ids == "" || pick.Contains(g[0])) names.AddRange(g.Skip(1));
                names.AddRange(pick.Where(d => d.Contains('.') && Valid(d)).OrderBy(d => d, StringComparer.Ordinal).Take(100));
                foreach (var d in names.Distinct()) {
                    want.Add("0.0.0.0 " + d);
                    if (d.Split('.').Length == 2) { want.Add("0.0.0.0 www." + d); want.Add("0.0.0.0 m." + d); }
                }
                want.Add(End);
            }
            if (has ? want.SequenceEqual(lines.GetRange(b, e - b + 1)) : !on) return;   // steht schon so da
            if (has) lines.RemoveRange(b, e - b + 1);
            lines.AddRange(want);
            var attr = File.GetAttributes(Hosts);
            if ((attr & FileAttributes.ReadOnly) != 0) File.SetAttributes(Hosts, attr & ~FileAttributes.ReadOnly);
            File.WriteAllLines(Hosts, lines, new System.Text.UTF8Encoding(false));
            if ((attr & FileAttributes.ReadOnly) != 0) File.SetAttributes(Hosts, attr);
            Sh("ipconfig", "/flushdns");
        });
    }

    /// <summary>Internet-Block der Sperre: Firewall-Regel gegen jeden ausgehenden Verkehr, kein Benutzerwechsel.</summary>
    static void SetNet(bool on) {
        Sh("netsh", "advfirewall firewall delete rule name=\"" + Rule + "\"");
        if (on) {
            Sh("netsh", "advfirewall firewall add rule name=\"" + Rule + "\" dir=out action=block enable=yes profile=any");
            if (!File.Exists(SaveFile)) LockState.Quiet(() => {
                object v = null;
                using (var k = Registry.LocalMachine.OpenSubKey(Hklm)) if (k != null) v = k.GetValue("HideFastUserSwitching");
                File.WriteAllText(SaveFile, v == null ? "-" : v.ToString());
            });
            LockState.Quiet(() => { using (var k = Registry.LocalMachine.CreateSubKey(Hklm)) k.SetValue("HideFastUserSwitching", 1, RegistryValueKind.DWord); });
        } else if (File.Exists(SaveFile)) {
            var old = File.ReadAllText(SaveFile).Trim();
            LockState.Quiet(() => {
                using (var k = Registry.LocalMachine.CreateSubKey(Hklm)) {
                    if (old == "-") k.DeleteValue("HideFastUserSwitching", false);
                    else k.SetValue("HideFastUserSwitching", int.Parse(old), RegistryValueKind.DWord);
                }
            });
            LockState.Quiet(() => File.Delete(SaveFile));
        }
    }

    static int Sh(string exe, string args) {
        try {
            var p = Process.Start(new ProcessStartInfo(exe, args) { CreateNoWindow = true, UseShellExecute = false, WindowStyle = ProcessWindowStyle.Hidden });
            p.WaitForExit(15000);
            return p.HasExited ? p.ExitCode : -1;
        } catch { return -1; }
    }
}

class MainForm : Form {
    const string Url = "https://moritz249.github.io/startpage/";
    const string Host = "moritz249.github.io";
    const long MaxMs = 125 * 60000L;   // Mono erlaubt höchstens 120 Min. Fokus

    // Gleiche Schnittstelle wie die Android-App, damit Mono nichts Neues lernen muss
    const string Shim = @"(() => {
  if (window.MonoAndroid) return;
  window.__monoUntil = 0;
  window.MonoAndroid = {
    lock: e => window.chrome.webview.postMessage('lock:' + Math.round(e)),
    block: e => window.chrome.webview.postMessage('block:' + Math.round(e)),
    blockSites: (e, s) => window.chrome.webview.postMessage('block:' + Math.round(e) + ':' + String(s).replace(/[^a-z0-9.,-]/g, '')),
    siteApi: () => 2,
    lockedUntil: () => window.__monoUntil > Date.now() ? window.__monoUntil : 0,
    bar: () => {}, isOwner: () => false, releaseOwner: () => false, pc: true
  };
})();";

    readonly WebView2 web = new WebView2();
    readonly System.Windows.Forms.Timer tick = new System.Windows.Forms.Timer();
    readonly List<Form> blackouts = new List<Form>();
    Stopwatch watch;          // läuft während der Sperre
    long leftAtStart;         // Restzeit beim Start der Stoppuhr
    bool locked;
    int saveCount;
    Rectangle normalBounds;

    public MainForm() {
        Text = "Mono";
        BackColor = Color.FromArgb(0xfa, 0xfa, 0xf9);
        LockState.Quiet(() => Icon = Icon.ExtractAssociatedIcon(Application.ExecutablePath));
        StartPosition = FormStartPosition.CenterScreen;
        Size = new Size(1200, 820);
        WindowState = FormWindowState.Maximized;
        web.Dock = DockStyle.Fill;
        Controls.Add(web);
        tick.Interval = 250;
        tick.Tick += OnTick;
        Load += OnLoad;
        FormClosing += (s, e) => { if (locked && e.CloseReason != CloseReason.WindowsShutDown) e.Cancel = true; };
    }

    async void OnLoad(object sender, EventArgs e) {
        long left = LockState.ReadLeft();
        if (left > 0) EnterLock(left); else LockState.Release();   // Reste einer alten Sperre aufräumen
        try {
            var env = await CoreWebView2Environment.CreateAsync(null, Path.Combine(LockState.Dir, "WebView2"));
            await web.EnsureCoreWebView2Async(env);
        } catch (Exception ex) {
            MessageBox.Show("Mono braucht die WebView2-Runtime von Microsoft.\n\n" + ex.Message, "Mono");
            return;
        }
        var cw = web.CoreWebView2;
        cw.Settings.AreDevToolsEnabled = false;
        cw.Settings.IsStatusBarEnabled = false;
        await cw.AddScriptToExecuteOnDocumentCreatedAsync(Shim);
        cw.WebMessageReceived += OnMessage;
        cw.NavigationCompleted += (s, a) => PushState();
        cw.NavigationStarting += (s, a) => {
            Uri u;
            if (!Uri.TryCreate(a.Uri, UriKind.Absolute, out u) || u.Host == Host) return;
            a.Cancel = true;   // fremde Seiten nie in der App – und während der Sperre gar nicht
            OpenOutside(u);
        };
        cw.NewWindowRequested += (s, a) => {
            a.Handled = true;
            Uri u;
            if (Uri.TryCreate(a.Uri, UriKind.Absolute, out u)) OpenOutside(u);
        };
        cw.Navigate(Url);
    }

    void OpenOutside(Uri u) {
        if (locked || (u.Scheme != "https" && u.Scheme != "http" && u.Scheme != "mailto")) return;
        LockState.Quiet(() => Process.Start(new ProcessStartInfo(u.AbsoluteUri) { UseShellExecute = true }));
    }

    void OnMessage(object sender, CoreWebView2WebMessageReceivedEventArgs a) {
        string m;
        try { m = a.TryGetWebMessageAsString(); } catch { return; }
        if (m == null) return;
        long end;
        if (m.StartsWith("block:")) {   // block:Ende oder block:Ende:yt,x,… (ausgewählte Seiten)
            var parts = m.Substring(6).Split(':');
            if (!long.TryParse(parts[0], out end)) return;
            long l = end - Helper.Now();
            if (l <= 1000 || l > MaxMs) return;
            string ids = parts.Length > 1 ? parts[1] : "";
            new Thread(() => {   // UAC und Warten können dauern – nicht im Fenster-Thread
                Helper.RequestSites(ids);
                Helper.Request(Helper.BlockFile, end, true);
                bool ok = false;
                for (int i = 0; i < 10 && !(ok = Helper.SitesBlocked()); i++) Thread.Sleep(500);
                BeginInvoke((Action)(() => Js(ok ? "window.monoBlockOk && monoBlockOk(" + end + ")" : "window.monoBlockFailed && monoBlockFailed()")));
            }) { IsBackground = true }.Start();
            return;
        }
        if (!m.StartsWith("lock:") || locked) return;   // läuft schon: weder verkürzen noch verlängern
        if (!long.TryParse(m.Substring(5), out end)) return;
        long left = end - (long)(DateTime.UtcNow - new DateTime(1970, 1, 1, 0, 0, 0, DateTimeKind.Utc)).TotalMilliseconds;
        if (left <= 1000 || left > MaxMs) return;
        LockState.Apply(left);
        EnterLock(left);
    }

    void Js(string code) { if (web.CoreWebView2 != null) LockState.Quiet(() => web.CoreWebView2.ExecuteScriptAsync(code)); }

    long LeftMs() { return locked ? Math.Max(0, leftAtStart - watch.ElapsedMilliseconds) : 0; }

    void EnterLock(long left) {
        if (locked) return;
        locked = true;
        leftAtStart = left;
        watch = Stopwatch.StartNew();
        normalBounds = WindowState == FormWindowState.Normal ? Bounds : RestoreBounds;
        KeyBlock.Hook(true);
        long netEnd = Helper.Now() + left;   // kein Internet bis zum Ende (auch nach einem Neustart); beim ersten Mal UAC-Abfrage zum Einrichten
        new Thread(() => Helper.Request(Helper.NetFile, netEnd, false)) { IsBackground = true }.Start();
        SetThreadExecutionState(ES_CONTINUOUS | ES_DISPLAY_REQUIRED | ES_SYSTEM_REQUIRED);   // Display bleibt an
        BackColor = Color.Black;
        FormBorderStyle = FormBorderStyle.None;
        WindowState = FormWindowState.Normal;
        var screen = Screen.FromControl(this);
        Bounds = screen.Bounds;
        TopMost = true;
        foreach (var s in Screen.AllScreens) {   // weitere Bildschirme: schwarz
            if (s.DeviceName == screen.DeviceName) continue;
            var f = new Form { FormBorderStyle = FormBorderStyle.None, BackColor = Color.Black, ShowInTaskbar = false, StartPosition = FormStartPosition.Manual, Bounds = s.Bounds, TopMost = true };
            f.FormClosing += (o, e) => { if (locked && e.CloseReason != CloseReason.WindowsShutDown) e.Cancel = true; };
            f.Show(this);
            blackouts.Add(f);
        }
        Activate();
        tick.Start();
        PushState();
    }

    void ExitLock() {
        if (!locked) return;
        locked = false;
        tick.Stop();
        KeyBlock.Hook(false);
        SetThreadExecutionState(ES_CONTINUOUS);
        LockState.Release();
        foreach (var f in blackouts) f.Close();
        blackouts.Clear();
        TopMost = false;
        FormBorderStyle = FormBorderStyle.Sizable;
        BackColor = Color.FromArgb(0xfa, 0xfa, 0xf9);
        Bounds = normalBounds.Width > 0 ? normalBounds : new Rectangle(100, 100, 1200, 820);
        WindowState = FormWindowState.Maximized;
        PushState();
        // Wecker: Fokus ist um
        LockState.Quiet(() => {
            var wav = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.Windows), @"Media\Alarm01.wav");
            if (File.Exists(wav)) new System.Media.SoundPlayer(wav).Play(); else System.Media.SystemSounds.Exclamation.Play();
        });
        Activate();
    }

    void OnTick(object sender, EventArgs e) {
        if (!locked) return;
        long left = LeftMs();
        if (left <= 0) { ExitLock(); return; }
        if (++saveCount % 20 == 0) LockState.Quiet(() => LockState.WriteLeft(left));   // alle 5 s: Restzeit für Neustart merken
        if (saveCount % 4 == 0) PushState();
        // immer vorne: holt sich den Fokus zurück, falls ein anderes Fenster ihn bekommt
        IntPtr fg = GetForegroundWindow();
        if (fg != Handle && !blackouts.Exists(f => f.Handle == fg)) {
            keybd_event(0x12, 0, 0, UIntPtr.Zero); keybd_event(0x12, 0, 2, UIntPtr.Zero);   // Alt kurz – sonst verweigert Windows SetForegroundWindow
            SetForegroundWindow(Handle);
            TopMost = true;
        }
    }

    void PushState() {
        if (web.CoreWebView2 == null) return;
        string js = locked ? "window.__monoUntil = Date.now() + " + LeftMs() + ";" : "window.__monoUntil = 0;";
        LockState.Quiet(() => web.CoreWebView2.ExecuteScriptAsync(js + " window.monoLockChanged && monoLockChanged();"));
    }

    const uint ES_CONTINUOUS = 0x80000000, ES_SYSTEM_REQUIRED = 0x1, ES_DISPLAY_REQUIRED = 0x2;
    [DllImport("kernel32.dll")] static extern uint SetThreadExecutionState(uint flags);
    [DllImport("user32.dll")] static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] static extern void keybd_event(byte vk, byte scan, uint flags, UIntPtr extra);

    /// <summary>Tastatur-Haken: Windows-Taste, Alt+Tab, Alt+Esc, Alt+F4, Alt+Leertaste, Strg+Esc, Strg+Umschalt+Esc schlucken. Tippen geht weiter.</summary>
    static class KeyBlock {
        delegate IntPtr Proc(int code, IntPtr w, IntPtr l);
        static readonly Proc proc = OnKey;   // Referenz halten, sonst räumt der GC den Haken weg
        static IntPtr hook = IntPtr.Zero;

        public static void Hook(bool on) {
            if (on && hook == IntPtr.Zero) hook = SetWindowsHookEx(13, proc, GetModuleHandle(null), 0);
            else if (!on && hook != IntPtr.Zero) { UnhookWindowsHookEx(hook); hook = IntPtr.Zero; }
        }

        static IntPtr OnKey(int code, IntPtr w, IntPtr l) {
            if (code >= 0) {
                int vk = Marshal.ReadInt32(l), flags = Marshal.ReadInt32(l, 8);
                bool alt = (flags & 0x20) != 0, ctrl = (GetAsyncKeyState(0x11) & 0x8000) != 0;
                if (vk == 0x5B || vk == 0x5C) return (IntPtr)1;                                            // Windows-Tasten
                if (alt && (vk == 0x09 || vk == 0x1B || vk == 0x73 || vk == 0x20)) return (IntPtr)1;      // Alt+Tab/Esc/F4/Leertaste
                if (ctrl && vk == 0x1B) return (IntPtr)1;                                                  // Strg+Esc, Strg+Umschalt+Esc
                if (vk == 0x5F || vk == 0xA6 || vk == 0xA7 || vk == 0xAC) return (IntPtr)1;               // Schlafen, Browser-/Start-Tasten
            }
            return CallNextHookEx(hook, code, w, l);
        }

        [DllImport("user32.dll")] static extern IntPtr SetWindowsHookEx(int id, Proc fn, IntPtr mod, uint thread);
        [DllImport("user32.dll")] static extern bool UnhookWindowsHookEx(IntPtr h);
        [DllImport("user32.dll")] static extern IntPtr CallNextHookEx(IntPtr h, int code, IntPtr w, IntPtr l);
        [DllImport("user32.dll")] static extern short GetAsyncKeyState(int vk);
        [DllImport("kernel32.dll", CharSet = CharSet.Unicode)] static extern IntPtr GetModuleHandle(string name);
    }
}
