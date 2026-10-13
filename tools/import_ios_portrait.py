#!/usr/bin/env python3
"""Build assets/content/portrait.json from the iOS `Soulmate.*` strings, in every language iOS ships.

The quiz questions, the four archetypes and their fifteen traits each live only in Localizable.strings;
the option -> archetype weights live in Swift and are mirrored in domain/portrait/Portrait.kt, not here.

Usage: python3 tools/import_ios_portrait.py [path-to-moodtrackerv1]
"""
import json, os, re, sys

ios = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), '..', '..', 'moodtrackerv1')
LOC = os.path.join(ios, 'moodTracker', 'Resources', 'Localization')
out = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'assets', 'content', 'portrait.json')

LPROJ = ['en', 'ar', 'cs', 'da', 'de', 'es', 'es-MX', 'fr', 'fr-CA', 'he', 'hi', 'hu', 'id', 'it', 'ja',
         'ko', 'nl', 'pl', 'pt', 'pt-BR', 'ro', 'sv', 'th', 'tr', 'vi', 'zh-Hans', 'zh-Hant', 'zh-HK', 'zh-Hant-CN']
LINE = re.compile(r'^"((?:[^"\\]|\\.)*)"\s*=\s*"((?:[^"\\]|\\.)*)";', re.M)

tables = {}
for code in LPROJ:
    path = os.path.join(LOC, f'{code}.lproj/Localizable.strings')
    if os.path.exists(path):
        tables[code] = {m.group(1): m.group(2).replace('\\n', '\n').replace('\\"', '"').replace('\\\\', '\\')
                        for m in LINE.finditer(open(path, encoding='utf-8').read())}


def loc(key):
    return {code: t[key] for code, t in tables.items() if t.get(key)}


ARCHETYPES = [('steadyAnchor', 'SteadyAnchor'), ('warmConfidant', 'WarmConfidant'),
              ('independentEqual', 'IndependentEqual'), ('curiousExplorer', 'CuriousExplorer')]
# Option order per question, matching SoulmatePersonalityQuestion.options in SoulmateFlow.swift.
OPTIONS = {
    1: ['emotionalSafety', 'passion', 'mutualSupport', 'freedom', 'growingTogether'],
    2: ['calm', 'desired', 'understood', 'inspired', 'freeToBeMyself'],
    3: ['honestWords', 'qualityTime', 'affection', 'thoughtfulActions', 'consistentlyPresent'],
    4: ['talkCalmly', 'takeSpace', 'feelHeard', 'practicalSolution', 'reassurance'],
    5: ['calmGrounded', 'warmCaring', 'confidentDecisive', 'curiousAdventurous', 'creativeExpressive'],
    6: ['together', 'closeWithIndependence', 'equalBalance', 'plentyOfSpace'],
    7: ['emotionalAvailability', 'consistency', 'honesty', 'respectForBoundaries', 'opennessToGrowth'],
}

archetypes = {}
for key, name in ARCHETYPES:
    p = f'Soulmate.Archetype.{name}.'
    section = lambda s: [{'title': loc(f'{p}{s}.Title{i}'), 'description': loc(f'{p}{s}.Description{i}')} for i in range(1, 6)]
    archetypes[key] = {
        'title': loc(p + 'Title'), 'summary': loc(p + 'Summary'), 'teaser': loc(p + 'TeaserQuality'),
        'qualities': section('Quality'), 'healthyLove': section('HealthyLove'), 'redFlags': section('RedFlag'),
    }

questions = [{
    'id': f'q{i}',
    'title': loc(f'Soulmate.Q{i}.Title'),
    'options': [{'id': o, 'title': loc(f'Soulmate.Q{i}.{o[0].upper() + o[1:]}')} for o in OPTIONS[i]],
} for i in range(1, 8)]

json.dump({'archetypes': archetypes, 'questions': questions}, open(out, 'w', encoding='utf-8'), ensure_ascii=False, indent=1)
print(f'portrait.json: {len(tables)} языков, {os.path.getsize(out)} bytes')
