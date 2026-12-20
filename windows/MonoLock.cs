// Mono for Windows: shows the web app and locks the PC while focus is running.
// C# 5 / .NET Framework 4.8 – built with the csc that ships with Windows (windows/build.sh).
//
// Flow: Mono calls MonoAndroid.lock(end) (same bridge as the Android app).
// Then: full screen across all monitors, always on top, Windows key / Alt+Tab / Alt+F4 / Ctrl+Esc blocked,
// Task Manager, sign-out, password change and shutdown hidden via policy, locked again right after a restart.
// Additionally no internet (firewall) and no user switching – via the helper (see Helper).
// The remaining time runs on a stopwatch, not the wall clock – changing the clock doesn't help.
//
// Milder: MonoAndroid.block(end) blocks only distracting sites (hosts file) until the end of focus; the PC stays usable.
// Both are handled by a helper with system rights that is set up once (one UAC prompt, also with a separate admin account).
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
        if (args.Length > 0 && args[0] == "--setup") return Helper.RunSetup();     // once, with admin rights: set up the helper
        if (args.Length > 0 && args[0] == "--helper") return Helper.RunHelper();   // as SYSTEM: hosts file and firewall
        if (args.Length > 0 && (args[0] == "--net" || args[0] == "--block")) return 0;   // calls from older versions
        bool first;
        using (var m = new Mutex(true, "MonoLock.UI", out first)) {
            if (!first) return 0;   // already running
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            Application.Run(new MainForm());
        }
        return 0;
    }
}

/// <summary>Lock state on disk – survives crashes and restarts.</summary>
static class LockState {
    public static readonly string Dir = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "MonoLock");
    public static readonly string LockFile = Path.Combine(Dir, "lock.txt");        // exists only during the lock: remaining time in ms
    static readonly string PolicyFile = Path.Combine(Dir, "policies.txt");         // previous policy values
    const string RunKey = @"Software\Microsoft\Windows\CurrentVersion\Run";
    const string Sys = @"Software\Microsoft\Windows\CurrentVersion\Policies\System";
    const string Exp = @"Software\Microsoft\Windows\CurrentVersion\Policies\Explorer";
    // Ctrl+Alt+Del screen: no Task Manager, no sign-out, no password change; no shutdown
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
        if (!File.Exists(PolicyFile)) {   // back up only once – otherwise our own values would be backed up after a restart
            var lines = new List<string>();
            foreach (var p in Policies) {
                object v = null;
                using (var k = Registry.CurrentUser.OpenSubKey(p[0])) if (k != null) v = k.GetValue(p[1]);
                lines.Add(p[0] + "|" + p[1] + "|" + (v == null ? "-" : v.ToString()));
            }
            File.WriteAllLines(PolicyFile, lines);
        }
        foreach (var p in Policies) Quiet(() => { using (var k = Registry.CurrentUser.CreateSubKey(p[0])) k.SetValue(p[1], 1, RegistryValueKind.DWord); });
        // back right away after a restart
        Quiet(() => { using (var k = Registry.CurrentUser.CreateSubKey(RunKey)) k.SetValue("MonoLock", "\"" + Application.ExecutablePath + "\""); });
        WriteLeft(leftMs);
    }

    public static void Release() {
        Quiet(() => File.Delete(LockFile));
        Helper.Clear(Helper.NetFile);   // the helper notices and releases internet and user switching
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
/// Helper with system rights for “block sites” (hosts file) and the lock's internet block (firewall, no user switching).
/// Set up once (one UAC prompt, --setup): copy to C:\Program Files\MonoLock (only admins may write there)
/// and the task “MonoLockHelper”, which starts at boot as SYSTEM and keeps running (--helper).
/// Mono only writes small files to C:\ProgramData\MonoLock – so it also works when the admin account differs from your own.
/// </summary>
static class Helper {
    public const string Version = "4";
    public static readonly string Shared = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.CommonApplicationData), "MonoLock");
    public static readonly string BlockFile = Path.Combine(Shared, "block.txt");   // end of “block sites” (Unix time in ms)
    public static readonly string SitesFile = Path.Combine(Shared, "sites.txt");   // which sites (comma-separated short codes and custom domains, empty/missing = all)
    public static readonly string NetFile = Path.Combine(Shared, "net.txt");       // end of the lock's internet block (Unix time in ms)
    static readonly string Beat = Path.Combine(Shared, "helper.txt");             // heartbeat: version, time, sites blocked (0/1)
    static readonly string InstallDir = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles), "MonoLock");
    static readonly string SaveFile = Path.Combine(InstallDir, "hklm.txt");       // previous value of HideFastUserSwitching
    const string Task = "MonoLockHelper", Rule = "MonoLock Fokus";
    const string Hklm = @"SOFTWARE\Microsoft\Windows\CurrentVersion\Policies\System";
    const long MaxAhead = 3 * 3600 * 1000L;   // end times further in the future don't count (safeguard)
    const string Begin = "# MonoLock Anfang – wird nach der Fokuszeit entfernt", End = "# MonoLock Ende";
    static readonly string Hosts = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.System), @"drivers\etc\hosts");
    // Per site: short code (as in Mono, SITES; same as android/…/BlockVpn.java GROUPS) and domains. The hosts file has no wildcards,
    // so each site lists the usual subdomains. Custom sites from sites.txt are accepted only as plain domains (Valid), at most 100, only as 0.0.0.0.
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
    /// <summary>Custom site: only a plain domain like spiegel.de (same rule as siteHost in Mono and BlockVpn.valid on Android)</summary>
    public static bool Valid(string d) { return d.Length <= 253 && Name.IsMatch(d) && !d.All(c => char.IsDigit(c) || c == '.'); }
    static string AllIds() { return string.Join(",", Groups.Select(g => g[0])); }
    static string ReadSites() { try { return File.Exists(SitesFile) ? File.ReadAllText(SitesFile).Trim() : ""; } catch { return ""; } }

    public static long Now() { return (long)(DateTime.UtcNow - new DateTime(1970, 1, 1, 0, 0, 0, DateTimeKind.Utc)).TotalMilliseconds; }
    static long ReadEnd(string f) {
        try { return File.Exists(f) ? long.Parse(File.ReadAllText(f).Trim()) : 0; } catch { return 0; }
    }
    static bool Active(string f) { long e = ReadEnd(f), n = Now(); return e > n && e <= n + MaxAhead; }

    /* ---------- Mono's side (normal account) ---------- */

    /// <summary>Write the sites for “block sites”. If a block is already running, they are only added (never fewer, like the end time). "" = all.</summary>
    public static void RequestSites(string ids) {
        string old = Active(BlockFile) ? ReadSites() : null;
        if (ids == "") ids = AllIds();
        if (old == "") old = AllIds();
        var set = new SortedSet<string>(StringComparer.Ordinal);
        foreach (var id in (ids + "," + (old ?? "")).Split(',')) if (id.Trim() != "") set.Add(id.Trim());
        string list = string.Join(",", set);
        LockState.Quiet(() => { Directory.CreateDirectory(Shared); File.WriteAllText(SitesFile, list); });
    }

    /// <summary>Write the end time (for “block sites” only extend it) and make sure the helper is running.</summary>
    public static void Request(string file, long end, bool onlyExtend) {
        LockState.Quiet(() => {
            if (!onlyExtend || ReadEnd(file) < end) { Directory.CreateDirectory(Shared); File.WriteAllText(file, end.ToString()); }
        });
        if (!Alive()) Setup();
    }
    public static void Clear(string file) { LockState.Quiet(() => File.Delete(file)); }

    /// <summary>Is the helper running in the right version? (writes its heartbeat every 2 s)</summary>
    public static bool Alive() { return BeatField(0) == Version && Now() - Parse(BeatField(1)) < 15000; }
    public static bool SitesBlocked() { return Alive() && BeatField(2) == "1"; }
    static string BeatField(int i) {
        try { var f = File.ReadAllText(Beat).Trim().Split(' '); return f.Length > i ? f[i] : ""; } catch { return ""; }
    }
    static long Parse(string s) { long v; return long.TryParse(s, out v) ? v : 0; }

    /// <summary>Start the setup with admin rights (UAC prompt) and wait until the helper runs. false = declined or failed.</summary>
    static bool Setup() {
        try {
            var p = Process.Start(new ProcessStartInfo(Application.ExecutablePath, "--setup") { UseShellExecute = true, Verb = "runas", WindowStyle = ProcessWindowStyle.Hidden });
            p.WaitForExit(60000);
        } catch { return false; }
        for (int i = 0; i < 20 && !Alive(); i++) Thread.Sleep(500);
        return Alive();
    }

    /* ---------- Setup (--setup, with admin rights) ---------- */

    public static int RunSetup() {
        Sh("schtasks", "/end /tn " + Task);
        Thread.Sleep(1500);
        string src = Path.GetDirectoryName(Application.ExecutablePath);
        if (!string.Equals(Path.GetFullPath(src).TrimEnd('\\'), Path.GetFullPath(InstallDir).TrimEnd('\\'), StringComparison.OrdinalIgnoreCase)) {
            Directory.CreateDirectory(InstallDir);
            foreach (var f in Directory.GetFiles(src)) {
                string to = Path.Combine(InstallDir, Path.GetFileName(f));
                for (int i = 0; i < 10; i++) { try { File.Copy(f, to, true); break; } catch { Thread.Sleep(500); } }   // the old helper releases the file shortly
            }
        }
        Directory.CreateDirectory(Shared);
        Sh("icacls", "\"" + Shared + "\" /grant *S-1-5-32-545:(OI)(CI)M");   // all users may write here
        Sh("schtasks", "/delete /f /tn MonoBlock");     // leftovers from older versions
        Sh("schtasks", "/delete /f /tn MonoLockNet");
        string xml = Path.Combine(Path.GetTempPath(), "MonoLockHelper.xml");
        File.WriteAllText(xml, TaskXml(Path.Combine(InstallDir, "MonoLock.exe")), System.Text.Encoding.Unicode);
        Sh("schtasks", "/create /f /tn " + Task + " /xml \"" + xml + "\"");
        LockState.Quiet(() => File.Delete(xml));
        return Sh("schtasks", "/run /tn " + Task);
    }

    // at boot as SYSTEM, also on battery, no time limit; restart after a crash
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

    /* ---------- Helper (--helper, as SYSTEM, runs permanently) ---------- */

    public static int RunHelper() {
        bool first;
        using (var m = new Mutex(true, @"Global\MonoLock.Helper", out first)) {
            if (!first) return 0;
            bool sites = false, net = false;
            string ids = "";
            SetSites(false, ""); SetNet(false);   // clean up leftovers (crash, power-off in the middle of a lock)
            for (int n = 0; ; n++) {
                bool ws = Active(BlockFile), wn = Active(NetFile);
                string wi = ws ? ReadSites() : "";
                if (ws != sites || wi != ids || (ws && n % 5 == 0)) { SetSites(ws, wi); sites = ws; ids = wi; }   // new selection immediately, otherwise check every 10 s that the entries are still there
                if (wn != net) { SetNet(wn); net = wn; }
                if (!ws) Tidy(BlockFile);
                if (!wn) Tidy(NetFile);
                LockState.Quiet(() => File.WriteAllText(Beat, Version + " " + Now() + " " + (sites ? "1" : "0")));
                Thread.Sleep(2000);
            }
        }
    }
    static void Tidy(string f) { if (File.Exists(f) && ReadEnd(f) <= Now()) LockState.Quiet(() => File.Delete(f)); }

    /// <summary>Set our own section in the hosts file (only the selected sites, "" = all) or remove it; the rest of the file stays as it is.</summary>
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
            if (has ? want.SequenceEqual(lines.GetRange(b, e - b + 1)) : !on) return;   // already like this
            if (has) lines.RemoveRange(b, e - b + 1);
            lines.AddRange(want);
            var attr = File.GetAttributes(Hosts);
            if ((attr & FileAttributes.ReadOnly) != 0) File.SetAttributes(Hosts, attr & ~FileAttributes.ReadOnly);
            File.WriteAllLines(Hosts, lines, new System.Text.UTF8Encoding(false));
            if ((attr & FileAttributes.ReadOnly) != 0) File.SetAttributes(Hosts, attr);
            Sh("ipconfig", "/flushdns");
        });
    }

    /// <summary>The lock's internet block: firewall rule against all outgoing traffic, no user switching.</summary>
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
    const long MaxMs = 245 * 60000L;   // Mono allows at most 240 min of focus

    // Same bridge as the Android app, so Mono doesn't need to learn anything new
    const string Shim = @"(() => {
  if (window.MonoAndroid) return;
  window.__monoUntil = 0;
  window.MonoAndroid = {
    lock: e => window.chrome.webview.postMessage('lock:' + Math.round(e)),
    block: e => window.chrome.webview.postMessage('block:' + Math.round(e)),
    blockSites: (e, s) => window.chrome.webview.postMessage('block:' + Math.round(e) + ':' + String(s).replace(/[^a-z0-9.,-]/g, '')),
    siteApi: () => 2,
    lockedUntil: () => window.__monoUntil > Date.now() ? window.__monoUntil : 0,
    bar: c => window.chrome.webview.postMessage('bar:' + c), isOwner: () => false, releaseOwner: () => false, pc: true
  };
})();";

    readonly WebView2 web = new WebView2();
    readonly System.Windows.Forms.Timer tick = new System.Windows.Forms.Timer();
    readonly List<Form> blackouts = new List<Form>();
    Stopwatch watch;          // runs during the lock
    long leftAtStart;         // remaining time when the stopwatch started
    bool locked;
    int saveCount;
    Rectangle normalBounds;
    Color bar = Color.FromArgb(0xfa, 0xfa, 0xf9);   // title bar = background colour of the current theme
    static readonly string BarFile = Path.Combine(LockState.Dir, "bar.txt");   // last colour, so the start doesn't flash white

    public MainForm() {
        Text = "Mono";
        LockState.Quiet(() => { Color c; if (TryHex(File.ReadAllText(BarFile), out c)) bar = c; });
        BackColor = bar;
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
        if (left > 0) EnterLock(left); else LockState.Release();   // clean up leftovers of an old lock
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
            if (!Uri.TryCreate(a.Uri, UriKind.Absolute, out u) || (u.Scheme == "https" && u.Host == Host && u.AbsolutePath.StartsWith("/startpage/"))) return;   // only Mono itself, not other pages on the same host
            a.Cancel = true;   // never other sites in the app – and none at all during the lock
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
        if (m.StartsWith("bar:")) {   // theme changed: title bar in the theme colour
            Color c;
            if (!TryHex(m.Substring(4), out c) || c == bar) return;
            bar = c;
            if (!locked) BackColor = c;
            ApplyBar();
            LockState.Quiet(() => { Directory.CreateDirectory(LockState.Dir); File.WriteAllText(BarFile, m.Substring(4).Trim()); });
            return;
        }
        if (m.StartsWith("block:")) {   // block:end or block:end:yt,x,… (selected sites)
            var parts = m.Substring(6).Split(':');
            if (!long.TryParse(parts[0], out end)) return;
            long l = end - Helper.Now();
            if (l <= 1000 || l > MaxMs) return;
            string ids = parts.Length > 1 ? parts[1] : "";
            new Thread(() => {   // UAC and waiting can take a while – not on the UI thread
                Helper.RequestSites(ids);
                Helper.Request(Helper.BlockFile, end, true);
                bool ok = false;
                for (int i = 0; i < 10 && !(ok = Helper.SitesBlocked()); i++) Thread.Sleep(500);
                BeginInvoke((Action)(() => Js(ok ? "window.monoBlockOk && monoBlockOk(" + end + ")" : "window.monoBlockFailed && monoBlockFailed()")));
            }) { IsBackground = true }.Start();
            return;
        }
        if (!m.StartsWith("lock:") || locked) return;   // already running: neither shorten nor extend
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
        long netEnd = Helper.Now() + left;   // no internet until the end (also after a restart); the first time, a UAC prompt for the setup
        new Thread(() => Helper.Request(Helper.NetFile, netEnd, false)) { IsBackground = true }.Start();
        SetThreadExecutionState(ES_CONTINUOUS | ES_DISPLAY_REQUIRED | ES_SYSTEM_REQUIRED);   // screen stays on
        BackColor = Color.Black;
        FormBorderStyle = FormBorderStyle.None;
        WindowState = FormWindowState.Normal;
        var screen = Screen.FromControl(this);
        Bounds = screen.Bounds;
        TopMost = true;
        foreach (var s in Screen.AllScreens) {   // other monitors: black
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
        BackColor = bar;
        Bounds = normalBounds.Width > 0 ? normalBounds : new Rectangle(100, 100, 1200, 820);
        WindowState = FormWindowState.Maximized;
        PushState();
        // alarm: focus is over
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
        if (++saveCount % 20 == 0) LockState.Quiet(() => LockState.WriteLeft(left));   // every 5 s: remember the remaining time for a restart
        if (saveCount % 4 == 0) PushState();
        // always on top: takes focus back if another window gets it
        IntPtr fg = GetForegroundWindow();
        if (fg != Handle && !blackouts.Exists(f => f.Handle == fg)) {
            keybd_event(0x12, 0, 0, UIntPtr.Zero); keybd_event(0x12, 0, 2, UIntPtr.Zero);   // briefly press Alt – otherwise Windows refuses SetForegroundWindow
            SetForegroundWindow(Handle);
            TopMost = true;
        }
    }

    void PushState() {
        if (web.CoreWebView2 == null) return;
        string js = locked ? "window.__monoUntil = Date.now() + " + LeftMs() + ";" : "window.__monoUntil = 0;";
        LockState.Quiet(() => web.CoreWebView2.ExecuteScriptAsync(js + " window.monoLockChanged && monoLockChanged();"));
    }

    // Title bar: colour and text from the theme (Windows 11); dark mode for the buttons (also Windows 10)
    protected override void OnHandleCreated(EventArgs e) { base.OnHandleCreated(e); ApplyBar(); }

    void ApplyBar() {
        if (!IsHandleCreated) return;
        bool dark = bar.R * 0.2126 + bar.G * 0.7152 + bar.B * 0.0722 < 128;
        int on = dark ? 1 : 0;
        int caption = bar.R | bar.G << 8 | bar.B << 16;   // COLORREF: 0x00BBGGRR
        int text = dark ? 0xf9fafa : 0x0a0a0a;
        LockState.Quiet(() => {
            if (DwmSetWindowAttribute(Handle, 20, ref on, 4) != 0) DwmSetWindowAttribute(Handle, 19, ref on, 4);   // DWMWA_USE_IMMERSIVE_DARK_MODE (19 = older Windows 10)
            DwmSetWindowAttribute(Handle, 35, ref caption, 4);   // DWMWA_CAPTION_COLOR
            DwmSetWindowAttribute(Handle, 36, ref text, 4);      // DWMWA_TEXT_COLOR
        });
    }

    static bool TryHex(string s, out Color c) {   // #rgb or #rrggbb
        c = Color.Empty;
        s = (s ?? "").Trim().TrimStart('#');
        if (s.Length == 3) s = new string(new[] { s[0], s[0], s[1], s[1], s[2], s[2] });
        int v;
        if (s.Length != 6 || !int.TryParse(s, System.Globalization.NumberStyles.HexNumber, null, out v)) return false;
        c = Color.FromArgb(v >> 16 & 0xff, v >> 8 & 0xff, v & 0xff);
        return true;
    }

    [DllImport("dwmapi.dll")] static extern int DwmSetWindowAttribute(IntPtr h, int attr, ref int value, int size);
    const uint ES_CONTINUOUS = 0x80000000, ES_SYSTEM_REQUIRED = 0x1, ES_DISPLAY_REQUIRED = 0x2;
    [DllImport("kernel32.dll")] static extern uint SetThreadExecutionState(uint flags);
    [DllImport("user32.dll")] static extern IntPtr GetForegroundWindow();
    [DllImport("user32.dll")] static extern bool SetForegroundWindow(IntPtr h);
    [DllImport("user32.dll")] static extern void keybd_event(byte vk, byte scan, uint flags, UIntPtr extra);

    /// <summary>Keyboard hook: swallow Windows key, Alt+Tab, Alt+Esc, Alt+F4, Alt+Space, Ctrl+Esc, Ctrl+Shift+Esc. Typing still works.</summary>
    static class KeyBlock {
        delegate IntPtr Proc(int code, IntPtr w, IntPtr l);
        static readonly Proc proc = OnKey;   // keep a reference, otherwise the GC collects the hook
        static IntPtr hook = IntPtr.Zero;

        public static void Hook(bool on) {
            if (on && hook == IntPtr.Zero) hook = SetWindowsHookEx(13, proc, GetModuleHandle(null), 0);
            else if (!on && hook != IntPtr.Zero) { UnhookWindowsHookEx(hook); hook = IntPtr.Zero; }
        }

        static IntPtr OnKey(int code, IntPtr w, IntPtr l) {
            if (code >= 0) {
                int vk = Marshal.ReadInt32(l), flags = Marshal.ReadInt32(l, 8);
                bool alt = (flags & 0x20) != 0, ctrl = (GetAsyncKeyState(0x11) & 0x8000) != 0;
                if (vk == 0x5B || vk == 0x5C) return (IntPtr)1;                                            // Windows keys
                if (alt && (vk == 0x09 || vk == 0x1B || vk == 0x73 || vk == 0x20)) return (IntPtr)1;      // Alt+Tab/Esc/F4/Space
                if (ctrl && vk == 0x1B) return (IntPtr)1;                                                  // Ctrl+Esc, Ctrl+Shift+Esc
                if (vk == 0x5F || vk == 0xA6 || vk == 0xA7 || vk == 0xAC) return (IntPtr)1;               // sleep, browser/launch keys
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
