#!/usr/bin/env python3
"""Clean and validate the Project Gutenberg catalog CSV into the columns books expects.

Input:  data/pg_catalog.csv   (raw archive download)
Output: data/books.csv        (title,author,publication_year,description)

Run:    python3 scripts/prepare-gutenberg.py
"""

import argparse
import csv
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_INPUT = ROOT / "data" / "pg_catalog.csv"
DEFAULT_OUTPUT = ROOT / "data" / "books.csv"
MAX_YEAR = 2100
MIN_YEAR = 1400
MAX_DESCRIPTION_LEN = 1500

YEAR_RE = re.compile(r"^(\d{4})-\d{2}-\d{2}$")
TRAILING_YEARS_RE = re.compile(r"[,\s]*\(?\d{3,4}(?:\s*-\s*\d{3,4})?\)?\s*$")
MULTI_SPACE_RE = re.compile(r"\s+")


def clean_author(raw: str) -> str:
    """Turn 'Jefferson, Thomas, 1743-1826' into 'Thomas Jefferson'."""
    if not raw:
        return ""
    names = []
    for part in raw.split(";"):
        name = TRAILING_YEARS_RE.sub("", part).strip()
        if "," in name:
            last, first = name.split(",", 1)
            name = f"{first.strip()} {last.strip()}".strip()
        name = MULTI_SPACE_RE.sub(" ", name)
        if name:
            names.append(name)
    return "; ".join(names)


def parse_year(issued: str):
    """Use the Gutenberg edition issue year as publication_year (see README caveat)."""
    match = YEAR_RE.match(issued.strip())
    if not match:
        return None
    year = int(match.group(1))
    return year if MIN_YEAR <= year <= MAX_YEAR else None


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--input", type=Path, default=DEFAULT_INPUT)
    parser.add_argument("--output", type=Path, default=DEFAULT_OUTPUT)
    parser.add_argument("--limit", type=int, default=0, help="Stop after N valid rows (0 = all)")
    args = parser.parse_args()

    if not args.input.is_file():
        raise SystemExit(f"Input not found: {args.input}. Run scripts/download-data.sh first.")

    stats = {"read": 0, "kept": 0, "skipped_language_or_type": 0, "skipped_title": 0, "null_year": 0}

    with args.input.open(newline="", encoding="utf-8", errors="replace") as src, \
         args.output.open("w", newline="", encoding="utf-8") as dst:
        reader = csv.DictReader(src)
        writer = csv.writer(dst)
        writer.writerow(["title", "author", "publication_year", "description"])

        for row in reader:
            stats["read"] += 1
            if (row.get("Type") or "").strip() != "Text" or (row.get("Language") or "").strip() != "en":
                stats["skipped_language_or_type"] += 1
                continue

            title = MULTI_SPACE_RE.sub(" ", (row.get("Title") or "").strip())
            if not title:
                stats["skipped_title"] += 1
                continue

            author = clean_author(row.get("Authors") or "")
            year = parse_year(row.get("Issued") or "")
            if year is None:
                stats["null_year"] += 1

            subjects = MULTI_SPACE_RE.sub(" ", (row.get("Subjects") or "").strip())
            description = subjects[:MAX_DESCRIPTION_LEN]

            writer.writerow([title, author, year if year is not None else "", description])
            stats["kept"] += 1
            if args.limit and stats["kept"] >= args.limit:
                break

    print(f"Wrote {args.output}")
    for key, value in stats.items():
        print(f"  {key}: {value}")


if __name__ == "__main__":
    main()
