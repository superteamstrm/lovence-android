#!/usr/bin/env python3
"""Pull program content out of the iOS repo (moodtrackerv1, branch develop) into app assets.

Usage: python3 tools/import_ios_content.py [path-to-moodtrackerv1]   (default: ../moodtrackerv1)
Writes app/src/main/assets/content/{courses,recovery_journey,ready_when_you_are}.json — English only
for now (the iOS JSONs carry 29 languages; re-run with LANGS=all when Android gets translations).
"""
import json, os, re, sys

ios = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), '..', '..', 'moodtrackerv1')
src = os.path.join(ios, 'moodTracker')
out = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'assets', 'content')
os.makedirs(out, exist_ok=True)
langs = None if os.environ.get('LANGS') == 'all' else ['en']

# --- Localizable.strings (en) -------------------------------------------------------------
def load_strings(path):
    d = {}
    for m in re.finditer(r'^"((?:[^"\\]|\\.)*)"\s*=\s*"((?:[^"\\]|\\.)*)";', open(path, encoding='utf-8').read(), re.M):
        k, v = m.group(1), m.group(2)
        d[k] = v.replace('\\n', '\n').replace('\\"', '"').replace("\\'", "'").replace('\\\\', '\\')
    return d
# iOS .lproj folder -> the key written into the JSON (the same keys the two 30-day JSONs already use).
LPROJ = ['en', 'ar', 'cs', 'da', 'de', 'es', 'es-MX', 'fr', 'fr-CA', 'he', 'hi', 'hu', 'id', 'it', 'ja',
         'ko', 'nl', 'pl', 'pt', 'pt-BR', 'ro', 'sv', 'th', 'tr', 'vi', 'zh-Hans', 'zh-Hant', 'zh-HK', 'zh-Hant-CN']
ALL = {}
for code in (LPROJ if langs is None else ['en']):
    path = os.path.join(src, f'Resources/Localization/{code}.lproj/Localizable.strings')
    if os.path.exists(path):
        ALL[code] = load_strings(path)
S = ALL['en']


def loc(key):
    """Every language that actually has this key, as a {lang: text} map — same shape as the 30-day JSONs."""
    out = {}
    for code, table in ALL.items():
        value = table.get(key)
        if value:
            out[code] = value
    return out

# --- courses: structure from CourseLibrary.swift, copy from strings --------------------------
lib = open(os.path.join(src, 'Flows/Course/CourseLibrary.swift'), encoding='utf-8').read()
courses = []
for cm in re.finditer(r'static var (\w+): Course \{\s*let id = "([^"]+)"(.*?)return Course\(id: id, title: CC\.(\w+)\.title, imageSystemName: "([^"]+)"', lib, re.S):
    _, cid, body, key, image = cm.groups()
    steps = []
    for sm in re.finditer(r'courseStep\(id, (\d+), CC\.\w+\.Step(\d+)\.title, \[(.*?)\]\)', body, re.S):
        sidx = int(sm.group(2))
        units = []
        for um in re.finditer(r'U\(kind: \.(\w+), title: CC\.\w+\.Step\d+\.u(\d+)Title, seconds: (\d+)', sm.group(3)):
            kind, uidx, secs = um.group(1), int(um.group(2)), int(um.group(3))
            units.append({
                'kind': kind, 'seconds': secs,
                'title': loc(f'Course.{key}.Step{sidx}.Unit{uidx}.Title'),
                'content': loc(f'Course.{key}.Step{sidx}.Unit{uidx}.Content'),
            })
        steps.append({'title': loc(f'Course.{key}.Step{sidx}.Title'), 'units': units})
    courses.append({'id': cid, 'title': loc(f'Course.{key}.Title'), 'about': loc(f'Course.{key}.About'), 'image': image, 'steps': steps})
json.dump({'courses': courses}, open(os.path.join(out, 'courses.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)

# --- the two 30-day programs: copy, keeping only the wanted languages -------------------------
def strip(x):
    if isinstance(x, dict):
        if langs and x and 'en' in x and all(re.fullmatch(r'[a-z]{2,3}(-[A-Za-z]{2,4}){0,2}', k) for k in x):   # a {lang: text} map
            return {k: v for k, v in x.items() if k in langs}
        return {k: strip(v) for k, v in x.items()}
    if isinstance(x, list):
        return [strip(v) for v in x]
    return x
for name in ('recovery_journey', 'ready_when_you_are'):
    data = json.load(open(os.path.join(src, 'Resources', name + '.json'), encoding='utf-8'))
    json.dump(strip(data), open(os.path.join(out, name + '.json'), 'w', encoding='utf-8'), ensure_ascii=False, indent=1)

print('courses:', [(c['id'], len(c['steps']), sum(len(s['units']) for s in c['steps'])) for c in courses])
for name in ('courses', 'recovery_journey', 'ready_when_you_are'):
    print(name, os.path.getsize(os.path.join(out, name + '.json')), 'bytes')
