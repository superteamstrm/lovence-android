# -*- coding: utf-8 -*-
"""Lovence Plus paywall — authored from design-team/lovence/prototype/Paywall.html (R-01).

One screen, two Play Store plans, footer CTA. Colours and copy come from the prototype
(tokens.css); the serif headline face is builder-only (Playfair upload), so the preset is
system until the font lands.
"""
import json
import sys

sys.path.insert(0, '/Users/anna/.claude/plugins/cache/adapty/adapty-skills/1.0.0/skills/flow-generator/references')
import flowkit as fk  # noqa: E402

ANNUAL = '4a702392-1c3b-429f-a0ae-d120667a31d6'   # 40y  — Play com.aleksekhhin.lovence.40y / yearly
WEEKLY = '7b7b309a-146b-42e7-929e-e4d41ee2ad80'   # 8w3d — Play com.aleksekhhin.lovence.8w3d / weekly
TERMS = 'https://gamecoderpg.online/terms-of-service/'
PRIVACY = 'https://gamecoderpg.online/privacy-policy/'
SCREEN = 'scr_paywall'
GROUP = 'plans'

ids = fk.Ids()

# --- theme: tokens.css light / dark -------------------------------------------------------
COLORS = [
    ('bg',         'Background',      '#F8F6F1', '#241C18'),
    ('surface',    'Card',            '#FAF9F5', '#2F2621'),
    ('cardBorder', 'Card border',     '#E6E1D8', '#3A302A'),
    ('ink',        'Text',            '#3F2E22', '#F6EDE2'),
    ('ink2',       'Text secondary',  '#5A4A3E', '#E0D3C5'),
    ('muted',      'Text muted',      '#6D6056', '#C9B8A9'),
    ('inverse',    'Text inverse',    '#F8F6F1', '#241C18'),
    ('accent',     'Accent (CTA)',    '#86593F', '#F0A78E'),
    ('accentWarm', 'Accent warm',     '#A0745C', '#E89A80'),
    ('accentSoft', 'Accent soft',     '#EDE0D5', '#3F312A'),
    ('sageSoft',   'Sage soft',       '#EAE8DC', '#3A3D31'),
    ('sageText',   'Sage text',       '#5E6B52', '#B8C2A8'),
]
TYPO = [
    ('eyebrow',   'Eyebrow',     13, 'medium',   16, 1.2),
    ('h1',        'Headline',    32, 'semibold', 38),
    ('lede',      'Lede',        16, 'regular',  22),
    ('benefit',   'Benefit',     15, 'regular',  21),
    ('planTitle', 'Plan title',  17, 'semibold', 22),
    ('planSub',   'Plan sub',    13, 'regular',  17),
    ('price',     'Price',       18, 'semibold', 22),
    ('priceUnit', 'Price unit',  12, 'regular',  15),
    ('badge',     'Badge',       12, 'medium',   15),
    ('terms',     'Terms',       13, 'regular',  18),
    ('cta',       'CTA',         17, 'semibold', 22),
    ('link',      'Link',        13, 'regular',  18),
]

S, V = fk.Span, fk.Var


def t(content, preset, color='ink', **kw):
    return fk.text(fk.rich(*content) if isinstance(content, (list, tuple)) else fk.rich(content),
                   preset=preset, color_id=color, **kw)


def tap(node, *actions, caption=None):
    node['interactions'] = [{'id': f'int_{ids("I")[3:]}', 'trigger': 'tap', 'actions': list(actions)}]
    if caption:
        node['caption'] = caption
    return node


# --- nav: close (left) · restore (right) -------------------------------------------------
# Pinned to the screen (not the scroll): each is its own `fixed` element carrying its own tap.
close_btn = tap(fk.stack([fk.icon('X', size_pt=20, color_id='ink')], width='hug', height='hug',
                         padding=fk.pad(10, 10, 10, 10),
                         position={'type': 'fixed', 'top': 6, 'left': 10}),
                fk.close(), caption='Close')
restore_btn = tap(fk.stack([t('Restore', 'link', 'ink2', width='hug')], width='hug', height='hug',
                           padding=fk.pad(12, 10, 10, 12),
                           position={'type': 'fixed', 'top': 6, 'right': 10}),
                  fk.restore(), caption='Restore')

# --- header -------------------------------------------------------------------------------
header = fk.stack([
    t('LOVENCE PLUS', 'eyebrow', 'accent'),
    t('Less about them.', 'h1'),
    t('More about you.', 'h1', margin={'top': -6}),
    t('Three days free. Then a coach that remembers, every program, and your patterns report.',
      'lede', 'ink2', margin={'top': 4}),
], gap=4, caption='Header')

# --- benefits -----------------------------------------------------------------------------
BENEFITS = [
    ('CheckCircle', ['A coach with memory', ' — quotes your own reframes back when the same thought returns.']),
    ('CheckCircle', ['All four programs and every course', ' — Breakup Recovery, No Contact, Ready When You Are, the clarity plan.']),
    ('CheckCircle', ['Patterns report', ' — when it hits, what helps, week by week.']),
    ('HandPalm',    ['Breathe, human help and 3 coach replies a day stay free.', ' Always.']),
]


def benefit(icon_name, parts):
    lead, rest = parts
    return fk.stack([
        fk.stack([fk.icon(icon_name, size_pt=20, weight='fill', color_id='accentWarm')],
                 width='hug', height='hug', padding=fk.pad(1, 0, 0, 0)),
        t([S(lead, bold=True, color='ink'), S(rest, color='ink2')], 'benefit', 'ink2'),
    ], direction='horizontal', gap=10, align_v='start')


benefits = fk.stack([benefit(*b) for b in BENEFITS], gap=12, caption='Benefits')


# --- plan cards ---------------------------------------------------------------------------
def radio():
    tick = fk.on_selected(
        fk.stack([fk.icon('Check', size_pt=14, weight='bold', color_id='inverse')],
                 fixed_w=24, fixed_h=24, corner=fk.radius(9999), align_h='center', align_v='center',
                 visibility=fk.hidden(), caption='Tick'),
        visibility=fk.visible(), fill=fk.fill('accent'))
    return fk.stack([tick], fixed_w=24, fixed_h=24, corner=fk.radius(9999),
                    border='cardBorder', border_width=2, align_h='center', align_v='center',
                    caption='Radio')


def plan(product_id, title, sub, unit, default, badge=None):
    name = fk.on_selected(t(title, 'planTitle', 'ink', width='hug'), color=fk.color('ink'), font={'preset': 'planTitle'})
    title_row = [name]
    if badge:
        title_row.append(fk.stack([t(badge, 'badge', 'sageText', width='hug')], width='hug', height='hug',
                                  fill_=fk.fill('sageSoft'), padding=fk.pad(2, 8, 8, 2),
                                  corner=fk.radius(999), caption='Badge'))
    left = fk.stack([fk.stack(title_row, direction='horizontal', gap=8, align_v='center', width='fill'),
                     t(sub, 'planSub', 'muted')], width='fill', gap=2)
    right = fk.stack([
        t([V(f'{product_id}.prod_price')], 'price', 'ink', align='right', width='hug'),
        t(unit, 'priceUnit', 'muted', align='right', width='hug'),
    ], width='hug', gap=0, align_h='end')
    card = fk.product([radio(), left, right],
                      product_id=product_id, group_id=GROUP, default=default,
                      direction='horizontal', gap=12, align_v='center',
                      fill_=fk.fill('surface'), padding=fk.pad(14, 14, 16, 14),
                      corner=fk.radius(18), border='cardBorder', border_width=1,
                      caption=f'Plan {title}')
    return fk.on_selected(card, fill=fk.fill('accentSoft'),
                          border={'color': fk.color('accentWarm'), 'style': 'solid', 'width': 1},
                          padding=fk.pad(14, 14, 16, 14), borderRadius=fk.radius(18))


plans = fk.stack([
    plan(WEEKLY, 'Weekly', 'Cancel any week', 'per week', True, badge='3 days free'),
    plan(ANNUAL, 'Annual', 'Billed once a year', 'per year', False),
], gap=8, caption='Plans')

weekly_selected = fk.eq(fk.ref(f'{GROUP}.selectedProduct'), WEEKLY)
terms = fk.text(fk.switch_rich(
    [(weekly_selected, [S('3 days free, then ', color='muted'), V(f'{GROUP}.selectedProduct.prod_price'),
                        S(' a week. Cancel in Google Play before then and nothing is charged.', color='muted')])],
    default=[V(f'{GROUP}.selectedProduct.prod_price'),
             S(' a year, starting today. Cancel anytime in Google Play — access stays until the year ends.', color='muted')]),
    preset='terms', color_id='muted', align='center', margin={'top': 4})

# --- footer: CTA + legal ------------------------------------------------------------------
cta_label = fk.text(fk.switch_rich([(weekly_selected, ['Start 3 days free'])], default=['Continue']),
                    preset='cta', color_id='inverse', align='center', width='hug')
cta = tap(fk.stack([cta_label],
                   fixed_h=56, fill_=fk.fill('accent'), corner=fk.radius(16),
                   align_h='center', align_v='center'),
          fk.purchase(GROUP), caption='CTA')


def link(label, *actions):
    return tap(fk.stack([t(label, 'link', 'muted', width='hug')], width='hug', height='hug',
                        padding=fk.pad(6, 8, 8, 6)), *actions, caption=label)


legal = fk.stack([
    link('Terms', fk.open_url(TERMS, external=True)),
    link('Restore purchases', fk.restore()),
    link('Privacy', fk.open_url(PRIVACY, external=True)),
], direction='horizontal', gap=8, align_h='center', width='hug')

footer = fk.footer([cta, legal], fill_=fk.fill('bg'), padding=fk.pad(10, 20, 20, 8), gap=4,
                   caption='Footer')

content = fk.stack([header, benefits, plans, terms], gap=22,
                   padding=fk.pad(60, 20, 20, 16), caption='Content')

screen = fk.screen(SCREEN, [close_btn, restore_btn, content, footer], caption='Paywall · Lovence Plus',
                   fill_=fk.fill('bg'), scrollable=True, safe_area=True,
                   status_bar_theme='system',
                   selectable_groups=[{'id': GROUP, 'type': 'product'}])

meta = fk.predeclare(SCREEN, [(p['id'], p.get('offerId')) for p in screen['products']])
cfg = fk.config(screens=[screen], colors=COLORS, typography=TYPO, meta_screens=meta)

out = sys.argv[1] if len(sys.argv) > 1 else 'draft.json'
json.dump(cfg, open(out, 'w'), ensure_ascii=False, indent=1)
print(out, 'elements:', len(screen['elements']['map']), 'products:', screen['products'])
