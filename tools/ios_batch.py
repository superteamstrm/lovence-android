#!/usr/bin/env python3
"""Emit `add_translations.py` JSON batches for a named set of keys, lifted from the iOS app.

Why not `import_ios_translations.py`: that one rewrites `values-<qualifier>/strings.xml` from
scratch, so it drops every entry iOS has no answer for — the hand-filled gaps, the arrays and the
plurals. This writes a batch instead, which `add_translations.py` merges and validates.

Matching is by English text, not by key, exactly as the importer does — the two projects name
things differently.

Usage:  python3 tools/ios_batch.py <outdir> <key> [<key> …]
"""
import json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import importlib

imp = importlib.import_module("import_ios_translations")


def main() -> int:
    outdir, keys = sys.argv[1], set(sys.argv[2:])
    os.makedirs(outdir, exist_ok=True)

    src = open(os.path.join(imp.RES, "values/strings.xml"), encoding="utf-8").read()
    import html, re
    ours = {m.group(1): html.unescape(m.group(2)).replace("\\'", "'").replace('\\"', '"').strip()
            for m in re.finditer(r'<string name="([^"]+)"[^>]*>(.*?)</string>', src, re.S)}
    wanted = {k: ours[k] for k in keys if k in ours}
    missing = keys - set(wanted)
    if missing:
        print(f"нет в values/strings.xml: {sorted(missing)}")

    en = imp.read_strings(os.path.join(imp.IOS, "en.lproj/Localizable.strings"))
    by_text = {}
    for key, value in en.items():
        by_text.setdefault(imp.norm(value), key)

    pairs = [(name, by_text[imp.norm(text)], text) for name, text in wanted.items()
             if imp.norm(text) in by_text]
    print(f"ключей просили: {len(keys)}   нашли в iOS: {len(pairs)}   нет в iOS: {len(wanted) - len(pairs)}")
    for name in sorted(set(wanted) - {p[0] for p in pairs}):
        print(f"  нет в iOS: {name}")

    for lproj, qualifier in sorted(imp.LOCALES.items()):
        path = os.path.join(imp.IOS, f"{lproj}.lproj/Localizable.strings")
        if not os.path.exists(path):
            continue
        loc = imp.read_strings(path)
        batch = {}
        for name, key, english in pairs:
            value = loc.get(key)
            if value is None or not value.strip() or value == en[key]:
                continue
            value = imp.positionalise(imp.ios_to_android(value))
            if imp.shape(value) != imp.shape(english):
                continue
            batch[name] = value
        if batch:
            with open(os.path.join(outdir, f"{qualifier}.json"), "w", encoding="utf-8") as f:
                json.dump(batch, f, ensure_ascii=False, indent=1)
        print(f"{qualifier:12} {len(batch):4}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
