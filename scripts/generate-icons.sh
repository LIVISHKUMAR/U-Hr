#!/usr/bin/env bash
# generate-icons.sh — Generate PNG icons from SVG or create placeholder PNGs.
# Requires: ImageMagick (convert) or provides manual instructions.
set -euo pipefail

ICON_DIR="$(cd "$(dirname "$0")/.." && pwd)/packages/web/public/icons"
mkdir -p "$ICON_DIR"

if command -v convert &> /dev/null; then
  echo "==> Generating PNG icons with ImageMagick..."
  # Create a simple blue circle with "U" text as placeholder
  for size in 192 512; do
    convert -size ${size}x${size} xc:'#2563EB' \
      -fill white -font Helvetica -pointsize $((size/3)) -gravity center \
      -annotate 0 'U' \
      "${ICON_DIR}/icon-${size}x${size}.png"
    echo "  Created icon-${size}x${size}.png"
  done

  # Copy to other icon sizes
  cp "${ICON_DIR}/icon-192x192.png" "${ICON_DIR}/icon-72x72.png" 2>/dev/null || true
  cp "${ICON_DIR}/icon-192x192.png" "${ICON_DIR}/icon-96x96.png" 2>/dev/null || true
  cp "${ICON_DIR}/icon-192x192.png" "${ICON_DIR}/icon-128x128.png" 2>/dev/null || true
  cp "${ICON_DIR}/icon-192x192.png" "${ICON_DIR}/icon-144x144.png" 2>/dev/null || true
  cp "${ICON_DIR}/icon-192x192.png" "${ICON_DIR}/icon-152x152.png" 2>/dev/null || true
  cp "${ICON_DIR}/icon-192x192.png" "${ICON_DIR}/icon-384x384.png" 2>/dev/null || true

  echo "==> All icons generated in ${ICON_DIR}"
else
  echo "ImageMagick not found. To generate PNG icons:"
  echo "  1. Install ImageMagick: https://imagemagick.org/script/download.php"
  echo "  2. Run: bash scripts/generate-icons.sh"
  echo ""
  echo "  Or manually create PNG files at these sizes in ${ICON_DIR}:"
  echo "  - icon-72x72.png"
  echo "  - icon-96x96.png"
  echo "  - icon-128x128.png"
  echo "  - icon-144x144.png"
  echo "  - icon-152x152.png"
  echo "  - icon-192x192.png"
  echo "  - icon-384x384.png"
  echo "  - icon-512x512.png"
fi
