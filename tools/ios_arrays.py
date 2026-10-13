#!/usr/bin/env python3
"""Lift the iOS translations of our three `<string-array>` resources into `values-xx/strings.xml`.

`import_ios_translations.py` matches by English text and only ever handled `<string>`, so the
arrays were left English everywhere. These eighteen items do exist on iOS, professionally
translated, but as eighteen separate keys — so here they are matched by key, explicitly, and the
English wording of every key is asserted against ours first: a renamed or re-worded iOS key must
fail loudly rather than quietly write the wrong text into 28 languages.

An array is written only when all of its items are translated in that locale; a half-translated
array would read as a mix of two languages, which is worse than the English fallback.

iOS has no plural resources at all (two keys and an `if` at the call site), so our `<plurals>`
cannot come from there — those are translated by hand through `add_translations.py`.

Usage:  python3 tools/ios_arrays.py [--dry-run]
"""
import json, os, subprocess, sys, tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from import_ios_translations import IOS, LOCALES, read_strings  # noqa: E402

ARRAYS = {
    "sos_vault_starters": [
        ("Redesign.SOS.Unsent.Starter.NeverTold", "I never told you"),
        ("Redesign.SOS.Unsent.Starter.Miss", "I miss"),
        ("Redesign.SOS.Unsent.Starter.Hurts", "It still hurts that"),
        ("Redesign.SOS.Unsent.Starter.Wish", "I wish you knew"),
    ],
    "contact_rule_names": [
        ("Redesign.NoContact.Rule.Messages", "Messages"),
        ("Redesign.NoContact.Rule.Calls", "Calls"),
        ("Redesign.NoContact.Rule.Meetings", "Meeting up"),
        ("Redesign.NoContact.Rule.Reactions", "Reacting to their posts"),
        ("Redesign.NoContact.Rule.Profile", "Checking their profile"),
    ],
    "milestone_names": [
        (f"NoContact.Reward.Day{day}.Title", title) for day, title in [
            (1, "First Step"), (7, "One Week Strong"), (14, "Building Momentum"),
            (30, "One Month Milestone"), (45, "Emotional Balance"), (60, "Inner Growth"),
            (90, "New Chapter"), (180, "Stronger Than Before"), (365, "Fully Reclaimed"),
        ]
    ],
}


def main() -> int:
    dry = "--dry-run" in sys.argv
    en = read_strings(os.path.join(IOS, "en.lproj/Localizable.strings"))

    for name, items in ARRAYS.items():
        for key, english in items:
            if en.get(key) != english:
                print(f"СТОП  {key}: в iOS сейчас {en.get(key)!r}, а мы ждём {english!r}")
                return 1

    report = []
    for lproj, qualifier in sorted(LOCALES.items()):
        loc = read_strings(os.path.join(IOS, f"{lproj}.lproj/Localizable.strings"))
        payload, skipped = {}, []
        for name, items in ARRAYS.items():
            values = [loc.get(key) for key, _ in items]
            # Presence only. `import_ios_translations.py` also treats "equals English" as untranslated,
            # which is right for a whole sentence but wrong for a one-word item: French really does
            # call Messages "Messages", and that test dropped the entire French array over it.
            if any(v is None or not v.strip() for v in values):
                skipped.append(name)
                continue
            payload[name] = values
        report.append((qualifier, len(payload), skipped))
        if dry or not payload:
            continue
        with tempfile.NamedTemporaryFile("w", suffix=".json", encoding="utf-8", delete=False) as f:
            json.dump(payload, f, ensure_ascii=False)
            path = f.name
        subprocess.run([sys.executable, os.path.join(HERE, "add_translations.py"), qualifier, path],
                       check=True)
        os.unlink(path)

    print(f"\n{'локаль':10} {'массивов':>9}  не переведено")
    for qualifier, n, skipped in report:
        print(f"{qualifier:10} {n:9}  {', '.join(skipped)}")
    if dry:
        print("\n--dry-run: ничего не записано")
    return 0


if __name__ == "__main__":
    sys.exit(main())
