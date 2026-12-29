#!/usr/bin/env python3
import argparse
import hashlib
import json
import os
import secrets
import shlex
import shutil
import sqlite3
import subprocess
import sys
import tarfile
import tempfile
import time
from datetime import datetime, timezone
from pathlib import Path

REMOTE_HOME = "/home/soul"
ROOT = Path(__file__).resolve().parents[3]
TOOL_DIR = Path(__file__).resolve().parent
LOCAL_HOME = Path.home()
CONFIG = LOCAL_HOME / ".config" / "opencode"
DATA = LOCAL_HOME / ".local" / "share" / "opencode"
STATE = LOCAL_HOME / ".local" / "state" / "opencode"
CACHE_PACKAGES = LOCAL_HOME / ".cache" / "opencode" / "packages"
ROUTER = LOCAL_HOME / "Documents" / "GitHub" / "opencode-skill-router"
REMOTE_PATHS = [
    f"{REMOTE_HOME}/.config/opencode",
    f"{REMOTE_HOME}/.local/share/opencode",
    f"{REMOTE_HOME}/.local/state/opencode",
    f"{REMOTE_HOME}/.cache/opencode/packages",
    f"{REMOTE_HOME}/Documents/GitHub/opencode-skill-router",
    f"{REMOTE_HOME}/Documents/GitHub/shattered-pixel-dungeon",
]
SSH_OPTS = [
    "-o", "BatchMode=yes",
    "-o", "StrictHostKeyChecking=accept-new",
    "-o", "ServerAliveInterval=30",
    "-o", "ServerAliveCountMax=20",
    "-o", "ConnectTimeout=10",
]


def run(cmd, **kw):
    print("+", " ".join(str(x) for x in cmd[:8]) + (" ..." if len(cmd) > 8 else ""), flush=True)
    return subprocess.run(cmd, check=True, **kw)


def capture(cmd, **kw):
    return subprocess.run(cmd, check=True, text=True, capture_output=True, **kw).stdout.strip()


def sha256_file(path):
    digest = hashlib.sha256()
    with open(path, "rb") as handle:
        while True:
            chunk = handle.read(1024 * 1024 * 8)
            if not chunk:
                break
            digest.update(chunk)
    return digest.hexdigest()


def snapshot_db(source, target):
    if not source.is_file():
        raise RuntimeError(f"source database missing: {source}")
    print(f"Snapshotting SQLite database {source} -> {target}", flush=True)
    src = sqlite3.connect(str(source), timeout=60)
    src.execute("PRAGMA busy_timeout=60000")
    dst = sqlite3.connect(str(target))
    state = {"last": -1}

    def progress(status, remaining, total):
        if total <= 0:
            return
        pct = int((total - remaining) * 100 / total)
        step = pct // 10
        if step != state["last"]:
            state["last"] = step
            print(f"  sqlite backup {pct}%", flush=True)

    src.backup(dst, pages=8192, progress=progress, sleep=0.01)
    integrity = dst.execute("PRAGMA quick_check").fetchone()[0]
    if integrity != "ok":
        raise RuntimeError(f"SQLite quick_check failed: {integrity}")
    counts = {}
    for table in ("session", "message", "part"):
        row = dst.execute(f"SELECT COUNT(*) FROM {table}").fetchone()
        if row is None:
            raise RuntimeError(f"could not count {table}")
        counts[table] = int(row[0])
    dst.execute("PRAGMA journal_mode=DELETE")
    dst.commit()
    dst.close()
    src.close()
    for suffix in ("-wal", "-shm", "-journal"):
        side = Path(str(target) + suffix)
        if side.exists():
            side.unlink()
    print(f"  database snapshot ok, counts={counts}", flush=True)
    return counts


def add_tree(tar, source, arcname, skip_names=()):
    if not source.exists():
        print(f"  skip missing {source}")
        return False

    def filter_func(info):
        name = Path(info.name).name
        if name in skip_names:
            return None
        return info

    tar.add(str(source), arcname=arcname, filter=filter_func)
    return True


def build_payload(stage, stamp):
    payload = stage / "payload"
    payload.mkdir(mode=0o700)
    counts = snapshot_db(DATA / "opencode.db", stage / "opencode.db")
    add_tree_files = (
        (CONFIG, "payload/config", ("node_modules", "service.json")),
        (ROUTER, "payload/skill-router", ()),
        (DATA, "payload/data", ("opencode.db", "opencode.db-wal", "opencode.db-shm", "opencode.db-journal")),
        (CACHE_PACKAGES, "payload/cache-packages", ()),
    )
    tar_path = stage / "payload.tar"
    print(f"Creating {tar_path}", flush=True)
    with tarfile.open(tar_path, "w") as tar:
        for source, arcname, skip in add_tree_files:
            print(f"  adding {source} -> {arcname}", flush=True)
            add_tree(tar, source, arcname, skip)
        state_dir = payload / "state"
        state_dir.mkdir(parents=True, exist_ok=True)
        for name in ("model.json", "prompt-history.jsonl", "session.json"):
            item = STATE / name
            if item.is_file():
                shutil.copy2(item, state_dir / name)
        tar.add(str(state_dir), arcname="payload/state")
        head = capture(["git", "-C", str(ROOT), "rev-parse", "HEAD"])
        branch = capture(["git", "-C", str(ROOT), "rev-parse", "--abbrev-ref", "HEAD"])
        bundle = payload / "repo.bundle"
        run(["git", "-C", str(ROOT), "bundle", "create", str(bundle), "--all"])
        run(["git", "-C", str(ROOT), "bundle", "verify", str(bundle)], stdout=subprocess.DEVNULL)
        tar.add(str(bundle), arcname="payload/repo.bundle")
    manifest = {
        "stamp": stamp,
        "created": datetime.now(timezone.utc).isoformat(),
        "head": head,
        "branch": branch,
        "counts": counts,
        "files": {
            "payload.tar": {"size": tar_path.stat().st_size, "sha256": sha256_file(tar_path)},
            "opencode.db": {"size": (stage / "opencode.db").stat().st_size, "sha256": sha256_file(stage / "opencode.db")},
        },
    }
    (stage / "manifest.json").write_text(json.dumps(manifest, indent=2), encoding="utf-8")
    print(f"Local HEAD {head} ({branch}); manifest written.", flush=True)
    return manifest


def preflight(args, stage_parent):
    print("Preflight checks", flush=True)
    for label, path in (("config", CONFIG), ("data", DATA), ("skill-router", ROUTER), ("repo", ROOT / ".git")):
        if not path.exists():
            raise SystemExit(f"Missing local {label}: {path}")
    if not (DATA / "opencode.db").is_file():
        raise SystemExit(f"Missing local database: {DATA / 'opencode.db'}")
    dirty = capture(["git", "-C", str(ROOT), "status", "--porcelain"])
    if dirty and not args.allow_dirty:
        raise SystemExit("Local repo has uncommitted/untracked files; commit them first or pass --allow-dirty.")
    ssh_base = ["ssh", *SSH_OPTS, args.server]
    result = subprocess.run(ssh_base + ["true"], capture_output=True, text=True)
    if result.returncode != 0:
        raise SystemExit(f"Cannot reach ssh host '{args.server}' with key auth: {result.stderr.strip()}")
    db_size = (DATA / "opencode.db").stat().st_size
    local_free = shutil.disk_usage(stage_parent).free
    if local_free < db_size + 4 * 1024 ** 3:
        raise SystemExit(
            f"Not enough local disk space: need database size plus 4 GB, have {(local_free - db_size) // 1024**3} GB spare"
        )
    remote_script = "; ".join(
        [
            "set -eu",
            "for t in python3 curl tar xz git sha256sum stat find sudo ssh; do command -v $t >/dev/null || { echo MISSING:$t; exit 1; }; done",
            "sudo -n true || { echo MISSING:passwordless-sudo; exit 1; }",
            "curl -fsSI --max-time 15 https://nodejs.org/dist/v26.15.1/node-v26.15.1-linux-x64.tar.xz >/dev/null || { echo MISSING:nodejs-url; exit 1; }",
            "curl -fsSI --max-time 15 https://registry.npmjs.org/@opencode%2fcli >/dev/null || { echo MISSING:npm-url; exit 1; }",
            "curl -fsSI --max-time 15 https://github.com/adoptium/temurin24-binaries/releases/download/jdk-24.0.2%2B12/OpenJDK24U-jdk_x64_linux_hotspot_24.0.2_12.tar.gz >/dev/null || { echo MISSING:jdk-url; exit 1; }",
            "for p in " + " ".join(shlex.quote(p) for p in REMOTE_PATHS) + "; do [ -e \"$p\" ] && echo PRESENT:$p || true; done",
            "df -Pk /home/soul | awk 'NR==2{print \"FREEKB:\" $4}'",
        ]
    )
    check = subprocess.run(ssh_base + [remote_script], capture_output=True, text=True)
    if check.returncode != 0:
        raise SystemExit(f"Remote preflight failed: {check.stdout.strip()} {check.stderr.strip()}")
    lines = check.stdout.splitlines()
    existing = [line for line in lines if line.startswith("PRESENT:")]
    if existing and not args.replace:
        raise SystemExit("Remote targets already exist; rerun with --replace to back them up first:\n" + "\n".join(existing))
    free_lines = [line for line in lines if line.startswith("FREEKB:")]
    if not free_lines:
        raise SystemExit("Could not read remote free space")
    remote_free_kb = int(free_lines[0].split(":", 1)[1])
    if remote_free_kb * 1024 < db_size * 2 + 5 * 1024 ** 3:
        raise SystemExit(f"Not enough remote disk space: {remote_free_kb // 1024**2} MB free")


def transfer(args, stage, stamp, remote_stage):
    ssh_base = ["ssh", *SSH_OPTS, args.server]
    run(
        ssh_base
        + [
            f"test ! -e {shlex.quote(remote_stage)} && mkdir -m 700 {shlex.quote(remote_stage)} && "
            f"printf '%s' {shlex.quote(stamp)} > {shlex.quote(remote_stage)}/.owned-by-sync"
        ]
    )
    files = ["payload.tar", "manifest.json", "opencode.db", "remote_setup.sh"]
    for name in files:
        source = stage / name
        if not source.exists():
            raise SystemExit(f"Missing stage file {source}")
        print(f"Transferring {name} ({source.stat().st_size / 1024**3:.2f} GB)", flush=True)
        run(["scp", "-C", *SSH_OPTS, str(source), f"{args.server}:{remote_stage}/{name}"])


def execute_remote(args, stamp, remote_stage):
    replace = " --replace" if args.replace else ""
    cleanup = "" if args.keep_staging else " --cleanup-stage"
    cmd = f"bash {shlex.quote(remote_stage)}/remote_setup.sh {shlex.quote(remote_stage)}{replace}{cleanup}"
    run(["ssh", *SSH_OPTS, args.server, cmd])


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--replace", action="store_true")
    parser.add_argument("--keep-staging", action="store_true")
    parser.add_argument("--allow-dirty", action="store_true")
    parser.add_argument("--server", default="server")
    args = parser.parse_args()
    staging_root = Path(tempfile.gettempdir()) / "opencode"
    staging_root.mkdir(parents=True, exist_ok=True)
    preflight(args, staging_root)
    stamp = time.strftime("%Y%m%d-%H%M%S") + "-" + secrets.token_hex(3)
    stage = staging_root / f"sync-{stamp}"
    stage.mkdir(mode=0o700)
    (stage / ".owned-by-sync").write_text(stamp, encoding="utf-8")
    shutil.copy2(TOOL_DIR / "remote_setup.sh", stage / "remote_setup.sh")
    raw_script = (stage / "remote_setup.sh").read_bytes()
    (stage / "remote_setup.sh").write_bytes(raw_script.replace(b"\r\n", b"\n"))
    started = time.time()
    manifest = build_payload(stage, stamp)
    remote_stage = f"{REMOTE_HOME}/opencode-sync-{stamp}"
    print(f"Remote stage: {remote_stage}", flush=True)
    try:
        transfer(args, stage, stamp, remote_stage)
        execute_remote(args, stamp, remote_stage)
    except subprocess.CalledProcessError as exc:
        print(f"[ERROR] Sync failed with exit code {exc.returncode}; local staging kept at {stage}", file=sys.stderr)
        raise
    print(f"Sync finished in {time.time() - started:.1f}s", flush=True)
    print(f"Local staging: {stage}", flush=True)
    print(f"Remote staging: {remote_stage}", flush=True)
    if not args.keep_staging:
        try:
            shutil.rmtree(stage)
            print("Local staging removed.", flush=True)
        except Exception as exc:
            print(f"[WARN] Could not remove local staging {stage}: {exc}", file=sys.stderr)
    print("Complete.", flush=True)


if __name__ == "__main__":
    main()
