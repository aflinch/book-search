#!/usr/bin/env bash
set -euo pipefail

# Downloads the official Project Gutenberg catalog CSV (public archive, no API key).
# Source: https://www.gutenberg.org/cache/epub/feeds/pg_catalog.csv
#
# Usage:
#   ./scripts/download-data.sh

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RAW_CSV="$ROOT_DIR/data/pg_catalog.csv"
SOURCE_URL="https://www.gutenberg.org/cache/epub/feeds/pg_catalog.csv"

mkdir -p "$ROOT_DIR/data"

if [ -f "$RAW_CSV" ]; then
  echo "Already downloaded: $RAW_CSV"
  exit 0
fi

echo "Downloading $SOURCE_URL ..."
curl -fL --retry 2 "$SOURCE_URL" -o "$RAW_CSV"
echo "Saved $RAW_CSV ($(wc -l < "$RAW_CSV" | tr -d ' ') lines)"
