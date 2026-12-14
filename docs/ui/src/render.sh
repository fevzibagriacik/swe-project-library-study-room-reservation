#!/bin/sh
# Renders every wireframe source (docs/ui/src/*.html) twice: light mode to docs/ui/<name>.png
# and dark mode (?dark, see theme.js) to docs/ui/<name>-dark.png.
# Needs Google Chrome; Python with Pillow is optional (crops the empty margin).
# Usage (Git Bash or Linux/macOS shell): sh docs/ui/src/render.sh
# CHROME can point to another Chrome or Chromium binary.
cd "$(dirname "$0")" || exit 1
CHROME="${CHROME:-/c/Program Files/Google/Chrome/Application/chrome.exe}"
for f in *.html; do
  name=$(basename "$f" .html)
  width=1340
  case $name in 11-*) width=800 ;; esac
  for mode in light dark; do
    suffix=""; query=""
    [ "$mode" = dark ] && suffix="-dark" && query="?dark"
    out="$(pwd)/../$name$suffix.png"
    src="file://$(pwd)/$f$query"
    if command -v cygpath >/dev/null 2>&1; then
      out=$(cygpath -w "$out"); src="file:///$(cygpath -m "$(pwd)/$f")$query"
    fi
    "$CHROME" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=1 \
      --window-size=$width,1800 --screenshot="$out" "$src" >/dev/null 2>&1
    python - "$out" <<'PY' 2>/dev/null
import sys
from PIL import Image, ImageChops
p = sys.argv[1]
im = Image.open(p).convert("RGB")
bg = Image.new("RGB", im.size, im.getpixel((im.width - 1, im.height - 1)))
box = ImageChops.difference(im, bg).getbbox()
im.crop((0, 0, min(im.width, box[2] + 20), min(im.height, box[3] + 20))).save(p, optimize=True)
PY
    echo "$name$suffix.png"
  done
done
