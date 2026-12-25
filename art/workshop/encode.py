"""Mux the Minecraft tick captures with the production one-shots. Run from the repository root."""
import argparse
from pathlib import Path
import subprocess

parser = argparse.ArgumentParser()
parser.add_argument("--ffmpeg", default="ffmpeg")
parser.add_argument("--output", default="build/workshop.mp4")
args = parser.parse_args()
frames = Path("run/workshop/studies")
sound = Path("src/main/resources/assets/exora/sounds/workshop")
if any(not (frames / f"frame-{i}.png").is_file() for i in range(100)):
    raise SystemExit("Run gradlew runClient -PworkshopStudy=film first")
# The first plate already has one stroke. The second starts from zero.
events = [(11, "stroke"), (21, "stroke"), (31, "finish"),
          (55, "stroke"), (61, "stroke"), (67, "stroke"), (73, "finish")]
command = [args.ffmpeg, "-nostdin", "-loglevel", "error", "-framerate", "20", "-i", frames / "frame-%d.png"]
mix = []
for n, (tick, cue) in enumerate(events, 1):
    command.extend(["-i", sound / (cue + ".ogg")])
    gain = .68 if cue == "finish" else .48
    mix.append(f"[{n}:a]volume={gain},adelay={(tick+2)*50}[s{n}]")
tracks = "".join(f"[s{n+1}]" for n in range(len(events)))
mix.append(f"{tracks}amix=inputs={len(events)}:normalize=0,apad[mix]")
subprocess.run(command + ["-filter_complex", ";".join(mix), "-map", "0:v", "-map", "[mix]", "-t", "5",
                          "-c:v", "libx264", "-crf", "15", "-pix_fmt", "yuv420p", "-c:a", "aac",
                          "-b:a", "160k", "-movflags", "+faststart", args.output], check=True)
