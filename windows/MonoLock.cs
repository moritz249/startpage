// Mono für Windows: zeigt die Web-App und sperrt den PC, solange der Fokus läuft.
// C# 5 / .NET Framework 4.8 – gebaut mit dem csc, der in Windows steckt (windows/build.sh).
//
// Ablauf: Mono ruft MonoAndroid.lock(Ende) auf (gleiche Schnittstelle wie die Android-App).
// Dann: Vollbild über allen Bildschirmen, immer vorne, Windows-Taste / Alt+Tab / Alt+F4 / Strg+Esc gesperrt,
// Task-Manager, Abmelden, Kennwort ändern und Herunterfahren per Richtlinie ausgeblendet, nach Neustart sofort wieder gesperrt.
// Mit Adminrechten (eine UAC-Abfrage) zusätzlich: kein Internet (Firewall) und kein Benutzerwechsel.
// Die Restzeit läuft über eine Stoppuhr, nicht über die Uhrzeit – Uhr verstellen hilft nicht.
using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.Runtime.InteropServices;
using System.Threading;
using System.Windows.Forms;
using Microsoft.Win32;
using Microsoft.Web.WebView2.Core;
using Microsoft.Web.WebView2.WinForms;

static class Program {
    [STAThread]
    static int Main(string[] args) {
        if (args.Length > 0 && args[0] == "--net") return NetLock.Run();   // erhöhter Helfer für Internet und Benutzerwechsel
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
        Quiet(() => File.Delete(LockFile));   // der Helfer merkt das und gibt Internet und Benutzerwechsel frei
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

/// <summary>Läuft mit Adminrechten, solange gesperrt ist: Firewall-Regel gegen jeden ausgehenden Verkehr, kein Benutzerwechsel.</summary>
static class NetLock {
    const string Rule = "MonoLock Fokus";
    const string Task = "MonoLockNet";
    const string Hklm = @"SOFTWARE\Microsoft\Windows\CurrentVersion\Policies\System";
    static readonly string SaveFile = Path.Combine(LockState.Dir, "hklm.txt");

    public static int Run() {
        if (!File.Exists(LockState.LockFile)) { Cleanup(); return 0; }   // z. B. nach Neustart, Sperre schon vorbei
        Sh("netsh", "advfirewall firewall delete rule name=\"" + Rule + "\"");
        Sh("netsh", "advfirewall firewall add rule name=\"" + Rule + "\" dir=out action=block enable=yes profile=any");
        if (!File.Exists(SaveFile)) {
            object v = null;
            using (var k = Registry.LocalMachine.OpenSubKey(Hklm)) if (k != null) v = k.GetValue("HideFastUserSwitching");
            File.WriteAllText(SaveFile, v == null ? "-" : v.ToString());
        }
        LockState.Quiet(() => { using (var k = Registry.LocalMachine.CreateSubKey(Hklm)) k.SetValue("HideFastUserSwitching", 1, RegistryValueKind.DWord); });
        // Neustart während der Sperre: bei der Anmeldung wieder starten (mit Adminrechten, ohne Abfrage)
        Sh("schtasks", "/create /f /tn " + Task + " /sc onlogon /rl highest /tr \"\\\"" + Application.ExecutablePath + "\\\" --net\"");
        var sw = Stopwatch.StartNew();
        while (File.Exists(LockState.LockFile) && sw.Elapsed.TotalHours < 3) Thread.Sleep(2000);   // 3 Std.: Sicherung, falls Mono abstürzt
        Cleanup();
        return 0;
    }

    static void Cleanup() {
        Sh("netsh", "advfirewall firewall delete rule name=\"" + Rule + "\"");
        if (File.Exists(SaveFile)) {
            var old = File.ReadAllText(SaveFile).Trim();
            LockState.Quiet(() => {
                using (var k = Registry.LocalMachine.CreateSubKey(Hklm)) {
                    if (old == "-") k.DeleteValue("HideFastUserSwitching", false);
                    else k.SetValue("HideFastUserSwitching", int.Parse(old), RegistryValueKind.DWord);
                }
            });
            LockState.Quiet(() => File.Delete(SaveFile));
        }
        Sh("schtasks", "/delete /f /tn " + Task);
    }

    static void Sh(string exe, string args) {
        LockState.Quiet(() => {
            var p = Process.Start(new ProcessStartInfo(exe, args) { CreateNoWindow = true, UseShellExecute = false, WindowStyle = ProcessWindowStyle.Hidden });
            p.WaitForExit(15000);
        });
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
        if (m == null || !m.StartsWith("lock:") || locked) return;   // läuft schon: weder verkürzen noch verlängern
        long end;
        if (!long.TryParse(m.Substring(5), out end)) return;
        long left = end - (long)(DateTime.UtcNow - new DateTime(1970, 1, 1, 0, 0, 0, DateTimeKind.Utc)).TotalMilliseconds;
        if (left <= 1000 || left > MaxMs) return;
        LockState.Apply(left);
        StartNetHelper();   // UAC-Abfrage; abgelehnt = Sperre ohne Internet-Block
        EnterLock(left);
    }

    void StartNetHelper() {
        try {
            Process.Start(new ProcessStartInfo(Application.ExecutablePath, "--net") { UseShellExecute = true, Verb = "runas", WindowStyle = ProcessWindowStyle.Hidden });
        } catch { }
    }

    long LeftMs() { return locked ? Math.Max(0, leftAtStart - watch.ElapsedMilliseconds) : 0; }

    void EnterLock(long left) {
        if (locked) return;
        locked = true;
        leftAtStart = left;
        watch = Stopwatch.StartNew();
        normalBounds = WindowState == FormWindowState.Normal ? Bounds : RestoreBounds;
        KeyBlock.Hook(true);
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
