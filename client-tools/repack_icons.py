"""Rewrites our icon packages as DXT1 without changing names or anything else.
usage: python3 repack_icons.py <client SysTextures> <output folder>"""
import sys, os
SRC, OUT = sys.argv[1:3]
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
sys.argv = ['', '', '', '']
import numpy as np
import build_item_icons as B
os.makedirs(OUT, exist_ok=True)
for n in ['SypherIcons', 'SypherAugment', 'SypherCloaks', 'SypherSkillIcons', 'SypherTarget']:
    B.PACKAGE = n
    old = B.Textures(f'{SRC}/{n}.utx').ours()
    open(f'{OUT}/{n}.utx', 'wb').write(B.package(old))
    new = B.Textures(f'{OUT}/{n}.utx').ours()
    assert list(new) == [k.lower() for k in old] or set(new) == {k.lower() for k in old}
    diff = [np.abs(np.asarray(old[k], float) - np.asarray(new[k.lower()], float))[..., :3].mean() for k in old]
    print(n, len(old), 'pictures, mean colour difference %.1f, worst %.1f' % (np.mean(diff), max(diff)))
