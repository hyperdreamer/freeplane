#!/usr/bin/env python3
"""Run a Gradle vector under a private Xvfb display managed by Openbox."""

import os
import re
import shutil
import subprocess
import sys
import time
from pathlib import Path

FLAGS = (
    "--add-exports=java.desktop/sun.awt=ALL-UNNAMED",
    "--add-opens=java.desktop/sun.awt.X11=ALL-UNNAMED",
)
INNER = "FREEPLANE_X11_TEST_RUNNER_INNER"


def main():
    args = sys.argv[1:]
    if not args or args[0] != "--" or args.count("--") != 1:
        print("expected -- followed by Gradle argv", file=sys.stderr)
        return 2
    gradle_argv = args[1:]
    if not gradle_argv:
        print("Gradle argv is empty", file=sys.stderr)
        return 2

    if os.environ.get(INNER) != "1":
        missing = [name for name in ("xvfb-run", "openbox", "xprop")
                   if shutil.which(name) is None]
        if missing:
            print("missing X11 test prerequisites: " + ", ".join(missing), file=sys.stderr)
            return 2
        env = os.environ.copy()
        env[INNER] = "1"
        return subprocess.run([
            "xvfb-run", "-a", "--server-args=-screen 0 2560x1600x24",
            sys.executable, str(Path(__file__).resolve()), "--", *gradle_argv
        ], env=env, check=False).returncode

    manager = subprocess.Popen(
        ["openbox", "--sm-disable"], stdin=subprocess.DEVNULL,
        stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
    )
    try:
        deadline = time.monotonic() + 5.0
        ready = False
        while time.monotonic() < deadline and manager.poll() is None:
            remaining = deadline - time.monotonic()
            try:
                probe = subprocess.run(
                    ["xprop", "-root", "_NET_SUPPORTING_WM_CHECK"],
                    capture_output=True, text=True, check=False,
                    timeout=max(0.001, remaining)
                )
            except subprocess.TimeoutExpired:
                break
            match = re.search(r"window id # 0x([0-9a-fA-F]+)", probe.stdout)
            if probe.returncode == 0 and match and int(match.group(1), 16) != 0:
                ready = True
                break
            time.sleep(min(0.05, max(0, deadline - time.monotonic())))
        if not ready:
            print("Openbox readiness failed within five seconds", file=sys.stderr)
            return 2

        env = os.environ.copy()
        env.pop(INNER, None)
        inherited_options = env.get("JAVA_TOOL_OPTIONS", "")
        options = inherited_options.split()
        for flag in FLAGS:
            if flag not in options:
                options.append(flag)
        env["JAVA_TOOL_OPTIONS"] = " ".join(options)
        print("TEST_WINDOW_MANAGER_READY=openbox", file=sys.stderr, flush=True)
        print("TEST_WORKER_JAVA_TOOL_OPTIONS=" + env["JAVA_TOOL_OPTIONS"],
              file=sys.stderr, flush=True)
        return subprocess.run(gradle_argv, env=env, check=False).returncode
    finally:
        if manager.poll() is None:
            manager.terminate()
            try:
                manager.wait(timeout=2)
            except subprocess.TimeoutExpired:
                manager.kill()
                manager.wait()


if __name__ == "__main__":
    raise SystemExit(main())
