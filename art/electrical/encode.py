"""Review reel from the client fixture. Mix the original cues at the scripted cadence."""
import argparse
from pathlib import Path
import subprocess
import tempfile

import numpy as np
import soundfile as sf

parser = argparse.ArgumentParser()
parser.add_argument("--ffmpeg", default="ffmpeg")
parser.add_argument("--output", default="build/electrical.mp4")
args = parser.parse_args()
frames = Path("run/electrical/studies")
sound = Path("src/main/resources/assets/exora/sounds/electrical")
if any(not (frames / f"frame-{i}.png").is_file() for i in range(80)):
    raise SystemExit("Run the electrical film fixture first")
command = [args.ffmpeg, "-nostdin", "-loglevel", "error", "-framerate", "20", "-i", frames / "frame-%d.png"]
events = [(51, "stamp", .55)]
for turn in range(8):
    events.extend([(5+9*turn, "wind", .35), (7+9*turn, "motor", .14)])
rate = 44100
mix = np.zeros(4 * rate)
for tick, cue, gain in events:
    wave, hz = sf.read(sound / (cue + ".ogg"))
    assert hz == rate
    if cue == "motor":
        wave = wave[:rate // 4]
        wave[-1764:] *= np.linspace(1, 0, 1764)
    start = tick * rate // 20
    mix[start:start+len(wave)] += wave * gain
with tempfile.TemporaryDirectory(dir=frames) as temp:
    path = Path(temp) / "mix.wav"
    sf.write(path, mix, rate)
    subprocess.run(command + ["-i", path, "-frames:v", "80", "-t", "4", "-c:v", "libx264",
                              "-crf", "15", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "160k",
                              "-movflags", "+faststart", args.output], check=True, timeout=90)
