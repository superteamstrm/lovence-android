#!/usr/bin/env python3
"""Translate the bundled content JSONs (assets/content) locale by locale.

The files store every text as a per-locale map, exactly as iOS writes them. The fields are
addressed by their position in a stable depth-first walk, so a translation batch is just a
list of strings in that order — no paths repeated, nothing to mistype.

    python3 tools/content_tr.py list courses [from] [to]      # numbered English source
    python3 tools/content_tr.py add  courses ru batch.json    # {"0": "…", "1": "…"}
    python3 tools/content_tr.py status                        # coverage per locale

A batch is refused when a translation drops a `**bold**` marker, changes the number of line
breaks, or comes back empty — the same guard `add_translations.py` applies to the UI strings.
"""
import json
import os
import sys

ROOT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'app/src/main/assets/content')
FILES = ['courses', 'recovery_journey', 'portrait', 'ready_when_you_are']


def fields(node, out):
    """Every per-locale map in the document, depth first — the order the batches use."""
    if isinstance(node, dict):
        if 'en' in node and isinstance(node.get('en'), str):
            out.append(node)
            return
        for v in node.values():
            fields(v, out)
    elif isinstance(node, list):
        for v in node:
            fields(v, out)
    return out


def load(name):
    with open(os.path.join(ROOT, f'{name}.json'), encoding='utf-8') as f:
        return json.load(f)


def save(name, doc):
    with open(os.path.join(ROOT, f'{name}.json'), 'w', encoding='utf-8') as f:
        json.dump(doc, f, ensure_ascii=False, separators=(',', ':'))   # compact: the file ships in the APK


def check(src, dst):
    if not dst.strip():
        return 'empty'
    if src.count('\n') != dst.count('\n'):
        return f'line breaks {src.count(chr(10))} != {dst.count(chr(10))}'
    if src.count('**') != dst.count('**'):
        return f'bold markers {src.count("**")} != {dst.count("**")}'
    return None


def cmd_list(name, lo=0, hi=None):
    items = fields(load(name), [])
    hi = len(items) if hi is None else min(hi, len(items))
    for i in range(lo, hi):
        print(f'{i}\t{json.dumps(items[i]["en"], ensure_ascii=False)}')


# The 35 locales iOS never had. Everything else already carries the iOS translation and must not be overwritten.
MISSING = set('af az bg bn el et fa fi fil gu hr hy ka km kn lt ml mn mr ms my nb ne pa ru si sk sl sq sr ta te uk ur uz'.split())


def cmd_add(name, locale, path):
    if locale not in MISSING:
        print(f'{name}/{locale}: ОТКАЗ — эта локаль пришла из iOS, перезаписывать нельзя', file=sys.stderr)
        sys.exit(1)
    doc = load(name)
    items = fields(doc, [])
    batch = json.load(open(path, encoding='utf-8'))
    bad, done = [], 0
    for k, v in batch.items():
        i = int(k)
        src = items[i]['en']
        why = check(src, v)
        if why:
            bad.append(f'{i}: {why}')
            continue
        items[i][locale] = v
        done += 1
    if bad:
        print(f'{name}/{locale}: ОТКАЗ — ' + '; '.join(bad[:5]), file=sys.stderr)
        sys.exit(1)
    save(name, doc)
    have = sum(1 for it in items if it.get(locale, '').strip())
    print(f'{name}/{locale}: записано {done}, всего {have} из {len(items)}')


def cmd_status(only=None):
    totals = {}
    for name in FILES:
        items = fields(load(name), [])
        locales = set()
        for it in items:
            locales |= set(it)
        for loc in sorted(locales):
            have = sum(1 for it in items if it.get(loc, '').strip())
            totals.setdefault(loc, []).append((name, have, len(items)))
    for loc, rows in sorted(totals.items()):
        if only and loc != only:
            continue
        done = sum(h for _, h, _ in rows)
        tot = sum(t for _, _, t in rows)
        print(f'{loc:10} {done:5} / {tot}')


if __name__ == '__main__':
    what = sys.argv[1]
    if what == 'list':
        cmd_list(sys.argv[2], int(sys.argv[3]) if len(sys.argv) > 3 else 0, int(sys.argv[4]) if len(sys.argv) > 4 else None)
    elif what == 'add':
        cmd_add(sys.argv[2], sys.argv[3], sys.argv[4])
    elif what == 'status':
        cmd_status(sys.argv[2] if len(sys.argv) > 2 else None)
