#!/bin/sh
# Renders every wireframe source (docs/ui/src/*.html) to docs/ui/<name>.png.
# Needs Google Chrome; Python with Pillow is optional (crops the white margin).
# Usage (Git Bash or Linux/macOS shell): sh docs/ui/src/render.sh
# CHROME can point to another Chrome or Chromium binary.
cd "$(dirname "$0")" || exit 1
CHROME="${CHROME:-/c/Program Files/Google/Chrome/Application/chrome.exe}"
for f in *.html; do
  name=$(basename "$f" .html)
  width=1340
  case $name in 11-*) width=800 ;; esac
  out="$(pwd)/../$name.png"
  src="file://$(pwd)/$f"
  if command -v cygpath >/dev/null 2>&1; then
    out=$(cygpath -w "$out"); src="file:///$(cygpath -m "$(pwd)/$f")"
  fi
  "$CHROME" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=1 \
    --window-size=$width,1800 --screenshot="$out" "$src" >/dev/null 2>&1
  python - "$out" <<'EOF' 2>/dev/null
import sys
from PIL import Image, ImageChops
p = sys.argv[1]
im = Image.open(p).convert("RGB")
box = ImageChops.difference(im, Image.new("RGB", im.size, (255, 255, 255))).getbbox()
im.crop((0, 0, min(im.width, box[2] + 20), min(im.height, box[3] + 20))).save(p, optimize=True)
EOF
  echo "$name.png"
done
