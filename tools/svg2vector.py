#!/usr/bin/env python3
"""svg -> VectorDrawable for simple path-only SVGs (tab bar icons, SF glyph exports)."""
import re, sys, pathlib
src, dst = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
s = src.read_text()
vb = re.search(r'viewBox="([\d.\s-]+)"', s).group(1).split()
w, h = vb[2], vb[3]
paths = re.findall(r'<path([^>]*)/?>', s)
out = [f'<vector xmlns:android="http://schemas.android.com/apk/res/android"',
       f'    android:width="{w}dp" android:height="{h}dp"',
       f'    android:viewportWidth="{w}" android:viewportHeight="{h}">']
for attrs in paths:
    d = re.search(r'\sd="([^"]+)"', attrs).group(1)
    fill = re.search(r'\sfill="([^"]+)"', attrs)
    color = fill.group(1) if fill and fill.group(1) != 'none' else '#000000'
    rule = 'evenOdd' if 'evenodd' in attrs else 'nonZero'
    out.append(f'    <path android:fillColor="{color}" android:fillType="{rule}" android:pathData="{d}"/>')
out.append('</vector>')
dst.write_text('\n'.join(out) + '\n')
