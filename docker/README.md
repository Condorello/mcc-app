# All-in-one image: recipe server + phone upload (no git, no video)

One container, one port, one folder:

| What | Address |
|---|---|
| Robot and phone read the recipes | `http://<host>:8088/` (`index.json`, `recipes/`, `images/`) |
| The phone publishes an imported recipe | `http://<host>:8088` with the token (`POST /v1/recipes`) |

It is [`recipe-repo/docker/serve.Dockerfile`](../recipe-repo/docker/serve.Dockerfile) (nginx, validation, `index.json`)
plus the upload service from [`server/`](../server), started inside the same container as the owner of your
recipe folder. The upload service writes the two files of a new recipe (`-it` and `-en`) and its photo straight into
the folder, after checking them with the same `build_index.py`; the recipe server shows the recipe at its next check
(at most `MCC_REINDEX_SECONDS`, 60 by default). There is no git repository, no ssh key, and no `yt-dlp`, `ffmpeg` or
Whisper: **video import is off** (`POST /v1/transcript` answers 501, and the phone then imports from the page or
pasted text only).

## Run it

1. Put your recipes in a folder on the host with `recipes/` and `images/` inside (the fork's `recipe-repo/recipes`
   and `recipe-repo/images` are a start).
2. Copy [`docker-compose.yml`](docker-compose.yml), replace `YOUR-USER` and the folder path, set `MCC_TOKEN`
   (`openssl rand -base64 32`) and `MCC_UID` / `MCC_GID` to the owner of the folder (`ls -ln` on the host). The
   folder is mounted read-write.
3. `docker compose up -d --build`. In OpenMediaVault's compose plugin the build context can stay the GitHub address
   of your fork, as for the recipe server.
4. In the phone app, set the upload address to `http://<host>:8088` and the token to the same value as `MCC_TOKEN`.
   The robot's recipe address is the same `http://<host>:8088/`.

Without `MCC_TOKEN` the container is only the recipe server (like `serve.Dockerfile`, but with a writable folder).

## Good to know

- **Permissions:** the log says `WARNING … not writable` when `MCC_UID:MCC_GID` cannot write to `recipes/` or
  `images/`; uploads then fail with 502. Set both to the folder's owner, or fix the permissions on the host.
- **Safety:** keep it on the home network. The token protects uploads, but the recipe side is open to anyone who can
  reach the port. To use the phone away from home, use a VPN (WireGuard, Tailscale), not a port forward.
- **Updates:** rebuild the image (`docker compose build --pull && docker compose up -d`) after changing the fork.
- **Several uploads at once** are handled one at a time; a retried upload (same `Idempotency-Key`) is not added twice.
- Settings of the upload service: `MCC_STORE=folder`, `MCC_TOOLS_DIR`, `MCC_INDEX_FILE`, `MCC_BIND`,
  `MCC_TRANSCRIPTS` ([`server/settings.py`](../server/settings.py)); the image sets them in
  [`50-mcc-upload.sh`](50-mcc-upload.sh).
