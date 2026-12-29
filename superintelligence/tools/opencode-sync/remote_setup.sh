#!/usr/bin/env bash
set -Eeuo pipefail
umask 077

STAGE="${1:-}"
shift || true
REPLACE=0
CLEANUP=0
for arg in "$@"; do
  case "$arg" in
    --replace) REPLACE=1 ;;
    --cleanup-stage) CLEANUP=1 ;;
    *) echo "unknown argument: $arg" >&2; exit 2 ;;
  esac
done

HOME_DIR="/home/soul"
CONFIG_TARGET="$HOME_DIR/.config/opencode"
DATA_TARGET="$HOME_DIR/.local/share/opencode"
STATE_TARGET="$HOME_DIR/.local/state/opencode"
CACHE_TARGET="$HOME_DIR/.cache/opencode/packages"
ROUTER_TARGET="$HOME_DIR/Documents/GitHub/opencode-skill-router"
REPO_TARGET="$HOME_DIR/Documents/GitHub/shattered-pixel-dungeon"
STAMP_FILE="$STAGE/.owned-by-sync"
RELS=(
  ".config/opencode"
  ".local/share/opencode"
  ".local/state/opencode"
  ".cache/opencode/packages"
  "Documents/GitHub/opencode-skill-router"
  "Documents/GitHub/shattered-pixel-dungeon"
)

log() { printf '[OK] %s\n' "$*"; }
warn() { printf '[WARN] %s\n' "$*" >&2; }
die() { echo "[ERROR] $*" >&2; exit 1; }
require_file() { [[ -f "$1" ]] || die "missing $1"; }

[[ "$STAGE" == /home/soul/opencode-sync-* ]] || die "bad stage path: $STAGE"
require_file "$STAMP_FILE"
STAMP="$(cat "$STAMP_FILE")"
[[ "$(basename "$STAGE")" == "opencode-sync-$STAMP" ]] || die "stage marker mismatch"
[[ "$(id -un)" == "soul" ]] || die "must run as soul"
sudo -n true || die "passwordless sudo required"
for tool in python3 curl tar xz git sha256sum stat find bash; do
  command -v "$tool" >/dev/null 2>&1 || die "missing remote tool: $tool"
done

export XDG_RUNTIME_DIR="/run/user/$(id -u)"
if [[ -S "$XDG_RUNTIME_DIR/bus" ]]; then
  export DBUS_SESSION_BUS_ADDRESS="unix:path=$XDG_RUNTIME_DIR/bus"
fi

BACKUP_DIR="$HOME_DIR/backups/opencode-$STAMP"
FAILED_NEW_DIR="$BACKUP_DIR/failed-new"
OLD_SERVICE_RUNNING=0
SWAPPED=()

cleanup_own_tree() {
  local path="$1"
  [[ "$path" == /home/soul/* ]] || return 1
  [[ -e "$path" ]] || return 0
  chmod -R u+rwX "$path" 2>/dev/null || true
  find "$path" -mindepth 1 -delete
  rmdir "$path"
}

cleanup_stage() {
  [[ "$STAGE" == /home/soul/opencode-sync-* && -f "$STAGE/.owned-by-sync" ]] || die "refusing stage cleanup"
  cleanup_own_tree "$STAGE"
  log "removed own staging directory"
}

rollback() {
  local rc=$?
  trap - ERR
  set +e
  if (( rc != 0 )); then
    echo "[ERROR] setup failed (exit $rc); stage=$STAGE; backup=$BACKUP_DIR" >&2
    opencode service stop >/dev/null 2>&1 || true
    if (( ${#SWAPPED[@]} > 0 )); then
      warn "rolling back swapped targets"
      for ((i = ${#SWAPPED[@]} - 1; i >= 0; i--)); do
        local rel="${SWAPPED[$i]}"
        local target="$HOME_DIR/$rel"
        local backup="$BACKUP_DIR/$rel"
        local failed="$FAILED_NEW_DIR/$rel"
        if [[ -e "$target" || -L "$target" ]]; then
          mkdir -p "$(dirname "$failed")"
          mv "$target" "$failed" || true
        fi
        if [[ -e "$backup" || -L "$backup" ]]; then
          mkdir -p "$(dirname "$target")"
          mv "$backup" "$target" || true
        fi
      done
      if [[ "$OLD_SERVICE_RUNNING" == "1" ]]; then
        opencode service start >/dev/null 2>&1 || true
      fi
      warn "previous targets restored where backups existed; failed new targets kept under $FAILED_NEW_DIR"
    fi
    for rel in "${RELS[@]}"; do
      local prep="$HOME_DIR/$rel.new-$STAMP"
      if [[ -e "$prep" || -L "$prep" ]]; then
        cleanup_own_tree "$prep" || true
      fi
    done
    echo "[ERROR] Diagnostic staging remains at $STAGE" >&2
  fi
  exit "$rc"
}
trap rollback ERR

log "verifying staged checksums"
python3 - "$STAGE/manifest.json" "$STAGE" <<'PY'
import hashlib, json, os, sys
manifest = json.load(open(sys.argv[1], encoding="utf-8"))
stage = sys.argv[2]
for name, info in manifest.get("files", {}).items():
    path = os.path.join(stage, name)
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    if h.hexdigest() != info["sha256"] or os.path.getsize(path) != info["size"]:
        raise SystemExit(f"checksum/size mismatch for {name}")
    print(f"[OK] verified {name} ({info['size']} bytes)")
counts = manifest.get("counts", {})
for table in ("session", "message", "part"):
    if not isinstance(counts.get(table), int):
        raise SystemExit(f"manifest missing required count: {table}")
PY
MANIFEST_HEAD="$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["head"])' "$STAGE/manifest.json")"
[[ "$MANIFEST_HEAD" =~ ^[0-9a-f]{40}$ ]] || die "invalid manifest head"
require_file "$STAGE/payload.tar"
require_file "$STAGE/opencode.db"
require_file "$STAGE/remote_setup.sh"

link_bin() {
  local target="$1" link="$2"
  if [[ -e "$link" || -L "$link" ]]; then
    if [[ "$(readlink -f "$link")" == "$(readlink -f "$target")" ]]; then
      return 0
    fi
    die "refusing to overwrite existing $link"
  fi
  sudo ln -s "$target" "$link"
}

log "installing node, jdk, opencode and billion-context"
if [[ ! -x /opt/node-v26.15.1/bin/node ]]; then
  mkdir -p "$STAGE/downloads"
  curl -fsSL --retry 3 --max-time 600 -o "$STAGE/downloads/node.tar.xz" \
    https://nodejs.org/dist/v26.15.1/node-v26.15.1-linux-x64.tar.xz
  echo "382e7f8a496c242fcfa2063d23d7904cb5b0629a6cb059e26548f047511e41ae  $STAGE/downloads/node.tar.xz" | sha256sum -c -
  (
    umask 022
    sudo mkdir -p /opt/node-v26.15.1
    sudo tar -xJf "$STAGE/downloads/node.tar.xz" --strip-components=1 -C /opt/node-v26.15.1
    sudo chown -R root:root /opt/node-v26.15.1
    sudo chmod -R a+rX,go-w /opt/node-v26.15.1
  )
fi
[[ -x /opt/node-v26.15.1/bin/node ]] || die "node install not readable/executable"
[[ "$(/opt/node-v26.15.1/bin/node --version)" == "v26.15.1" ]] || die "node version mismatch"
link_bin /opt/node-v26.15.1/bin/node /usr/local/bin/node
link_bin /opt/node-v26.15.1/bin/npm /usr/local/bin/npm
link_bin /opt/node-v26.15.1/bin/npx /usr/local/bin/npx
link_bin /opt/node-v26.15.1/bin/corepack /usr/local/bin/corepack
node --version
npm --version

if [[ ! -x /opt/jdk-24.0.2+12/bin/java ]]; then
  mkdir -p "$STAGE/downloads"
  curl -fsSL --retry 3 --max-time 900 -o "$STAGE/downloads/jdk.tar.gz" \
    https://github.com/adoptium/temurin24-binaries/releases/download/jdk-24.0.2%2B12/OpenJDK24U-jdk_x64_linux_hotspot_24.0.2_12.tar.gz
  echo "aea1cc55e51cf651c85f2f00ad021603fe269c4bb6493fa97a321ad770c9b096  $STAGE/downloads/jdk.tar.gz" | sha256sum -c -
  (
    umask 022
    sudo tar -xzf "$STAGE/downloads/jdk.tar.gz" -C /opt
    sudo chown -R root:root /opt/jdk-24.0.2+12
    sudo chmod -R a+rX,go-w /opt/jdk-24.0.2+12
  )
fi
[[ -x /opt/jdk-24.0.2+12/bin/java ]] || die "jdk install not readable/executable"
/opt/jdk-24.0.2+12/bin/java -version
link_bin /opt/jdk-24.0.2+12/bin/java /usr/local/bin/java
link_bin /opt/jdk-24.0.2+12/bin/javac /usr/local/bin/javac
link_bin /opt/jdk-24.0.2+12/bin/jar /usr/local/bin/jar
java -version 2>&1 | head -1

if ! command -v opencode >/dev/null 2>&1; then
  (umask 022; sudo npm install -g --prefix /usr/local @opencode/cli@2.2.7 --no-audit --no-fund)
fi
NPM_ROOT="/usr/local/lib/node_modules"
[[ -x /usr/local/bin/opencode ]] || die "opencode binary missing at /usr/local/bin/opencode"
OPENCODE_VERSION="$(env XDG_CONFIG_HOME="$STAGE/xdg/config" XDG_DATA_HOME="$STAGE/xdg/data" XDG_STATE_HOME="$STAGE/xdg/state" XDG_CACHE_HOME="$STAGE/xdg/cache" opencode --version)"
[[ "$OPENCODE_VERSION" =~ (^|[^0-9.])v?2\.2\.7($|[^0-9.]) ]] || die "unexpected opencode version: $OPENCODE_VERSION"
if [[ ! -f "$NPM_ROOT/billion-context/dist/agent/opencode-native.js" ]]; then
  (umask 022; sudo npm install -g --prefix /usr/local billion-context@0.1.219 --no-audit --no-fund)
fi
sudo chmod -R a+rX,go-w "$NPM_ROOT/@opencode" "$NPM_ROOT/billion-context" /usr/local/bin/opencode 2>/dev/null || true
require_file "$NPM_ROOT/billion-context/dist/agent/opencode-native.js"
[[ -r "$NPM_ROOT/billion-context/dist/agent/opencode-native.js" ]] || die "billion-context unreadable"
log "node, java, opencode and billion-context ready"

log "extracting payload"
mkdir -p "$STAGE/extract"
tar -xf "$STAGE/payload.tar" -C "$STAGE/extract"
PAYLOAD="$STAGE/extract/payload"
require_file "$PAYLOAD/config/opencode.jsonc"
require_file "$PAYLOAD/skill-router/package.json"
require_file "$PAYLOAD/repo.bundle"
[[ ! -f "$PAYLOAD/data/auth.json" ]] || require_file "$PAYLOAD/data/auth.json"

for rel in "${RELS[@]}"; do
  prep="$HOME_DIR/$rel.new-$STAMP"
  [[ ! -e "$prep" && ! -L "$prep" ]] || die "prepared path already exists: $prep"
  mkdir -p "$(dirname "$prep")"
done

CONFIG_PREP="$CONFIG_TARGET.new-$STAMP"
DATA_PREP="$DATA_TARGET.new-$STAMP"
STATE_PREP="$STATE_TARGET.new-$STAMP"
CACHE_PREP="$CACHE_TARGET.new-$STAMP"
ROUTER_PREP="$ROUTER_TARGET.new-$STAMP"
REPO_PREP="$REPO_TARGET.new-$STAMP"

log "preparing new target trees"
cp -a "$PAYLOAD/skill-router" "$ROUTER_PREP"
cp -a "$PAYLOAD/config" "$CONFIG_PREP"
cp -a "$PAYLOAD/data" "$DATA_PREP"
cp -a "$PAYLOAD/state" "$STATE_PREP"
if [[ -d "$PAYLOAD/cache-packages" ]]; then
  cp -a "$PAYLOAD/cache-packages" "$CACHE_PREP"
else
  mkdir -p "$CACHE_PREP"
fi
cp -a "$STAGE/opencode.db" "$DATA_PREP/opencode.db"

cp -a "$CONFIG_PREP/opencode.jsonc" "$CONFIG_PREP/opencode.jsonc.windows-original"
python3 - "$CONFIG_PREP/opencode.jsonc" "$ROUTER_TARGET" "$CONFIG_TARGET/plugins/billion-context" <<'PY'
import json, pathlib, re, sys

def strip_jsonc(text):
    out = []
    i = 0
    in_str = False
    esc = False
    while i < len(text):
        c = text[i]
        if in_str:
            out.append(c)
            if esc:
                esc = False
            elif c == "\\":
                esc = True
            elif c == '"':
                in_str = False
            i += 1
            continue
        if c == '"':
            in_str = True
            out.append(c)
            i += 1
            continue
        if c == "/" and i + 1 < len(text) and text[i + 1] == "/":
            while i < len(text) and text[i] != "\n":
                i += 1
            continue
        if c == "/" and i + 1 < len(text) and text[i + 1] == "*":
            i += 2
            while i + 1 < len(text) and not (text[i] == "*" and text[i + 1] == "/"):
                i += 1
            i += 2
            continue
        out.append(c)
        i += 1
    sanitized = "".join(out)
    return re.sub(r",(\s*[}\]])", r"\1", sanitized)

path = pathlib.Path(sys.argv[1])
router = sys.argv[2]
billion = sys.argv[3]
raw = path.read_text(encoding="utf-8")
cfg = json.loads(strip_jsonc(raw))
cfg["plugin"] = [router if "opencode-skill-router" in p else p for p in cfg.get("plugin", [])]
cfg["plugins"] = [billion if "billion-context" in p else p for p in cfg.get("plugins", [])]
providers = cfg.get("providers")
if isinstance(providers, dict):
    remove = []
    for name, spec in providers.items():
        base = ""
        if isinstance(spec, dict):
            settings = spec.get("settings", {})
            if isinstance(settings, dict):
                base = str(settings.get("baseURL", ""))
        if "127.0.0.1" in base or "localhost" in base:
            remove.append(name)
    for name in remove:
        providers.pop(name, None)
        print(f"[OK] removed local-only provider from mirrored config: {name}")
    if not providers:
        cfg.pop("providers", None)
cfg["model"] = "opencode/deepseek-v4.1-flash-free"

def check_paths(value, trail="root"):
    if isinstance(value, str):
        low = value.lower()
        if "c:\\" in low or "c:/" in low:
            raise SystemExit(f"Windows path remains in config at {trail}: {value}")
    elif isinstance(value, dict):
        for k, v in value.items():
            check_paths(v, f"{trail}.{k}")
    elif isinstance(value, list):
        for idx, v in enumerate(value):
            check_paths(v, f"{trail}[{idx}]")

check_paths(cfg)
path.write_text(json.dumps(cfg, indent=2) + "\n", encoding="utf-8")
PY
STUB="$CONFIG_PREP/plugins/billion-context/index.js"
mkdir -p "$(dirname "$STUB")"
printf 'export { default } from "file://%s/billion-context/dist/agent/opencode-native.js";\n' "$NPM_ROOT" > "$STUB"
chmod 600 "$CONFIG_PREP/opencode.jsonc" "$CONFIG_PREP/opencode.jsonc.windows-original" "$STUB"
(
  cd "$CONFIG_PREP"
  npm install --omit=dev --no-audit --no-fund --ignore-scripts
)
[[ -d "$CONFIG_PREP/node_modules/@opencode-ai/plugin" ]] || die "plugin SDK missing after npm install"

git clone -q "$PAYLOAD/repo.bundle" "$REPO_PREP"
git -C "$REPO_PREP" remote set-url origin https://github.com/quackextractor/shattered-pixel-dungeon.git
if git -C "$REPO_PREP" remote get-url upstream >/dev/null 2>&1; then
  git -C "$REPO_PREP" remote set-url upstream https://github.com/00-Evan/shattered-pixel-dungeon.git
else
  git -C "$REPO_PREP" remote add upstream https://github.com/00-Evan/shattered-pixel-dungeon.git
fi
git -C "$REPO_PREP" config user.name "LostSoul"
git -C "$REPO_PREP" config user.email "miro.slezak0601@gmail.com"
HEAD_NOW="$(git -C "$REPO_PREP" rev-parse HEAD)"
[[ "$HEAD_NOW" == "$MANIFEST_HEAD" ]] || die "repo HEAD mismatch: $HEAD_NOW != $MANIFEST_HEAD"
[[ -z "$(git -C "$REPO_PREP" status --porcelain)" ]] || die "repo not clean after clone"
[[ -d "$REPO_PREP/superintelligence" ]] || die "repo missing superintelligence directory"

log "verifying prepared database and tightening permissions"
python3 - "$DATA_PREP/opencode.db" "$STAGE/manifest.json" <<'PY'
import json, sqlite3, sys
db, manifest_path = sys.argv[1], sys.argv[2]
manifest = json.load(open(manifest_path, encoding="utf-8"))
con = sqlite3.connect(f"file:{db}?mode=ro", uri=True)
check = con.execute("PRAGMA quick_check").fetchone()[0]
if check != "ok":
    raise SystemExit(f"prepared db quick_check failed: {check}")
for table in ("session", "message", "part"):
    want = manifest.get("counts", {}).get(table)
    if not isinstance(want, int):
        raise SystemExit(f"missing manifest count for {table}")
    got = con.execute(f"SELECT COUNT(*) FROM {table}").fetchone()[0]
    if got != want:
        raise SystemExit(f"count mismatch for {table}: {got} != {want}")
    print(f"[OK] {table} rows: {got}")
con.close()
PY
for prep in "$CONFIG_PREP" "$ROUTER_PREP" "$DATA_PREP" "$STATE_PREP" "$CACHE_PREP"; do
  chmod 700 "$prep"
  chmod -R u+rwX,go-rwx "$prep"
done
chmod 700 "$HOME_DIR/.cache/opencode" "$HOME_DIR/.config" "$HOME_DIR/.local" "$HOME_DIR/.local/share" "$HOME_DIR/.local/state" 2>/dev/null || true
chmod -R u+rwX,go-rwx "$REPO_PREP"
for secret in "$DATA_PREP/opencode.db" "$DATA_PREP/auth.json" "$CONFIG_PREP/auth.json"; do
  if [[ -f "$secret" ]]; then
    chmod 600 "$secret"
  fi
done
[[ ! -e "$CONFIG_PREP/service.json" ]] || die "unexpected service.json in prepared config"
[[ ! -e "$STATE_PREP/service.json" ]] || die "unexpected service.json in prepared state"
log "prepared targets verified"

log "stopping any existing service before swap"
if [[ -e "$CONFIG_TARGET/service.json" || -e "$STATE_TARGET/service.json" ]]; then
  status_out="$(opencode service status 2>&1 || true)"
  if printf '%s' "$status_out" | grep -Eqi 'running|active|http'; then
    OLD_SERVICE_RUNNING=1
    opencode service stop >/dev/null || die "could not stop existing opencode service"
    for _ in $(seq 1 15); do
      status_out="$(opencode service status 2>&1 || true)"
      if ! printf '%s' "$status_out" | grep -Eqi 'running|active|http'; then
        break
      fi
      sleep 1
    done
    if printf '%s' "$status_out" | grep -Eqi 'running|active|http'; then
      die "existing opencode service is still running"
    fi
    log "stopped existing opencode service"
  fi
fi

for rel in "${RELS[@]}"; do
  target="$HOME_DIR/$rel"
  prep="$target.new-$STAMP"
  [[ -e "$prep" ]] || die "missing prepared tree $prep"
  SWAPPED+=("$rel")
  if [[ -e "$target" || -L "$target" ]]; then
    [[ "$REPLACE" == "1" ]] || die "target exists, refusing to overwrite: $target"
    mkdir -p "$(dirname "$BACKUP_DIR/$rel")"
    mv "$target" "$BACKUP_DIR/$rel"
    log "backed up $target -> $BACKUP_DIR/$rel"
  fi
  mkdir -p "$(dirname "$target")"
  mv "$prep" "$target"
  log "installed $target"
done

log "configuring and starting loopback service"
opencode service set hostname 127.0.0.1 >/dev/null
opencode service set port 4096 >/dev/null
sudo loginctl enable-linger soul

port_check() {
  python3 - <<'PY'
port_hex = "1000"
listeners = []
for path in ("/proc/net/tcp", "/proc/net/tcp6"):
    try:
        lines = open(path).read().splitlines()[1:]
    except FileNotFoundError:
        continue
    for line in lines:
        parts = line.split()
        if len(parts) < 4 or parts[3] != "0A":
            continue
        local = parts[1]
        addr, port = local.rsplit(":", 1)
        if port == port_hex:
            listeners.append((path, addr))
if not listeners:
    raise SystemExit("no listener on port 4096")
loopback = {
    "0100007F",
    "00000000000000000000000001000000",
    "0000000000000000FFFF00000100007F",
}
for path, addr in listeners:
    if addr in ("00000000", "00000000000000000000000000000000"):
        raise SystemExit(f"port 4096 bound to wildcard: {path} {addr}")
if not any(addr in loopback for _, addr in listeners):
    raise SystemExit(f"port 4096 not on loopback: {listeners}")
print("[OK] port 4096 listens only on loopback")
PY
}

opencode service start
READY=0
for _ in $(seq 1 60); do
  if opencode service status >/dev/null 2>&1 && port_check >/dev/null 2>&1; then
    READY=1
    break
  fi
  sleep 2
done
if [[ "$READY" != "1" ]]; then
  opencode service status || true
  port_check || true
  die "service did not become ready within 120 seconds; inspect $DATA_TARGET/log"
fi
opencode service status
port_check
[[ -f "$STATE_TARGET/service.json" ]] || die "service.json missing after start"
chmod 600 "$STATE_TARGET/service.json"
[[ "$(stat -c '%a' "$STATE_TARGET/service.json")" == "600" ]] || die "service.json mode is not 600"

opencode service get | python3 -c 'import json,sys; d=json.load(sys.stdin); assert d.get("hostname")=="127.0.0.1" and int(d.get("port"))==4096, d; print("[OK] service config 127.0.0.1:4096")'
opencode service get
opencode auth list >/dev/null || die "opencode auth list failed"
opencode debug paths | grep -Fq "$DATA_TARGET" || die "opencode data path mismatch"
opencode pair --help >/dev/null || die "opencode pair help failed"
opencode auth login --help >/dev/null || die "opencode auth login help failed"
log "service, config, auth store and CLI verified"

log "verifying permissions and repository state"
stat -c '%a %U:%G %n' "$CONFIG_TARGET" "$DATA_TARGET" "$STATE_TARGET" "$ROUTER_TARGET" "$REPO_TARGET"
for target in "$CONFIG_TARGET" "$DATA_TARGET" "$STATE_TARGET" "$CACHE_TARGET" "$ROUTER_TARGET" "$REPO_TARGET"; do
  [[ "$(stat -c '%a' "$target")" == "700" ]] || die "permissions not 700: $target"
done
[[ "$(stat -c '%a' "$DATA_TARGET/opencode.db")" == "600" ]] || die "db permissions not 600"
if find "$CONFIG_TARGET" "$DATA_TARGET" "$STATE_TARGET" -type f -perm /022 -print -quit | grep -q .; then
  die "group/world writable file found"
fi
log "permissions secure"
git -C "$REPO_TARGET" status --short
git -C "$REPO_TARGET" remote -v
[[ "$(git -C "$REPO_TARGET" rev-parse HEAD)" == "$MANIFEST_HEAD" ]] || die "installed repo HEAD mismatch"
log "remote repo verified"

cat <<EOF

[OK] OpenCode mirror complete on server.
Tunnel from desktop:      ssh -N -L 14096:127.0.0.1:4096 server
Pair via second terminal: ssh -t server "opencode pair --url http://localhost:14096"
Add OpenCode API key:     ssh -t server "opencode auth login"
Repository on server:     $REPO_TARGET
EOF

trap - ERR
if [[ "$CLEANUP" == "1" ]]; then
  cleanup_stage || warn "could not remove stage $STAGE"
fi
