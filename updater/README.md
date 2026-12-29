# L2 Sypher updater

`L2SypherUpdater.exe` sits in the player's client folder. It downloads changed files, then starts `system\L2.exe`.
`publish.bat` (server owner) prepares and uploads the patch. Build both with `./build.sh` (needs Mono's `mcs`).

## Hosting on Cloudflare R2 (once)
1. Cloudflare dashboard, R2: create the bucket `l2sypher-files`.
2. Bucket settings, Custom Domains: add `files.l2sypher.com`.
3. R2, Manage API tokens: create a token with Object Read & Write for that bucket.
4. Download rclone from https://rclone.org/downloads/ and put `rclone.exe` next to `publish.bat`.
5. In that folder run `rclone config`: new remote `r2`, storage `s3`, provider `Cloudflare`, paste the two keys
   and the endpoint `https://<account id>.r2.cloudflarestorage.com`.

## Layout in the bucket
    patch/manifest.txt, patch/news.txt, patch/files/*.gz   (written by publish.bat)
    updater/L2SypherUpdater.exe                            (written by publish.bat)

The full client (19.1 GB) is shared separately (torrent or `client/` in the bucket). Players put
`L2SypherUpdater.exe` in its folder.

## Publishing an update
Change files in your own client, edit `news.txt` if you like, double-click `publish.bat`.

## updater.ini (optional, next to the updater)
Overrides `base`, `game`, `port`, `website`, `register`, `discord`.
