"""Synthesises the flipper footstep sounds (original, generated from filtered noise; no tones, so nothing rings).

Usage: python gen_sounds.py <assets/firmafins/sounds dir>
Needs numpy and soundfile (OGG Vorbis). Seeded, so reruns give the same files.
  slap1..3.ogg  a wet slap: a flat rubber blade hitting stone, tiles or planks
  flap1..3.ogg  a soft flap: the blade flopping onto dirt, grass or sand
"""
import pathlib, sys
import numpy as np
import soundfile as sf

SR = 44100
out = pathlib.Path(sys.argv[1])
out.mkdir(parents=True, exist_ok=True)
rng = np.random.default_rng(22)


def _onepole(x, cutoff):
    a = np.exp(-2 * np.pi * cutoff / SR)
    y = np.empty_like(x)
    acc = 0.0
    for i, v in enumerate(x):
        acc = (1 - a) * v + a * acc
        y[i] = acc
    return y


def lowpass(x, cutoff, order=4):
    """Steep low-pass (four one-pole stages, 24 dB per octave), so no hiss is left above the cutoff."""
    for _ in range(order):
        x = _onepole(x, cutoff)
    return x


def highpass(x, cutoff):
    return x - _onepole(x, cutoff)


def band(x, lo, hi):
    return lowpass(highpass(x, lo), hi)


def env(t, attack, decay):
    return np.minimum(t / attack, 1) * np.exp(-t / decay)


def place(buf, sig, at):
    i = int(at * SR)
    n = min(len(sig), len(buf) - i)
    buf[i:i + n] += sig[:n]


def finish(x, peak):
    fade = np.linspace(1, 0, int(0.015 * SR))
    x[-len(fade):] *= fade
    return (x / np.max(np.abs(x)) * peak).astype(np.float32)


def noise(seconds):
    return rng.standard_normal(int(seconds * SR))


def slap(v):
    """Wet slap: one broad smack of mid noise, a short body thud, then a little squelch of tiny wet pops."""
    n = int(0.25 * SR)
    t = np.arange(n) / SR
    smack = band(noise(0.25), 500, 6000 + 500 * v) * env(t, 0.0008, 0.018 + 0.003 * v)
    thud = lowpass(noise(0.25), 450) * env(t, 0.001, 0.025) * 3.0
    x = smack + thud
    # wet tail: a few short, quiet, soft noise pops as water squeezes out from under the blade
    for k in range(4 + v):
        at = 0.02 + rng.uniform(0, 0.09)
        d = rng.uniform(0.003, 0.008)
        m = int(0.03 * SR)
        tt = np.arange(m) / SR
        pop = band(noise(0.03), 900, 5000) * env(tt, 0.0005, d) * rng.uniform(0.12, 0.25)
        place(x, pop, at)
    return finish(x, 0.75)


def flap(v):
    """Soft flap: a dull, low whump of the blade on soft ground, then the tip flopping down a moment later."""
    n = int(0.28 * SR)
    t = np.arange(n) / SR
    whump = band(noise(0.28), 120, 1400 + 150 * v) * env(t, 0.004, 0.04 + 0.006 * v)
    thump = lowpass(noise(0.28), 300) * env(t, 0.003, 0.05) * 2.0
    x = whump + thump
    tip = band(noise(0.15), 200, 2000) * env(np.arange(int(0.15 * SR)) / SR, 0.003, 0.03) * 0.55
    place(x, tip, 0.055 + 0.01 * v)
    return finish(x, 0.6)


for old in list(out.glob("*.ogg")):
    old.unlink()
for i in range(3):
    sf.write(out / f"slap{i + 1}.ogg", slap(i), SR, format="OGG", subtype="VORBIS")
    sf.write(out / f"flap{i + 1}.ogg", flap(i), SR, format="OGG", subtype="VORBIS")
print("wrote", sorted(p.name for p in out.glob("*.ogg")))
