using System;
using System.Collections.Generic;
using System.IO;
using System.IO.Compression;
using System.Net;
using System.Text;

// Compares the client folder with the patch list and downloads what differs.
namespace L2Sypher
{
    public class PatchEngine
    {
        public readonly string Root;
        public readonly string BaseUrl;
        public string SelfPath;
        public bool SelfReplaced;
        public Action<string, double> Progress = delegate { };
        readonly Dictionary<string, string> cache = new Dictionary<string, string>(StringComparer.OrdinalIgnoreCase);

        public PatchEngine(string root, string baseUrl)
        {
            Root = Path.GetFullPath(root);
            BaseUrl = baseUrl.TrimEnd('/') + "/";
        }

        string CacheFile { get { return Path.Combine(Root, "L2SypherUpdater.cache"); } }

        public string Download(string name)
        {
            var request = Request(BaseUrl + name + "?t=" + DateTime.UtcNow.Ticks);
            using (var response = request.GetResponse())
            using (var reader = new StreamReader(response.GetResponseStream(), Encoding.UTF8))
                return reader.ReadToEnd();
        }

        static HttpWebRequest Request(string url)
        {
            var request = (HttpWebRequest)WebRequest.Create(url);
            request.UserAgent = "L2SypherUpdater";
            request.Timeout = 20000;
            request.ReadWriteTimeout = 60000;
            return request;
        }

        // fullCheck reads every file again instead of trusting unchanged size and date.
        public int Update(bool fullCheck)
        {
            Progress("Checking for updates...", 0);
            var files = Manifest.Parse(Download("manifest.txt"));
            if (!fullCheck) LoadCache();

            var wanted = new List<PatchFile>();
            for (int i = 0; i < files.Count; i++)
            {
                var f = files[i];
                var target = Target(f);
                if (target == null) continue;
                Progress("Checking " + f.Path, (double)i / files.Count);
                if (!File.Exists(target)) wanted.Add(f);
                else if (f.Flag != "once" && (new FileInfo(target).Length != f.Size || HashOf(target) != f.Hash)) wanted.Add(f);
            }

            long total = 0, done = 0;
            foreach (var f in wanted) total += f.Packed;
            var temp = Path.Combine(Root, "L2SypherUpdater.tmp");
            if (wanted.Count > 0) Directory.CreateDirectory(temp);
            for (int i = 0; i < wanted.Count; i++)
            {
                var f = wanted[i];
                var label = "Downloading " + Path.GetFileName(f.Path) + "  (" + (i + 1) + " of " + wanted.Count + ")";
                long before = done;
                var packed = Path.Combine(temp, f.Hash + ".gz");
                var unpacked = Path.Combine(temp, f.Hash);
                Fetch(f, packed, got => Progress(label + "  " + Mb(before + got) + " / " + Mb(total), total == 0 ? 0 : (double)(before + got) / total));
                using (var input = new GZipStream(File.OpenRead(packed), CompressionMode.Decompress))
                using (var output = File.Create(unpacked))
                    input.CopyTo(output, 1 << 20);
                if (Manifest.HashFile(unpacked) != f.Hash)
                {
                    File.Delete(packed);
                    throw new InvalidDataException(f.Path + " arrived damaged. Please try again.");
                }
                Install(f, unpacked, Target(f));
                File.Delete(packed);
                done += f.Packed;
            }
            if (Directory.Exists(temp)) Directory.Delete(temp, true);
            SaveCache();
            return wanted.Count;
        }

        static string Mb(long bytes) { return (bytes / 1048576.0).ToString("0.0") + " MB"; }

        string Target(PatchFile f)
        {
            if (f.Flag == "self") return SelfPath;
            return Path.Combine(Root, f.Path.Replace('/', Path.DirectorySeparatorChar));
        }

        // Continues a half finished download; retries a few times.
        void Fetch(PatchFile f, string file, Action<long> progress)
        {
            for (int attempt = 1; ; attempt++)
            {
                try
                {
                    long have = File.Exists(file) ? new FileInfo(file).Length : 0;
                    if (have == f.Packed) return;
                    if (have > f.Packed) { File.Delete(file); have = 0; }
                    var request = Request(BaseUrl + "files/" + f.Hash + ".gz");
                    if (have > 0) request.AddRange((int)Math.Min(have, int.MaxValue));
                    using (var response = (HttpWebResponse)request.GetResponse())
                    {
                        bool resumed = response.StatusCode == HttpStatusCode.PartialContent;
                        if (!resumed) have = 0;
                        using (var input = response.GetResponseStream())
                        using (var output = new FileStream(file, resumed ? FileMode.Append : FileMode.Create))
                        {
                            var buffer = new byte[1 << 16];
                            int read, lastReport = 0;
                            while ((read = input.Read(buffer, 0, buffer.Length)) > 0)
                            {
                                output.Write(buffer, 0, read);
                                have += read;
                                if (Environment.TickCount - lastReport > 100) { progress(have); lastReport = Environment.TickCount; }
                            }
                        }
                    }
                    if (have != f.Packed) throw new IOException("The download stopped early.");
                    return;
                }
                catch (Exception e)
                {
                    if (attempt >= 4 || !(e is WebException || e is IOException)) throw;
                    System.Threading.Thread.Sleep(1500 * attempt);
                }
            }
        }

        void Install(PatchFile f, string from, string to)
        {
            Directory.CreateDirectory(Path.GetDirectoryName(to));
            if (f.Flag == "self")
            {
                // Windows allows renaming a running program, not overwriting it.
                var old = to + ".old";
                if (File.Exists(old)) File.Delete(old);
                File.Move(to, old);
                File.Move(from, to);
                SelfReplaced = true;
                return;
            }
            if (File.Exists(to))
            {
                File.SetAttributes(to, FileAttributes.Normal);
                File.Delete(to);
            }
            File.Move(from, to);
            cache[to] = Stamp(to) + "|" + f.Hash;
        }

        static string Stamp(string file)
        {
            var info = new FileInfo(file);
            return info.Length + "|" + info.LastWriteTimeUtc.Ticks;
        }

        string HashOf(string file)
        {
            var stamp = Stamp(file) + "|";
            string value;
            if (cache.TryGetValue(file, out value) && value.StartsWith(stamp)) return value.Substring(stamp.Length);
            var hash = Manifest.HashFile(file);
            cache[file] = stamp + hash;
            return hash;
        }

        void LoadCache()
        {
            if (!File.Exists(CacheFile)) return;
            foreach (var line in File.ReadAllLines(CacheFile))
            {
                int tab = line.IndexOf('\t');
                if (tab > 0) cache[line.Substring(0, tab)] = line.Substring(tab + 1);
            }
        }

        void SaveCache()
        {
            var lines = new List<string>();
            foreach (var pair in cache) lines.Add(pair.Key + "\t" + pair.Value);
            File.WriteAllLines(CacheFile, lines.ToArray());
        }
    }
}
