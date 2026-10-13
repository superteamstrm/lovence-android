#!/usr/bin/env python3
"""Merge a JSON batch of translations into `values-<qualifier>/strings.xml`.

Handles all three resource kinds, keyed by the JSON value's type:

    "name": "text"                     -> <string>
    "name": ["a", "b", "c"]            -> <string-array>   (item count must match English)
    "name": {"one": "…", "other": "…"} -> <plurals>        (quantities must match the locale's CLDR set)

Every value is checked against the English source before it is written: `%n$s` / `%n$d` placeholders
must match, and `\\n` must survive. A value that fails is reported and skipped, so a broken
substitution can never reach a build. Entries already in the file are kept unless the batch
overwrites them — including arrays and plurals, which earlier versions of this script silently
dropped because they only ever read `<string>`.

Usage:  python3 tools/add_translations.py <qualifier> <file.json>
        python3 tools/add_translations.py de /tmp/de.json
"""
import json, os, re, sys
import xml.etree.ElementTree as ET
from xml.sax.saxutils import escape

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app/src/main/res")
PLACEHOLDER = re.compile(r"%(?:(\d+)\$)?([sd])")

# Which plural forms a locale actually distinguishes, per CLDR — generated once with
# `babel.Locale.parse(…).plural_form.tags` (Babel 2.18 / CLDR 46) and baked in so the script
# needs no third-party package. A form the language does not use is not merely redundant:
# Android ignores it, so English leaks through at that count. Hence an exact-set check.
PLURALS = {
    "en": ["one", "other"], "af": ["one", "other"],
    "ar": ["zero", "one", "two", "few", "many", "other"],
    "az": ["one", "other"], "bg": ["one", "other"], "bn": ["one", "other"],
    "cs": ["one", "few", "many", "other"], "da": ["one", "other"], "de": ["one", "other"],
    "el": ["one", "other"], "es": ["one", "many", "other"], "es-rMX": ["one", "many", "other"],
    "et": ["one", "other"], "fa": ["one", "other"], "fi": ["one", "other"], "fil": ["one", "other"],
    "fr": ["one", "many", "other"], "fr-rCA": ["one", "many", "other"], "gu": ["one", "other"],
    "hi": ["one", "other"], "hr": ["one", "few", "other"], "hu": ["one", "other"],
    "hy": ["one", "other"], "in": ["other"], "it": ["one", "many", "other"],
    "iw": ["one", "two", "other"], "ja": ["other"], "ka": ["one", "other"], "km": ["other"],
    "kn": ["one", "other"], "ko": ["other"], "lt": ["one", "few", "many", "other"],
    "ml": ["one", "other"], "mn": ["one", "other"], "mr": ["one", "other"], "ms": ["other"],
    "my": ["other"], "nb": ["one", "other"], "ne": ["one", "other"], "nl": ["one", "other"],
    "pa": ["one", "other"], "pl": ["one", "few", "many", "other"],
    "pt": ["one", "many", "other"], "pt-rBR": ["one", "many", "other"],
    "ro": ["one", "few", "other"], "ru": ["one", "few", "many", "other"], "si": ["one", "other"],
    "sk": ["one", "few", "many", "other"], "sl": ["one", "two", "few", "other"],
    "sq": ["one", "other"], "sr": ["one", "few", "other"], "sv": ["one", "other"],
    "ta": ["one", "other"], "te": ["one", "other"], "th": ["other"], "tr": ["one", "other"],
    "uk": ["one", "few", "many", "other"], "ur": ["one", "other"], "uz": ["one", "other"],
    "vi": ["other"], "zh-rCN": ["other"], "zh-rHK": ["other"], "zh-rTW": ["other"],
}
QUANTITY_ORDER = ["zero", "one", "two", "few", "many", "other"]


def unescape(text: str) -> str:
    """ElementTree already resolved `&amp;` and friends; the Android-only escapes are ours to undo."""
    return (text or "").replace("\\'", "'").replace('\\"', '"')


def android_escape(text: str) -> str:
    text = escape(text).replace("'", "\\'").replace('"', '\\"')
    return text.replace("\n", "\\n")


def shape(text: str) -> set:
    return {(m.group(1), m.group(2)) for m in PLACEHOLDER.finditer(text)}


def read(path: str) -> dict:
    """name -> str | list[str] | dict[quantity, str]. Order follows the file."""
    if not os.path.exists(path):
        return {}
    out = {}
    for e in ET.parse(path).getroot():
        name = e.get("name")
        if e.tag == "string":
            out[name] = unescape(e.text)
        elif e.tag == "string-array":
            out[name] = [unescape(i.text) for i in e]
        elif e.tag == "plurals":
            out[name] = {i.get("quantity"): unescape(i.text) for i in e}
    return out


def check(name: str, value, english, quantities: list) -> str:
    """Return a complaint, or "" when the value is safe to write."""
    if kind(value) != kind(english):
        return f"{name}: в английском это {kind(english)}, а в партии {kind(value)}"
    if isinstance(english, list):
        if len(value) != len(english):
            return f"{name}: элементов {len(value)}, а в английском {len(english)}"
        return next((c for a, b in zip(value, english)
                     if (c := check(name, a, b, quantities))), "")
    if isinstance(english, dict):
        if sorted(value) != sorted(quantities):
            return (f"{name}: формы {sorted(value)}, а этот язык различает {quantities} "
                    f"(лишнюю форму Android молча игнорирует — вместо неё покажется английский)")
        # Every form is checked against the English `other`: a language may well mention the count
        # in a form where English does not, but it may never reach for an argument we do not pass.
        for q, text in value.items():
            if not shape(text) <= shape(english["other"]):
                return f"{name}/{q}: подстановки {sorted(shape(text))} выходят за {sorted(shape(english['other']))}"
        return ""
    if shape(value) != shape(english):
        return f"{name}: подстановки не совпали — {sorted(shape(english))} vs {sorted(shape(value))}"
    # The source keeps literal "\n" for a line break; json carries a real newline. Count both the same way.
    if english.count("\\n") != value.count("\n") + value.count("\\n"):
        return f"{name}: разное число переносов строки"
    return ""


def kind(value) -> str:
    return {list: "string-array", dict: "plurals"}.get(type(value), "string")


def settle(value):
    if isinstance(value, list):
        return [settle(v) for v in value]
    if isinstance(value, dict):
        return {q: settle(v) for q, v in value.items()}
    return value.replace("\\n", "\n")


def write(path: str, merged: dict, order: list) -> None:
    with open(path, "w", encoding="utf-8") as f:
        f.write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n')
        for name in order:
            if name not in merged:
                continue
            value = merged[name]
            if isinstance(value, list):
                f.write(f'    <string-array name="{name}">\n')
                for item in value:
                    f.write(f"        <item>{android_escape(item)}</item>\n")
                f.write("    </string-array>\n")
            elif isinstance(value, dict):
                f.write(f'    <plurals name="{name}">\n')
                for q in QUANTITY_ORDER:
                    if q in value:
                        f.write(f'        <item quantity="{q}">{android_escape(value[q])}</item>\n')
                f.write("    </plurals>\n")
            else:
                f.write(f'    <string name="{name}">{android_escape(value)}</string>\n')
        f.write("</resources>\n")


def main() -> int:
    qualifier, payload = sys.argv[1], sys.argv[2]
    if qualifier not in PLURALS:
        print(f"неизвестная локаль {qualifier} — допишите её формы множественного числа в PLURALS")
        return 1
    base = read(os.path.join(RES, "values/strings.xml"))
    new = json.load(open(payload, encoding="utf-8"))

    out_dir = os.path.join(RES, f"values-{qualifier}")
    out_path = os.path.join(out_dir, "strings.xml")
    merged = read(out_path)
    # A name that changed kind in English — a <string> that became <plurals> — leaves a stale entry of
    # the old kind behind. Two kinds under one name is a resource conflict aapt2 refuses, so drop it
    # here and let the batch supply the new one.
    stale = [n for n, v in merged.items() if n in base and kind(v) != kind(base[n])]
    for n in stale:
        del merged[n]
    if stale:
        print(f"  сменили тип, перевод сброшен: {', '.join(stale)}")

    added = updated = 0
    problems = []
    for name, value in new.items():
        english = base.get(name)
        if english is None:
            problems.append(f"{name}: нет такой строки в values/strings.xml")
            continue
        complaint = check(name, value, english, PLURALS[qualifier])
        if complaint:
            problems.append(complaint)
            continue
        if name in merged:
            updated += 1
        else:
            added += 1
        merged[name] = settle(value)

    os.makedirs(out_dir, exist_ok=True)
    write(out_path, merged, list(base))      # English order, so diffs stay readable

    print(f"values-{qualifier}: добавлено {added}, обновлено {updated}, всего {len(merged)} из {len(base)}")
    for p in problems:
        print("  ПРОПУЩЕНО", p)
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
