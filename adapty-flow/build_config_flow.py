# -*- coding: utf-8 -*-
"""A carrier flow for the `general.config` placement.

Never rendered: the placement exists only so the app can read a remote config that differs by
audience. The builder still needs a valid screen, so this is the smallest one that publishes.
"""
import json, sys
sys.path.insert(0, '/Users/anna/.claude/plugins/cache/adapty/adapty-skills/1.0.0/skills/flow-generator/references')
import flowkit as fk  # noqa: E402

COLORS = [('bg', 'Background', '#F8F6F1', '#241C18'), ('ink', 'Text', '#3F2E22', '#F6EDE2')]
TYPO = [('body', 'Body', 15, 'regular', 21)]

screen = fk.screen(
    'scr_config',
    [fk.text('Config only — this screen is never shown.', preset='body', color_id='ink', align='center')],
    caption='Config carrier', fill_=fk.fill('bg'), padding=fk.pad(40, 20, 20, 40), safe_area=True,
)
cfg = fk.config(screens=[screen], colors=COLORS, typography=TYPO)
out = sys.argv[1] if len(sys.argv) > 1 else 'config-flow.json'
json.dump(cfg, open(out, 'w'), ensure_ascii=False, indent=1)
print(out, 'screens:', len(cfg.get('screens', cfg.get('data', {}).get('screens', []))) or 1)
