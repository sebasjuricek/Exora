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
modes = parser.add_mutually_exclusive_group()
modes.add_argument("--manufacturing", action="store_true")
modes.add_argument("--steam", action="store_true")
modes.add_argument("--equipment", action="store_true")
modes.add_argument("--construction", action="store_true")
args = parser.parse_args()
family = next((name for name in ("steam", "manufacturing", "equipment", "construction") if getattr(args, name)), "electrical")
frames = Path("run") / family / "studies"
sound = Path("src/main/resources/assets/exora/sounds") / family
length = {"steam": 260, "manufacturing": 120, "equipment": 287, "construction": 156, "electrical": 80}[family]
if any(not (frames / f"frame-{i}.png").is_file() for i in range(length)):
    raise SystemExit(f"Run the {family} film fixture first")
command = [args.ffmpeg, "-nostdin", "-loglevel", "error", "-framerate", "20", "-i", frames / "frame-%d.png"]
if args.steam:
    # Omit the clearance inspection between the crank and relief shots.
    # Two sessions. The last 80 frames start with a cut feed and held machinery.
    events = [(12, "pump", .14), (31, "pump", .3), (50, "pump", .27), (177, "crush", .29)]
    events.extend((i, "stroke", .33 if 55 <= i < 100 else .15) for i in range(2, 179, 16))
    events.extend((i, "vent", .29 if 100 <= i < 140 else .09) for i in range(55, 175, 12))
    events.extend((i, "stroke", .19) for i in range(202, 256, 16))
    events.extend((i, "vent", .13) for i in range(204, 256, 12))
    events.extend([(210, "crush", .24), (217, "pump", .14), (250, "crush", .24)])
elif args.construction:
    # Hold for the three rear casings, release, then tap through the last eight strokes before save.
    events = [(i, "setter", .36) for i in (37, 41, 45, *range(77, 148, 10))]
elif args.equipment:
    # Third person, five held profiles, four breaks (last one manual), lock and sample.
    events = [(147, "assist", .32), (162, "assist", .32), (177, "cutout", .39),
              (216, "lock", .38), (246, "sample", .42)]
elif args.manufacturing:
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
if args.steam:
    mix = np.concatenate((mix[:79 * rate // 20], mix[105 * rate // 20:]))
with tempfile.TemporaryDirectory(dir=frames) as temp:
    path = Path(temp) / "mix.wav"
    sf.write(path, mix, rate)
    command += ["-i", path]
    if args.steam:
        command += ["-vf", "select='not(between(n,79,104))',setpts=N/(20*TB)"]
        length -= 26
    if args.equipment:
        command += ["-filter_complex",
                    "[0:v]split=3[a][b][c];[a]trim=end_frame=20,setpts=PTS-STARTPTS[suit];"
                    "[b]trim=start_frame=180:end_frame=287,setpts=PTS-STARTPTS[tools];"
                    "[c]trim=start_frame=20:end_frame=180,setpts=PTS-STARTPTS[field];"
                    "[suit][tools][field]concat=n=3:v=1:a=0"]
    subprocess.run(command + ["-frames:v", str(length), "-t", str(length / 20), "-c:v", "libx264",
                              "-crf", "15", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "160k",
                              "-movflags", "+faststart", args.output or f"build/{family}.mp4"], check=True, timeout=90)
