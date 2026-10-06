#!/usr/bin/env bash
set -euo pipefail
PROTO=/Users/anna/Documents/lovence/design-team/lovence/prototype
RES=app/src/main/res
mkdir -p $RES/drawable $RES/drawable-nodpi
for t in home explore sos profile; do for s in on off; do
  python3 tools/svg2vector.py "$PROTO/media/icons/tabbar-$t-$s.svg" "$RES/drawable/ic_tab_${t}_${s}.xml"
done; done
for f in sos-unsent-jar sos-simulator-hourglass sos-reasons-note sos-human-phone breathe; do
  sips -s format png "$PROTO/media/stickers/$f.png" --out "$RES/drawable-nodpi/sticker_${f//-/_}.png" >/dev/null
done
sips -s format png "$PROTO/media/figma/app-icon.png"     --out "$RES/drawable-nodpi/app_icon.png" >/dev/null
sips -s format png "$PROTO/media/figma/welcome-hero.jpg" --out "$RES/drawable-nodpi/welcome_hero.png" >/dev/null
for d in mdpi:48 hdpi:72 xhdpi:96 xxhdpi:144 xxxhdpi:192; do
  mkdir -p "$RES/mipmap-${d%%:*}"
  sips -Z "${d##*:}" -s format png "$PROTO/media/figma/app-icon.png" --out "$RES/mipmap-${d%%:*}/ic_launcher.png" >/dev/null
done
echo done

# ── UI-first batch (2026-10-02): stickers placed in Figma, covers, mood faces, badges, sprigs, empty states ──
for f in text-your-ex no-contact thought-journal breathe portrait find-the-words love-palm roadmap rebuilding better-sleep morning-reset ready-when-you-are; do
  sips -s format png "$PROTO/media/figma/sticker-$f.png" --out "$RES/drawable-nodpi/fig_${f//-/_}.png" >/dev/null
done
for f in thriving rebuilding easing-stress better-sleep; do
  sips -s format png "$PROTO/media/figma/cover-$f.jpg" --out "$RES/drawable-nodpi/cover_${f//-/_}.png" >/dev/null
done
sips -s format png "$PROTO/media/figma/home-tonight-leaf.png" --out "$RES/drawable-nodpi/home_tonight_leaf.png" >/dev/null
for f in hopeful calm uncertain tired sad; do sips -s format png "$PROTO/media/mood-faces/$f.png" --out "$RES/drawable-nodpi/mood_$f.png" >/dev/null; done
i=1; for f in first-step one-week-strong building-momentum one-month-milestone emotional-balance inner-growth new-chapter stronger-than-before fully-reclaimed; do
  sips -s format png "$PROTO/media/badges/0$i-$f.png" --out "$RES/drawable-nodpi/badge_${f//-/_}.png" >/dev/null; i=$((i+1))
done
sips -s format png "$PROTO/media/sprigs/olive-sprig-small.png" --out "$RES/drawable-nodpi/sprig_olive_small.png" >/dev/null
sips -s format png "$PROTO/media/sprigs/eucalyptus-twig.png" --out "$RES/drawable-nodpi/sprig_eucalyptus.png" >/dev/null
sips -s format png "$PROTO/media/empty-states/journal-empty-v1-trimmed.png" --out "$RES/drawable-nodpi/empty_journal.png" >/dev/null
sips -s format png "$PROTO/media/empty-states/programs-empty-v1-trimmed.png" --out "$RES/drawable-nodpi/empty_programs.png" >/dev/null
for f in sos-reasons-tag sos-human-tea sos-unsent-box sos-simulator-stage; do sips -s format png "$PROTO/media/stickers/$f.png" --out "$RES/drawable-nodpi/sticker_${f//-/_}.png" >/dev/null; done
for f in 01-phone-pause 02-breathing 03-pillow 04-tea-window 05-notebook 06-walk-dog 07-plant 08-self-hug 09-sleep-moon; do n=${f#*-}; sips -s format png "$PROTO/media/character/$f.png" --out "$RES/drawable-nodpi/char_${n//-/_}.png" >/dev/null; done
echo batch2-done
