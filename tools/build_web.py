"""Copies the art, sounds and levels the web player needs into web/. Run from the repo root
after changing any of them:  python3 tools/build_web.py [level names...]
"""
import json
import pathlib
import re
import shutil
import sys
import zipfile

LEVELS = sys.argv[1:] or [f'Level {n}' for n in range(1, 6)]


def merge(pairs):
    out = {}
    for key, value in pairs:
        out.setdefault(key, []).append(value)
    return {k: v[0] if len(v) == 1 else v for k, v in out.items()}


def convert(name):
    with zipfile.ZipFile(f'assets/levels/{name}.level') as z:
        text = z.read(z.namelist()[0]).decode()
    # The desktop format is a list of "GameObject": {...} entries with floats written 1.0f.
    text = re.sub(r'(\d)f\b', r'\1', text)
    text = re.sub(r',(\s*[}\]])', r'\1', text).rstrip().rstrip(',')
    text = '[' + re.sub(r'"GameObject": \{', '{', text) + ']'
    objects = []
    for raw in json.loads(text, object_pairs_hook=merge):
        parts = raw.get('Components', {})
        position, scale = raw['Transform']['Position'], raw['Transform']['Scale']
        item = {'x': position['X'], 'y': position['Y'], 'w': abs(scale['X']), 'h': abs(scale['Y']),
                'z': raw['ZIndex']}
        sprite = parts.get('SpriteRenderer', {}).get('Sprite')
        if sprite:
            item['sheet'] = pathlib.Path(sprite['FilePath']).stem
            item['index'] = sprite['index']
        for kind in ('PlayerController', 'MiteAI', 'BeetleAI', 'Ember', 'Beacon', 'ExitPost', 'ExitLamp',
                     'RuneBlock', 'BreakableBrick', 'Tunnel'):
            if kind in parts:
                item['kind'] = kind
        if item.get('kind') == 'RuneBlock':
            item['holds'] = parts['RuneBlock']['Type']
        if item.get('kind') == 'Tunnel':
            t = parts['Tunnel']
            item.update(id=t['ID'], other=t['OtherTunnelID'], side=t['Type'], entrance=t['IsEntrance'])
        if item.get('kind') == 'MiteAI':
            # The sprite stored is the first walking frame: 14, 17, 20 or 23.
            frames = parts['AnimationMachine']['Animation']
            first = re.search(r'"index": (\d+)', json.dumps(frames))
            item['variant'] = (int(first.group(1)) - 14) // 3 if first else 0
        box = parts.get('BoxBounds')
        item['solid'] = bool(box and box['isStatic'])
        objects.append(item)
    return objects


web = pathlib.Path('web')
for folder, pattern in (('sprites', 'assets/spritesheets/*.png'), ('sounds', 'assets/sounds/*.wav')):
    (web / folder).mkdir(parents=True, exist_ok=True)
    for path in pathlib.Path('.').glob(pattern):
        shutil.copy(path, web / folder / path.name)
levels = {name: convert(name) for name in LEVELS}
(web / 'levels.js').write_text('const LEVELS = ' + json.dumps(levels, separators=(',', ':')) + ';\n')
print({name: len(objects) for name, objects in levels.items()})
