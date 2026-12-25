"""Check the repository's inline Markdown links and Patchouli guide references."""
from functools import cache
import json
from pathlib import Path
import re
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
RESOURCES = ROOT / "src/main/resources"
BOOK = RESOURCES / "assets/exora/patchouli_books/guidebook/en_us"


@cache
def anchors(path):
    result = set()
    for heading in re.findall(r"^#{1,6} (.+)$", path.read_text(encoding="utf8"), re.M):
        heading = re.sub(r"\[([^]]+)]\([^)]+\)", r"\1", heading)
        base = re.sub(r"[^\w -]", "", heading.lower().strip()).replace(" ", "-")
        slug = base
        index = 0
        while slug in result:
            index += 1
            slug = f"{base}-{index}"
        result.add(slug)
    return result


def check_markdown(path):
    fence = None
    for line, text in enumerate(path.read_text(encoding="utf8").splitlines(), 1):
        marker = text.lstrip()[:3]
        if marker in ("~~~", "```") and fence in (None, marker):
            fence = None if fence else marker
            continue
        if fence:
            continue
        for href in re.findall(r"\]\(([^()\s]+)\)", text):
            link = urlsplit(href)
            if link.scheme or link.netloc:
                continue
            target = (path.parent / unquote(link.path)).resolve() if link.path else path
            if not target.is_relative_to(ROOT) or not target.exists():
                yield f"{path.relative_to(ROOT)}:{line} missing {href}"
            elif link.fragment and target.suffix == ".md" and unquote(link.fragment) not in anchors(target):
                yield f"{path.relative_to(ROOT)}:{line} missing heading {href}"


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
    pages = sorted([*ROOT.glob("*.md"), *(ROOT / "docs").rglob("*.md")])
    errors = [error for page in pages for error in check_markdown(page)]
    errors.extend(check_book())
    if errors:
        raise SystemExit("\n".join(errors))
    print(f"Checked local links in {len(pages)} Markdown files and Exora Guidebook references.")
