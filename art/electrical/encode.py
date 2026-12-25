"""Review reel from the client fixture. Mix the original cues at the scripted cadence."""
import argparse
from pathlib import Path
import subprocess
import tempfile

import numpy as np
import soundfile as sf

parser = argparse.ArgumentParser()
parser.add_argument("--ffmpeg", default="ffmpeg")
parser.add_argument("--output")
parser.add_argument("--manufacturing", action="store_true")
args = parser.parse_args()
family = "manufacturing" if args.manufacturing else "electrical"
frames = Path("run") / family / "studies"
sound = Path("src/main/resources/assets/exora/sounds") / family
length = 120 if args.manufacturing else 80
if any(not (frames / f"frame-{i}.png").is_file() for i in range(length)):
    raise SystemExit(f"Run the {family} film fixture first")
command = [args.ffmpeg, "-nostdin", "-loglevel", "error", "-framerate", "20", "-i", frames / "frame-%d.png"]
if args.manufacturing:
    events = [(6, "ignite", .4), (8, "draw", .33), (55, "draw", .28), (64, "quench", .2)]
    events.extend((7+20*i, "drive", .08) for i in range(6))
else:
    events = [(51, "stamp", .55)]
    for turn in range(8):
        events.extend([(5+9*turn, "wind", .35), (7+9*turn, "motor", .14)])
rate = 44100
mix = np.zeros(length * rate // 20)
for tick, cue, gain in events:
    wave, hz = sf.read(sound / (cue + ".ogg"))
    assert hz == rate
    if cue == "motor":
        wave = wave[:rate // 4]
        wave[-1764:] *= np.linspace(1, 0, 1764)
    start = tick * rate // 20
    mix[start:start+len(wave)] += wave[:len(mix)-start] * gain
with tempfile.TemporaryDirectory(dir=frames) as temp:
    path = Path(temp) / "mix.wav"
    sf.write(path, mix, rate)
    subprocess.run(command + ["-i", path, "-frames:v", str(length), "-t", str(length / 20), "-c:v", "libx264",
                              "-crf", "15", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "160k",
                              "-movflags", "+faststart", args.output or f"build/{family}.mp4"], check=True, timeout=90)
