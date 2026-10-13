#!/usr/bin/env python3
"""Lift the iOS translations into Android `values-xx/strings.xml`.

Our English copy was ported from the iOS redesign, so most strings exist there already — professionally
translated into 29 locales. We match by *English text*, not by key, because the two projects name things
differently, then rewrite iOS format specifiers (`%@`, `%lld`) into Android ones (`%s`, `%d`).

A string is only written when the placeholder shape of the translation matches ours exactly; anything else
is skipped and reported, so a bad substitution can never ship. Missing strings fall back to English at runtime.

Usage:  python3 tools/import_ios_translations.py [--dry-run]
"""
import html, os, re, sys, unicodedata
from xml.sax.saxutils import escape

IOS = "/Users/anna/Documents/lovence/moodtrackerv1/moodTracker/Resources/Localization"
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app/src/main/res")

# iOS .lproj name -> Android resource qualifier
LOCALES = {
    "ar": "ar", "cs": "cs", "da": "da", "de": "de", "es": "es", "es-MX": "es-rMX", "fr": "fr",
    "fr-CA": "fr-rCA", "he": "iw", "hi": "hi", "hu": "hu", "id": "in", "it": "it", "ja": "ja",
    "ko": "ko", "nl": "nl", "pl": "pl", "pt": "pt", "pt-BR": "pt-rBR", "ro": "ro", "sv": "sv",
    "th": "th", "tr": "tr", "vi": "vi", "zh-Hans": "zh-rCN", "zh-Hant": "zh-rTW", "zh-HK": "zh-rHK",
}
# Hebrew and Indonesian keep their legacy Android codes (iw/in) — the platform resolves them, "he"/"id" do not.

LINE = re.compile(r'^"((?:[^"\\]|\\.)*)"\s*=\s*"((?:[^"\\]|\\.)*)";\s*$')


def unquote(s: str) -> str:
    return s.replace('\\"', '"').replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\")


def read_strings(path: str) -> dict:
    out = {}
    with open(path, encoding="utf-8") as f:
        for line in f:
            m = LINE.match(line.strip())
            if m:
                out[unquote(m.group(1))] = unquote(m.group(2))
    return out


def ios_to_android(text: str) -> str:
    """`%@`/`%lld` -> `%s`/`%d`, keeping any positional index."""
    text = re.sub(r"%(\d+\$)?@", lambda m: f"%{m.group(1) or ''}s", text)
    text = re.sub(r"%(\d+\$)?l?l?d", lambda m: f"%{m.group(1) or ''}d", text)
    return text


PLACEHOLDER = re.compile(r"%(?:(\d+)\$)?([sd])")


def positionalise(text: str) -> str:
    """iOS writes `%@` where we write `%1$s`. Non-positional specifiers are consumed in appearance order,
    so numbering them by appearance is exact. Already-positional ones are left alone — a translation is
    allowed to reorder arguments, and that is the whole point of the index."""
    if PLACEHOLDER.search(text) and all(m.group(1) for m in PLACEHOLDER.finditer(text)):
        return text
    n = 0

    def renumber(m):
        nonlocal n
        if m.group(1):
            return m.group(0)
        n += 1
        return f"%{n}${m.group(2)}"

    return PLACEHOLDER.sub(renumber, text)


def shape(text: str) -> set:
    """Which argument is used, and as what. A translation that drops one, or changes %s to %d, is rejected."""
    return {(m.group(1), m.group(2)) for m in PLACEHOLDER.finditer(positionalise(text))}


def norm(text: str) -> str:
    """Match key: placeholders blanked, whitespace collapsed, typographic punctuation folded."""
    text = re.sub(r"%(?:\d+\$)?[sd@]|%lld", "\x00", text)
    text = unicodedata.normalize("NFKC", text)
    for a, b in [("’", "'"), ("‘", "'"), ("“", '"'), ("”", '"'), ("—", "-"), ("–", "-"), (" ", " ")]:
        text = text.replace(a, b)
    return re.sub(r"\s+", " ", text).strip().lower()


def android_escape(text: str) -> str:
    text = escape(text)                      # & < >
    text = text.replace("'", "\\'").replace('"', '\\"')
    return text.replace("\n", "\\n")


def main() -> int:
    dry = "--dry-run" in sys.argv
    src = open(os.path.join(RES, "values/strings.xml"), encoding="utf-8").read()
    ours = [(m.group(1), html.unescape(m.group(2)).replace("\\'", "'").replace('\\"', '"').strip())
            for m in re.finditer(r'<string name="([^"]+)"[^>]*>(.*?)</string>', src, re.S)]
    # `translatable="false"` strings are ours alone — never localise them.
    frozen = {m.group(1) for m in re.finditer(r'<string name="([^"]+)"[^>]*translatable="false"', src)}

    en = read_strings(os.path.join(IOS, "en.lproj/Localizable.strings"))
    by_text = {}
    for key, value in en.items():
        by_text.setdefault(norm(value), key)

    pairs = []          # (android name, ios key, our english)
    for name, text in ours:
        if name in frozen:
            continue
        key = by_text.get(norm(text))
        if key:
            pairs.append((name, key, text))
    print(f"наших строк: {len(ours)}   нашли в iOS: {len(pairs)}   нет в iOS: {len(ours) - len(pairs)}")

    report = []
    for lproj, qualifier in sorted(LOCALES.items()):
        path = os.path.join(IOS, f"{lproj}.lproj/Localizable.strings")
        if not os.path.exists(path):
            report.append((qualifier, 0, 0, "нет файла"))
            continue
        loc = read_strings(path)
        rows, skipped = [], 0
        for name, key, english in pairs:
            value = loc.get(key)
            if value is None or value.strip() == "" or value == en[key]:
                skipped += 1
                continue
            value = positionalise(ios_to_android(value))
            if shape(value) != shape(english):      # placeholder mismatch — never ship it
                skipped += 1
                continue
            rows.append((name, value))
        report.append((qualifier, len(rows), skipped, ""))
        if dry:
            continue
        out_dir = os.path.join(RES, f"values-{qualifier}")
        os.makedirs(out_dir, exist_ok=True)
        with open(os.path.join(out_dir, "strings.xml"), "w", encoding="utf-8") as f:
            f.write('<?xml version="1.0" encoding="utf-8"?>\n')
            f.write(f"<!-- Imported from the iOS app ({lproj}) by tools/import_ios_translations.py. Do not edit by hand. -->\n")
            f.write("<resources>\n")
            for name, value in rows:
                f.write(f'    <string name="{name}">{android_escape(value)}</string>\n')
            f.write("</resources>\n")

    print(f"\n{'локаль':10} {'строк':>6} {'пропущено':>10}")
    for qualifier, n, skipped, note in report:
        print(f"{qualifier:10} {n:6} {skipped:10} {note}")
    print("\n(пропущено = в iOS нет перевода, он совпадает с английским, или не сошлись подстановки)")
    if dry:
        print("\n--dry-run: ничего не записано")
    return 0


if __name__ == "__main__":
    sys.exit(main())
