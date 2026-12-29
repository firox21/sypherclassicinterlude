using System;
using System.ComponentModel;
using System.Diagnostics;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Text;
using System.IO;
using System.Net;
using System.Net.Sockets;
using System.Reflection;
using System.Runtime.InteropServices;
using System.Threading;
using System.Windows.Forms;

namespace L2Sypher
{
    public class Settings
    {
        public string Base = "https://files.l2sypher.com/patch/";
        public string Game = "cozycloud910.ddns.net";
        public int Port = 2106;
        public string Website = "https://l2sypher.com";
        public string Register = "https://l2sypher.com/register";
        public string Discord = "https://discord.gg/DStA57YEN4";

        public static Settings Load(string file)
        {
            var s = new Settings();
            foreach (var p in Manifest.ReadSettings(file))
            {
                if (p.Key == "base") s.Base = p.Value;
                if (p.Key == "game") s.Game = p.Value;
                if (p.Key == "port") int.TryParse(p.Value, out s.Port);
                if (p.Key == "website") s.Website = p.Value;
                if (p.Key == "register") s.Register = p.Value;
                if (p.Key == "discord") s.Discord = p.Value;
            }
            return s;
        }
    }

    // The whole window is painted by hand on a 960 x 560 design that follows the screen scaling.
    public class UpdaterForm : Form
    {
        const int W = 960, H = 560;
        static readonly Color Gold = Color.FromArgb(226, 184, 92);
        static readonly Color Purple = Color.FromArgb(124, 76, 196);
        static readonly Color Text1 = Color.FromArgb(236, 232, 245);
        static readonly Color Text2 = Color.FromArgb(152, 145, 172);

        static readonly Rectangle Close_ = new Rectangle(916, 12, 32, 28), Minimize_ = new Rectangle(880, 12, 32, 28);
        static readonly Rectangle SiteButton = new Rectangle(32, 284, 260, 40), Join = new Rectangle(32, 332, 260, 40), Chat = new Rectangle(32, 380, 260, 40);
        static readonly Rectangle Repair = new Rectangle(32, 428, 260, 40);
        static readonly Rectangle Play = new Rectangle(700, 462, 228, 66), Bar = new Rectangle(32, 514, 640, 10);

        readonly string exe = Assembly.GetExecutingAssembly().Location;
        readonly Settings settings;
        readonly Image logo;
        readonly float scale;
        string root, status = "Starting...", news = "Loading news...";
        bool? online;
        double progress;
        bool busy, failed, ready;
        Point hover = new Point(-1, -1);

        public UpdaterForm()
        {
            var folder = Path.GetDirectoryName(exe);
            settings = Settings.Load(Path.Combine(folder, "updater.ini"));
            root = folder;
            using (var stream = Assembly.GetExecutingAssembly().GetManifestResourceStream("logo.png"))
                logo = Image.FromStream(stream);
            using (var g = CreateGraphics()) scale = g.DpiX / 96f;
            Text = "L2 Sypher";
            var icon = Assembly.GetExecutingAssembly().GetManifestResourceStream("app.ico");
            if (icon != null) Icon = new Icon(icon);
            FormBorderStyle = FormBorderStyle.None;
            StartPosition = FormStartPosition.CenterScreen;
            ClientSize = new Size((int)(W * scale), (int)(H * scale));
            DoubleBuffered = true;
        }

        protected override CreateParams CreateParams
        {
            get { var p = base.CreateParams; p.Style |= 0x20000; return p; } // minimize from the taskbar
        }

        protected override void OnShown(EventArgs e)
        {
            base.OnShown(e);
            try { File.Delete(exe + ".old"); } catch (Exception) { }
            Background(CheckServer);
            if (!FindClient()) { Fail("Put this program in your Lineage II client folder."); return; }
            Start(false);
        }

        static bool IsClient(string folder) { return File.Exists(Path.Combine(folder, Path.Combine("system", "L2.exe"))); }

        bool FindClient()
        {
            if (IsClient(root)) return true;
            using (var dialog = new FolderBrowserDialog())
            {
                dialog.Description = "Choose your Lineage II client folder (the one that contains \"system\").";
                if (dialog.ShowDialog(this) != DialogResult.OK || !IsClient(dialog.SelectedPath)) return false;
                root = dialog.SelectedPath;
                return true;
            }
        }

        static void Background(ThreadStart work) { new Thread(work) { IsBackground = true }.Start(); }

        void Ui(MethodInvoker change)
        {
            if (!IsDisposed && IsHandleCreated) try { BeginInvoke((MethodInvoker)delegate { change(); Invalidate(); }); } catch (InvalidOperationException) { }
        }

        void CheckServer()
        {
            while (!IsDisposed)
            {
                bool up = false;
                try
                {
                    using (var client = new TcpClient())
                    {
                        var wait = client.BeginConnect(settings.Game, settings.Port, null, null);
                        if (wait.AsyncWaitHandle.WaitOne(4000)) { client.EndConnect(wait); up = true; }
                    }
                }
                catch (Exception) { }
                Ui(delegate { online = up; });
                Thread.Sleep(30000);
            }
        }

        void Start(bool fullCheck)
        {
            if (busy) return;
            if (GameRunning()) { Fail("Close the game first, then press Check files."); ready = true; return; }
            busy = true; failed = false; ready = false; progress = 0;
            Invalidate();
            Background(delegate
            {
                var engine = new PatchEngine(root, settings.Base);
                engine.SelfPath = exe;
                engine.Progress = (text, part) => Ui(delegate { status = text; progress = part; });
                try
                {
                    try { var text = engine.Download("news.txt"); Ui(delegate { news = text.Trim(); }); }
                    catch (Exception) { Ui(delegate { news = "No news right now."; }); }
                    int changed = engine.Update(fullCheck);
                    Ui(delegate
                    {
                        if (engine.SelfReplaced) { Process.Start(exe); Close(); return; }
                        status = changed == 0 ? "Your game is up to date." : "Updated " + changed + " file(s). Your game is ready.";
                        progress = 1; busy = false; ready = true;
                    });
                }
                catch (Exception error)
                {
                    var reason = error is UnauthorizedAccessException ? "Windows blocked writing a file. Run the updater as administrator."
                        : error is WebException ? "Could not reach the update server. You can still play." : error.Message;
                    try { File.AppendAllText(Path.Combine(root, "L2SypherUpdater.log"), DateTime.Now + "  " + error + Environment.NewLine); } catch (Exception) { }
                    Ui(delegate { Fail(reason); busy = false; ready = true; });
                }
            });
        }

        static bool GameRunning()
        {
            var found = Process.GetProcessesByName("L2");
            return found.Length > 0;
        }

        void Fail(string reason) { status = reason; failed = true; Invalidate(); }

        void Launch()
        {
            try
            {
                var system = Path.Combine(root, "system");
                Process.Start(new ProcessStartInfo(Path.Combine(system, "L2.exe")) { WorkingDirectory = system, UseShellExecute = true });
                Close();
            }
            catch (Win32Exception error) { Fail("The game did not start: " + error.Message); }
        }

        static void Open(string url)
        {
            if (url.StartsWith("https://")) try { Process.Start(url); } catch (Win32Exception) { }
        }

        Point Design(Point p) { return new Point((int)(p.X / scale), (int)(p.Y / scale)); }

        bool Clickable(Point p)
        {
            return Close_.Contains(p) || Minimize_.Contains(p) || SiteButton.Contains(p) || Join.Contains(p) || Chat.Contains(p)
                || (Repair.Contains(p) && !busy) || (Play.Contains(p) && ready);
        }

        protected override void OnMouseMove(MouseEventArgs e)
        {
            base.OnMouseMove(e);
            hover = Design(e.Location);
            Cursor = Clickable(hover) ? Cursors.Hand : Cursors.Default;
            Invalidate();
        }

        [DllImport("user32.dll")] static extern bool ReleaseCapture();
        [DllImport("user32.dll")] static extern IntPtr SendMessage(IntPtr window, int message, IntPtr w, IntPtr l);
        [DllImport("user32.dll")] static extern bool SetProcessDPIAware();

        protected override void OnMouseDown(MouseEventArgs e)
        {
            base.OnMouseDown(e);
            var p = Design(e.Location);
            if (e.Button != MouseButtons.Left) return;
            if (Close_.Contains(p)) Close();
            else if (Minimize_.Contains(p)) WindowState = FormWindowState.Minimized;
            else if (SiteButton.Contains(p)) Open(settings.Website);
            else if (Join.Contains(p)) Open(settings.Register);
            else if (Chat.Contains(p)) Open(settings.Discord);
            else if (Repair.Contains(p) && !busy) { if (IsClient(root) || FindClient()) Start(true); }
            else if (Play.Contains(p)) { if (ready) Launch(); }
            else if (Environment.OSVersion.Platform == PlatformID.Win32NT)
            {
                ReleaseCapture();
                SendMessage(Handle, 0xA1, (IntPtr)2, IntPtr.Zero); // drag the window
            }
        }

        static GraphicsPath Round(Rectangle r, int radius)
        {
            var path = new GraphicsPath();
            int d = radius * 2;
            path.AddArc(r.X, r.Y, d, d, 180, 90);
            path.AddArc(r.Right - d, r.Y, d, d, 270, 90);
            path.AddArc(r.Right - d, r.Bottom - d, d, d, 0, 90);
            path.AddArc(r.X, r.Bottom - d, d, d, 90, 90);
            path.CloseFigure();
            return path;
        }

        static Font Face(float size, FontStyle style) { return new Font("Segoe UI", size, style, GraphicsUnit.Pixel); }

        static void Write(Graphics g, string text, float size, FontStyle style, Color color, Rectangle box, StringAlignment align)
        {
            using (var font = Face(size, style))
            using (var brush = new SolidBrush(color))
            using (var format = new StringFormat { Alignment = align, LineAlignment = StringAlignment.Center, Trimming = StringTrimming.EllipsisCharacter })
                g.DrawString(text, font, brush, box, format);
        }

        static void Glow(Graphics g, Rectangle r, Color color)
        {
            using (var path = new GraphicsPath())
            {
                path.AddEllipse(r);
                using (var brush = new PathGradientBrush(path) { CenterColor = color, SurroundColors = new[] { Color.FromArgb(0, color) } })
                    g.FillPath(brush, path);
            }
        }

        void Button(Graphics g, Rectangle r, string text, bool enabled)
        {
            bool over = enabled && r.Contains(hover);
            using (var path = Round(r, 8))
            using (var fill = new SolidBrush(Color.FromArgb(over ? 90 : 40, Purple)))
            using (var edge = new Pen(Color.FromArgb(over ? 255 : 90, over ? Gold : Purple)))
            {
                g.FillPath(fill, path);
                g.DrawPath(edge, path);
            }
            Write(g, text, 14, FontStyle.Bold, enabled ? Text1 : Text2, r, StringAlignment.Center);
        }

        protected override void OnPaint(PaintEventArgs e)
        {
            var g = e.Graphics;
            g.ScaleTransform(scale, scale);
            g.SmoothingMode = SmoothingMode.AntiAlias;
            g.InterpolationMode = InterpolationMode.HighQualityBicubic;
            g.TextRenderingHint = TextRenderingHint.AntiAlias;

            var all = new Rectangle(0, 0, W, H);
            using (var sky = new LinearGradientBrush(all, Color.FromArgb(28, 21, 48), Color.FromArgb(9, 8, 14), 70f))
                g.FillRectangle(sky, all);
            Glow(g, new Rectangle(-200, -220, 760, 640), Color.FromArgb(110, Purple));
            Glow(g, new Rectangle(560, 320, 640, 460), Color.FromArgb(55, Gold));
            var random = new Random(7); // embers, the same every time
            for (int i = 0; i < 90; i++)
            {
                int size = random.Next(1, 4);
                using (var spark = new SolidBrush(Color.FromArgb(random.Next(25, 110), i % 3 == 0 ? Gold : Color.FromArgb(176, 140, 240))))
                    g.FillEllipse(spark, random.Next(W), random.Next(H), size, size);
            }

            g.DrawImage(logo, new Rectangle(22, 40, 290, 290 * logo.Height / logo.Width));
            Write(g, "CLASSIC INTERLUDE", 14, FontStyle.Bold, Text2, new Rectangle(32, 168, 270, 24), StringAlignment.Center);

            var dot = online == null ? Text2 : online.Value ? Color.FromArgb(90, 214, 130) : Color.FromArgb(226, 90, 90);
            using (var brush = new SolidBrush(dot)) g.FillEllipse(brush, 100, 234, 10, 10);
            Write(g, online == null ? "Checking server..." : online.Value ? "Server online" : "Server offline", 15, FontStyle.Regular, Text1,
                new Rectangle(118, 226, 180, 26), StringAlignment.Near);

            Button(g, SiteButton, "Website", true);
            Button(g, Join, "Create account", true);
            Button(g, Chat, "Discord", true);
            Button(g, Repair, "Check files", !busy);

            var panel = new Rectangle(330, 56, 598, 388);
            using (var path = Round(panel, 12))
            using (var fill = new SolidBrush(Color.FromArgb(150, 12, 10, 20)))
            using (var edge = new Pen(Color.FromArgb(70, Gold)))
            {
                g.FillPath(fill, path);
                g.DrawPath(edge, path);
            }
            Write(g, "NEWS", 18, FontStyle.Bold, Gold, new Rectangle(354, 72, 200, 30), StringAlignment.Near);
            using (var line = new Pen(Color.FromArgb(60, Gold))) g.DrawLine(line, 356, 108, 904, 108);
            using (var font = Face(15, FontStyle.Regular))
            using (var brush = new SolidBrush(Text1))
                g.DrawString(news, font, brush, new RectangleF(354, 120, 552, 308));

            Write(g, status, 14, FontStyle.Regular, failed ? Color.FromArgb(240, 140, 120) : Text1, new Rectangle(28, 478, 656, 28), StringAlignment.Near);
            using (var path = Round(Bar, 5))
            using (var back = new SolidBrush(Color.FromArgb(70, 255, 255, 255)))
                g.FillPath(back, path);
            int filled = (int)(Bar.Width * Math.Max(0, Math.Min(1, progress)));
            if (filled > 10)
                using (var path = Round(new Rectangle(Bar.X, Bar.Y, filled, Bar.Height), 5))
                using (var gold = new LinearGradientBrush(Bar, Purple, Gold, 0f))
                    g.FillPath(gold, path);

            bool over = ready && Play.Contains(hover);
            if (ready) Glow(g, Rectangle.Inflate(Play, 40, 30), Color.FromArgb(over ? 130 : 70, Gold));
            using (var path = Round(Play, 10))
            using (var fill = new LinearGradientBrush(Play,
                ready ? (over ? Color.FromArgb(255, 226, 150) : Color.FromArgb(244, 206, 118)) : Color.FromArgb(70, 64, 86),
                ready ? Color.FromArgb(171, 122, 40) : Color.FromArgb(45, 41, 58), 90f))
                g.FillPath(fill, path);
            Write(g, ready ? "PLAY" : busy ? "UPDATING" : "PLAY", ready ? 28 : 20, FontStyle.Bold,
                ready ? Color.FromArgb(40, 24, 6) : Text2, Play, StringAlignment.Center);

            Write(g, "—", 14, FontStyle.Bold, Minimize_.Contains(hover) ? Gold : Text2, Minimize_, StringAlignment.Center);
            Write(g, "✕", 15, FontStyle.Bold, Close_.Contains(hover) ? Gold : Text2, Close_, StringAlignment.Center);
            using (var edge = new Pen(Color.FromArgb(90, Gold))) g.DrawRectangle(edge, 0, 0, W - 1, H - 1);
        }

        [STAThread]
        static void Main()
        {
            if (Environment.OSVersion.Platform == PlatformID.Win32NT) SetProcessDPIAware();
            ServicePointManager.SecurityProtocol |= (SecurityProtocolType)3072; // TLS 1.2
            bool first;
            using (var once = new Mutex(true, "L2SypherUpdater", out first))
            {
                // After a self update the old program needs a moment to close.
                if (!first) try { first = once.WaitOne(3000); } catch (AbandonedMutexException) { first = true; }
                if (!first) return;
                Application.EnableVisualStyles();
                Application.Run(new UpdaterForm());
            }
        }
    }
}
