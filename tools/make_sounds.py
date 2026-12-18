"""Synthesises every sound and tune of Lantern Keeper. Run from the repo root:
    python3 tools/make_sounds.py
"""
import math
import random
import struct
import wave

RATE = 22050
OUT = 'assets/sounds/'
NOTE = {n: 440 * 2 ** ((i - 9) / 12) for i, n in enumerate('C C# D D# E F F# G G# A A# B'.split())}


def hz(name):
    return NOTE[name[:-1]] * 2 ** (int(name[-1]) - 4)


def tone(start, end, seconds, volume=.4, shape='triangle'):
    """A note that slides from one pitch to another and fades out."""
    out, phase = [], 0.0
    n = int(RATE * seconds)
    for i in range(n):
        t = i / n
        phase = (phase + (start + (end - start) * t) / RATE) % 1
        if shape == 'square':
            v = .6 if phase < .5 else -.6
        elif shape == 'sine':
            v = math.sin(2 * math.pi * phase)
        else:
            v = 4 * abs(phase - .5) - 1
        envelope = min(1, i / 120) * (1 - t) ** 1.5
        out.append(v * envelope * volume)
    return out


def noise(seconds, volume=.4, smooth=4, seed=1):
    rnd, value, out = random.Random(seed), 0.0, []
    n = int(RATE * seconds)
    for i in range(n):
        value += (rnd.uniform(-1, 1) - value) / smooth
        out.append(value * (1 - i / n) ** 2 * volume)
    return out


def tune(notes, beat, volume=.3, shape='triangle'):
    out = []
    for name, beats in notes:
        length = beat * beats
        out += [0.0] * int(RATE * length) if name == '-' else tone(hz(name), hz(name), length, volume, shape)
    return out


def mix(*tracks):
    out = [0.0] * max(len(t) for t in tracks)
    for track in tracks:
        for i, v in enumerate(track):
            out[i] += v
    return out


def save(name, samples):
    with wave.open(OUT + name + '.wav', 'wb') as f:
        f.setnchannels(1)
        f.setsampwidth(2)
        f.setframerate(RATE)
        f.writeframes(b''.join(struct.pack('<h', int(max(-1, min(1, v)) * 32000)) for v in samples))


def words(text):
    return [(w.split(':')[0], float(w.split(':')[1])) for w in text.split()]


# The cave theme: slow, in A minor, four bars of bass under a sparse melody.
melody = words('A4:2 C5:1 E5:1 D5:2 -:2 C5:2 A4:1 G4:1 A4:3 -:1 '
               'F4:2 A4:1 C5:1 B4:2 -:2 E4:2 G4:1 B4:1 A4:3 -:1')
bass = words('A2:4 A2:4 F2:4 E2:4 D2:4 G2:4 C2:4 A2:4')
save('theme', mix(tune(melody, .3, .22, 'sine'), tune(bass, .3, .2),
                  tune([('-', .5), ('E4', .5), ('-', 1), ('C4', .5), ('-', 1.5)] * 8, .3, .06)))
save('invincible', tune(words('C5:1 E5:1 G5:1 C6:1 G5:1 E5:1') * 4, .09, .25, 'square'))
save('jump-small', tone(260, 620, .16, .35))
save('ember', tone(hz('B5'), hz('B5'), .06, .3, 'sine') + tone(hz('E6'), hz('E6'), .25, .3, 'sine'))
save('stomp', mix(noise(.12, .7, 6), tone(200, 60, .14, .5)))
save('kick', mix(noise(.07, .6, 2), tone(420, 180, .09, .4)))
save('bump', tone(150, 70, .12, .5, 'square'))
save('break_block', noise(.35, .9, 3, 7))
save('tunnel', mix(noise(.5, .25, 14), tone(420, 90, .5, .3, 'sine')))
save('powerup', tune(words('A4:1 C5:1 E5:1 A5:2'), .09, .35))
save('powerup_appears', tune(words('E4:1 G4:1 B4:1 E5:1'), .07, .3, 'sine'))
save('hero_die', tune(words('E5:1 C5:1 A4:1 F4:1 E4:3'), .16, .35))
save('gameover', tune(words('A4:2 E4:2 C4:2 A3:4'), .18, .35))
save('exit_post', tune(words('A4:1 B4:1 C5:1 D5:1 E5:1 G5:1 A5:3'), .09, .3))
save('stage_clear', mix(tune(words('A4:1 C5:1 E5:1 A5:1 G5:1 E5:1 A5:4'), .18, .3),
                        tune(words('A2:4 E2:2 A2:4'), .18, .25)))
print('sounds written to', OUT)
