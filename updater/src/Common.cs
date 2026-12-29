using System;
using System.Collections.Generic;
using System.IO;
using System.Security.Cryptography;
using System.Text;

// The patch list (manifest.txt), shared by the updater and the publisher.
// First line "L2SYPHER 1", then one file per line: sha256|size|packedSize|flag|path
// flag: "-" keep the file identical, "once" only add it when missing, "self" the updater itself.
namespace L2Sypher
{
    public class PatchFile
    {
        public string Hash;
        public long Size;
        public long Packed;
        public string Flag;
        public string Path; // relative to the client folder, with forward slashes
    }

    public static class Manifest
    {
        public const string Header = "L2SYPHER 1";

        public static List<PatchFile> Parse(string text)
        {
            var list = new List<PatchFile>();
            var lines = text.Replace("\r", "").Split('\n');
            if (lines.Length == 0 || lines[0].Trim('\uFEFF', ' ') != Header)
                throw new InvalidDataException("The patch list on the server is not valid.");
            for (int i = 1; i < lines.Length; i++)
            {
                if (lines[i].Length == 0) continue;
                var p = lines[i].Split('|');
                if (p.Length != 5 || !IsHash(p[0]) || !IsSafePath(p[4]))
                    throw new InvalidDataException("Bad line " + (i + 1) + " in the patch list.");
                list.Add(new PatchFile { Hash = p[0], Size = long.Parse(p[1]), Packed = long.Parse(p[2]), Flag = p[3], Path = p[4] });
            }
            return list;
        }

        static bool IsHash(string s)
        {
            if (s.Length != 64) return false;
            foreach (var c in s) if (!Uri.IsHexDigit(c)) return false;
            return true;
        }

        // A patch list must never write outside the client folder.
        public static bool IsSafePath(string path)
        {
            if (path.Length == 0 || path.IndexOfAny(new[] { ':', '\\', '*', '?', '"', '<', '>' }) >= 0) return false;
            foreach (var part in path.Split('/'))
                if (part.Length == 0 || part.TrimEnd('.', ' ') != part) return false;
            return true;
        }

        public static string HashFile(string file)
        {
            using (var sha = SHA256.Create())
            using (var stream = new FileStream(file, FileMode.Open, FileAccess.Read, FileShare.ReadWrite, 1 << 20))
                return Hex(sha.ComputeHash(stream));
        }

        public static string Hex(byte[] bytes)
        {
            var s = new StringBuilder();
            foreach (var b in bytes) s.Append(b.ToString("x2"));
            return s.ToString();
        }

        // key = value lines; "#" starts a comment. A key may repeat.
        public static List<KeyValuePair<string, string>> ReadSettings(string file)
        {
            var list = new List<KeyValuePair<string, string>>();
            if (!File.Exists(file)) return list;
            foreach (var raw in File.ReadAllLines(file))
            {
                var line = raw.Trim();
                int eq = line.IndexOf('=');
                if (line.StartsWith("#") || eq < 1) continue;
                list.Add(new KeyValuePair<string, string>(line.Substring(0, eq).Trim().ToLowerInvariant(), line.Substring(eq + 1).Trim()));
            }
            return list;
        }
    }
}
