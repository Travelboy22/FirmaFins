"""Synthesises the flipper footstep sounds (original, generated from noise and damped tones).

Usage: python gen_sounds.py <assets/firmafins/sounds dir>
Needs numpy and soundfile (OGG Vorbis). Writes slap1..3.ogg (flippers on soft ground)
and clack1..3.ogg (flippers on hard ground). Seeded, so reruns give the same files.
"""
import pathlib, sys
import numpy as np
import soundfile as sf

SR = 44100
out = pathlib.Path(sys.argv[1])
out.mkdir(parents=True, exist_ok=True)
rng = np.random.default_rng(22)


def lowpass(x, cutoff):
    a = np.exp(-2 * np.pi * cutoff / SR)
    y = np.empty_like(x)
    acc = 0.0
    for i, v in enumerate(x):
        acc = (1 - a) * v + a * acc
        y[i] = acc
    return y


def highpass(x, cutoff):
    return x - lowpass(x, cutoff)


def finish(x, peak=0.8):
    fade = np.linspace(1, 0, min(len(x), int(0.01 * SR)))
    x[-len(fade):] *= fade
    return (x / np.max(np.abs(x)) * peak).astype(np.float32)


def slap(seed_shift):
    """A flat, wet slap: a burst of filtered noise with a soft low thump under it."""
    n = int(0.22 * SR)
    t = np.arange(n) / SR
    noise = rng.standard_normal(n)
    body = lowpass(highpass(noise, 300), 1800 + 300 * seed_shift)
    env = np.minimum(t / 0.002, 1) * np.exp(-t / (0.035 + 0.006 * seed_shift))
    thump = np.sin(2 * np.pi * (120 + 15 * seed_shift) * t) * np.exp(-t / 0.03)
    # a faint second flap as the blade tip lands a moment later
    d = int((0.028 + 0.004 * seed_shift) * SR)
    flap = np.zeros(n)
    flap[d:] = body[: n - d] * 0.35 * np.exp(-t[: n - d] / 0.02)
    return finish(body * env + 0.6 * thump + flap, 0.7)


def clack(seed_shift):
    """A hollow wooden clack: two short damped knocks with a sharp click on top."""
    n = int(0.18 * SR)
    t = np.arange(n) / SR
    base = 820 + 90 * seed_shift
    knock = sum(amp * np.sin(2 * np.pi * base * mul * t) for mul, amp in ((1, 1.0), (2.7, 0.45), (5.1, 0.2)))
    knock *= np.exp(-t / 0.018)
    click = highpass(rng.standard_normal(n), 2500) * np.exp(-t / 0.002)
    one = knock + 0.5 * click
    d = int((0.045 + 0.006 * seed_shift) * SR)  # heel then blade tip
    two = np.zeros(n)
    two[d:] = one[: n - d] * 0.55
    return finish(one + two, 0.75)


for i in range(3):
    sf.write(out / f"slap{i + 1}.ogg", slap(i), SR, format="OGG", subtype="VORBIS")
    sf.write(out / f"clack{i + 1}.ogg", clack(i), SR, format="OGG", subtype="VORBIS")
print("wrote", sorted(p.name for p in out.glob("*.ogg")))
