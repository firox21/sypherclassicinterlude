using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Text;
using System.Text.RegularExpressions;

// Turns the server owner's client folder into the folder that gets uploaded.
//   L2SypherPublish.exe [publish.ini]
namespace L2Sypher
{
    static class Publisher
    {
        static int Main(string[] args)
        {
            try { return Run(args.Length > 0 ? args[0] : Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "publish.ini")); }
            catch (Exception error)
            {
                Console.WriteLine();
                Console.WriteLine("Stopped: " + error.Message);
                return 1;
            }
        }

        static Regex Pattern(string glob)
        {
            return new Regex("^" + Regex.Escape(glob.Replace('\\', '/')).Replace("\\*", ".*").Replace("\\?", ".") + "$", RegexOptions.IgnoreCase);
        }

        static bool Matches(List<Regex> patterns, string path)
        {
            foreach (var p in patterns) if (p.IsMatch(path)) return true;
            return false;
        }

        static int Run(string settingsFile)
        {
            string client = null, output = null, upload = null;
            var since = DateTime.MinValue;
            var include = new List<Regex>();
            var exclude = new List<Regex>();
            var once = new List<Regex>();
            foreach (var p in Manifest.ReadSettings(settingsFile))
            {
                if (p.Key == "client") client = p.Value;
                if (p.Key == "output") output = p.Value;
                if (p.Key == "upload") upload = p.Value;
                if (p.Key == "since") since = DateTime.ParseExact(p.Value, "yyyy-MM-dd", System.Globalization.CultureInfo.InvariantCulture);
                if (p.Key == "include") include.Add(Pattern(p.Value));
                if (p.Key == "exclude") exclude.Add(Pattern(p.Value));
                if (p.Key == "once") once.Add(Pattern(p.Value));
            }
            if (client == null || output == null) throw new Exception("publish.ini needs a client = and an output = line.");
            if (!File.Exists(Path.Combine(client, Path.Combine("system", "L2.exe"))))
                throw new Exception("There is no system\\L2.exe in " + client + ". Check the client = line in publish.ini.");

            var patch = Path.Combine(output, "patch");
            var store = Path.Combine(patch, "files");
            Directory.CreateDirectory(store);

            var found = new List<PatchFile>();
            var sources = new List<string>();
            var root = Path.GetFullPath(client).TrimEnd(Path.DirectorySeparatorChar, Path.AltDirectorySeparatorChar);
            var all = Directory.GetFiles(root, "*", SearchOption.AllDirectories);
            Array.Sort(all, StringComparer.OrdinalIgnoreCase);
            foreach (var file in all)
            {
                var path = file.Substring(root.Length + 1).Replace('\\', '/');
                if (Matches(exclude, path) || path.StartsWith("L2Sypher", StringComparison.OrdinalIgnoreCase)) continue;
                if (File.GetLastWriteTime(file) < since && !Matches(include, path)) continue;
                if (!Manifest.IsSafePath(path)) throw new Exception("This file name cannot be published: " + path);
                found.Add(new PatchFile { Path = path, Flag = Matches(once, path) ? "once" : "-" });
                sources.Add(file);
            }
            var updater = Path.Combine(Path.GetDirectoryName(Path.GetFullPath(settingsFile)), "L2SypherUpdater.exe");
            if (File.Exists(updater))
            {
                found.Add(new PatchFile { Path = "L2SypherUpdater.exe", Flag = "self" });
                sources.Add(updater);
                Directory.CreateDirectory(Path.Combine(output, "updater"));
                File.Copy(updater, Path.Combine(output, Path.Combine("updater", "L2SypherUpdater.exe")), true);
            }
            if (found.Count == 0) throw new Exception("No files to publish. Check since = and include = in publish.ini.");

            var list = new StringBuilder(Manifest.Header + "\n");
            long size = 0, packedSize = 0;
            for (int i = 0; i < found.Count; i++)
            {
                var f = found[i];
                Console.WriteLine("[{0}/{1}] {2}", i + 1, found.Count, f.Path);
                f.Size = new FileInfo(sources[i]).Length;
                f.Hash = Manifest.HashFile(sources[i]);
                var packed = Path.Combine(store, f.Hash + ".gz");
                if (!File.Exists(packed))
                {
                    using (var input = File.OpenRead(sources[i]))
                    using (var gzip = new GZipStream(File.Create(packed + ".part"), CompressionMode.Compress))
                        input.CopyTo(gzip, 1 << 20);
                    File.Move(packed + ".part", packed);
                }
                f.Packed = new FileInfo(packed).Length;
                size += f.Size;
                packedSize += f.Packed;
                list.Append(f.Hash + "|" + f.Size + "|" + f.Packed + "|" + f.Flag + "|" + f.Path + "\n");
            }
            var manifest = Path.Combine(patch, "manifest.txt");
            File.WriteAllText(manifest, list.ToString(), new UTF8Encoding(false));
            var news = Path.Combine(Path.GetDirectoryName(Path.GetFullPath(settingsFile)), "news.txt");
            if (File.Exists(news)) File.Copy(news, Path.Combine(patch, "news.txt"), true);

            Console.WriteLine();
            Console.WriteLine("{0} files, {1:0.0} MB ({2:0.0} MB to download).", found.Count, size / 1048576.0, packedSize / 1048576.0);
            Console.WriteLine("Ready in " + Path.GetFullPath(output));

            if (upload == null) return 0;
            Console.WriteLine();
            Console.WriteLine("Uploading to " + upload + " ...");
            // Files first and the list last, so players never see a list that points at missing files.
            upload = upload.TrimEnd('/');
            Rclone("copy \"" + store + "\" \"" + upload + "/patch/files\"");
            if (File.Exists(Path.Combine(patch, "news.txt"))) Rclone("copyto \"" + Path.Combine(patch, "news.txt") + "\" \"" + upload + "/patch/news.txt\"");
            if (Directory.Exists(Path.Combine(output, "updater"))) Rclone("copy \"" + Path.Combine(output, "updater") + "\" \"" + upload + "/updater\"");
            Rclone("copyto \"" + manifest + "\" \"" + upload + "/patch/manifest.txt\"");
            Console.WriteLine("Uploaded. Players get the update the next time they open the updater.");
            return 0;
        }

        static void Rclone(string arguments)
        {
            var local = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "rclone.exe");
            var info = new ProcessStartInfo(File.Exists(local) ? local : "rclone", arguments + " --progress --s3-no-check-bucket") { UseShellExecute = false };
            Process process;
            try { process = Process.Start(info); }
            catch (System.ComponentModel.Win32Exception) { throw new Exception("rclone.exe was not found. Put it next to this program (see README)."); }
            process.WaitForExit();
            if (process.ExitCode != 0) throw new Exception("The upload failed. Nothing changes for players until it succeeds; run this again.");
        }
    }
}
