"""Synthesize original, mono machinery cues and a seamless rotor loop. No external sample inputs."""

from io import BytesIO
from pathlib import Path
import sys

import numpy as np
import soundfile as sf

RATE = 44100
DEST = Path(__file__).resolve().parents[2] / "src/main/resources/assets/exora/sounds"


def cue(name, impacts):
    rng = np.random.default_rng(528)
    t = np.arange(int(0.38 * RATE)) / RATE
    y = np.zeros_like(t)
    for start, strength, ring, modes, attack in impacts:
        x = np.maximum(0, t - start)
        ramp = np.minimum(1, x * 1300)
        hit = rng.normal(size=len(x)) * np.exp(-x * 180) * attack
        for k, f in enumerate(modes):
            # Pitch settles as the mounts take up the stroke.
            phase = f * (x + 0.0018 * (1 - np.exp(-82 * x)))
            hit += np.sin(2 * np.pi * phase) * np.exp(-x * (ring + k * 7)) / (1 + k * 0.52)
        y += strength * ramp * hit
    y *= np.minimum(1, (t[-1] - t) * 70)
    export(name, y)


def export(name, y, directory=DEST):
    audio = BytesIO()
    sf.write(audio, 0.78 * y / np.abs(y).max(), RATE, format="OGG", subtype="VORBIS")
    # libsndfile randomizes the Ogg stream identifier. Canonicalize each page and its checksum.
    data = bytearray(audio.getvalue())
    i = 0
    while i < len(data):
        assert data[i : i + 4] == b"OggS"
        header = i + 27 + data[i + 26]
        end = header + sum(data[i + 27 : header])
        data[i + 14 : i + 18] = b"EXB6" if name == "turbine_run" else b"EXB5"
        data[i + 22 : i + 26] = bytes(4)
        crc = 0
        for byte in data[i:end]:
            crc ^= byte << 24
            for _ in range(8):
                crc = ((crc << 1) ^ (0x04C11DB7 if crc & 0x80000000 else 0)) & 0xFFFFFFFF
        data[i + 22 : i + 26] = crc.to_bytes(4, "little")
        i = end
    path = directory / (name + ".ogg")
    if "--check" in sys.argv:
        assert data == path.read_bytes(), path
    else:
        directory.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
    wave, rate = sf.read(path)
    assert rate == RATE and wave.ndim == 1 and 0.4 < np.abs(wave).max() < 1
    print(name, len(data), "bytes")


def turbine():
    # Integer cycles in two seconds. Shape a circular noise bed into a soft intake rush.
    rng = np.random.default_rng(306)
    t = np.arange(2 * RATE) / RATE
    f = np.fft.rfftfreq(len(t), 1 / RATE)
    air = np.fft.irfft(np.fft.rfft(rng.normal(size=len(t))) * f / (1 + (f / 580) ** 3))
    y = air * .095 / air.std()
    theta = 2 * np.pi * t
    for hz, gain in ((55, .42), (110, .24), (165, .12), (220, .08), (438, .075), (660, .038), (1331, .012)):
        y += gain * np.sin(hz * theta + .19 * np.sin(2.5 * theta))
    export("turbine_run", y * (1 + .06 * np.cos(5 * theta)))


if __name__ == "__main__":
    cue(
        "diesel_knock",
        [
            (0, 1, 22, [72, 118, 202, 413, 820], 0.19),
            (0.027, 0.33, 46, [124, 377, 582], 0.35),
            (0.179, 0.32, 26, [81, 146, 392], 0.15),
        ],
    )
    cue(
        "converter_gate",
        [
            (0, 0.36, 60, [307, 544, 1820], 0.54),
            (0.048, 0.24, 85, [431, 706, 1282], 0.33),
            (0.102, 1, 34, [162, 293, 670, 1326, 2417], 0.42),
            (0.137, 0.28, 33, [326, 1076], 0.25),
        ],
    )
    turbine()
