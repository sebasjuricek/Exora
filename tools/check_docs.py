"""Check Markdown navigation, documentation layout and Patchouli guide references."""
from functools import cache
import json
import os
from pathlib import Path
import re
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
RESOURCES = ROOT / "src/main/resources"
BOOK = RESOURCES / "assets/exora/patchouli_books/guidebook/en_us"


DOCS = ROOT / "docs"
INDEX = DOCS / "README.md"
# Inline links, images, and reference definitions, including optional titles.
LINK = re.compile(r'(?:\]\(\s*|^\s{0,3}\[[^]]+\]:\s*)(?:<([^>]+)>|((?:[^\s()<>]|\([^()\s]*\))+))')
RETIRED_PATH = re.compile(r'(?:^|[\s(`/])(?:docs/)?(?:baseline|archive|archives|superseded)/', re.I)
EDITION = re.compile(r'(?:^|_)(?:V\d+|20\d{2}|OLD|NEW|FINAL|LATEST|ARCHIVE|SUPERSEDED)(?:_|$)')


def prose(path):
    """Ignore fenced snippets when looking for headings or navigation."""
    fence = None
    for number, text in enumerate(path.read_text(encoding="utf8").splitlines(), 1):
        marker = text.lstrip()[:3]
        if marker in ("~~~", "```") and fence in (None, marker):
            fence = None if fence else marker
        elif not fence:
            yield number, text


@cache
def anchors(path):
    result = set()
    for _, text in prose(path):
        match = re.match(r"^#{1,6} (.+)$", text)
        if not match:
            continue
        heading = re.sub(r"\[([^]]+)]\([^)]+\)", r"\1", match[1])
        base = re.sub(r"[^\w -]", "", heading.lower().strip()).replace(" ", "-")
        slug = base
        index = 0
        while slug in result:
            index += 1
            slug = f"{base}-{index}"
        result.add(slug)
    return result


@cache
def names(folder):
    return {entry.name for entry in folder.iterdir()}


def exact_path(target):
    """Catch case mistakes on Windows before they reach the Linux build."""
    if not target.is_relative_to(ROOT) or not target.exists() or not target.resolve().is_relative_to(ROOT):
        return False
    folder = ROOT
    for part in target.relative_to(ROOT).parts:
        if part not in names(folder):
            return False
        folder /= part
    return True


def check_markdown(path, indexed):
    for line, text in prose(path):
        location = f"{path.relative_to(ROOT)}:{line}"
        if RETIRED_PATH.search(text):
            yield f"{location} retired documentation path"
        for match in LINK.finditer(text):
            href = match[1] or match[2]
            link = urlsplit(href)
            if link.scheme or link.netloc:
                continue
            # resolve() can silently correct letter case on Windows.
            target = Path(os.path.abspath(path.parent / unquote(link.path))) if link.path else path
            if not exact_path(target):
                yield f"{location} missing or incorrectly cased {href}"
            elif link.fragment and target.suffix == ".md" and unquote(link.fragment) not in anchors(target):
                yield f"{location} missing heading {href}"
            elif path == INDEX:
                indexed.add(target)


def check_library():
    pages = sorted([*ROOT.glob("*.md"), *DOCS.rglob("*.md")])
    indexed = set()
    for page in pages:
        yield from check_markdown(page, indexed)
    for page in pages:
        if page == INDEX:
            continue
        if page not in indexed:
            yield f"{page.relative_to(ROOT)} needs a link from docs/README.md"
        if page.is_relative_to(DOCS):
            if page.parent != DOCS or not re.fullmatch(r"[A-Z][A-Z0-9]*(?:_[A-Z0-9]+)*", page.stem):
                yield f"{page.relative_to(ROOT)} use a flat uppercase subject name"
            if EDITION.search(page.stem):
                yield f"{page.relative_to(ROOT)} use a subject name without a revision"
    if not INDEX.is_file() or "how-to-update-documentation" not in anchors(INDEX):
        yield "Missing docs/README.md or How to Update Documentation"
    for entry in DOCS.iterdir():
        if entry.is_dir() and entry.name != "images":
            yield f"Unexpected documentation directory: {entry.name}"


def check_book():
    entries = sorted((BOOK / "entries").rglob("*.json"))
    if not entries:
        yield "Missing Exora Guidebook entries"
    for path in entries:
        text = path.read_text(encoding="utf8")
        entry = json.loads(text)
        category = entry["category"].removeprefix("exora:")
        if not (BOOK / "categories" / f"{category}.json").is_file():
            yield f"{path.name} missing category {category}"
        for slug in re.findall(r"\$\(l:(?:exora:)?([\w/-]+)\)", text):
            if not (BOOK / "entries" / f"{slug}.json").is_file():
                yield f"{path.name} missing entry {slug}"
        for page in entry["pages"]:
            for key in ("recipe", "recipe2"):
                recipe = page.get(key, "")
                target = RESOURCES / "data/exora/recipe" / (recipe.removeprefix("exora:") + ".json")
                if recipe.startswith("exora:") and not target.is_file():
                    yield f"{path.name} missing {recipe}"


if __name__ == "__main__":
    errors = list(check_library())
    errors.extend(check_book())
    if errors:
        raise SystemExit("\n".join(errors))
    print("Checked documentation layout, index coverage, Markdown links and Exora Guidebook references.")
