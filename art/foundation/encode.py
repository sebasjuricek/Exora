"""Mux the 120 unmodified Minecraft frames with the isolated cue masters. Requires FFmpeg."""
import argparse
from pathlib import Path
import subprocess

parser = argparse.ArgumentParser()
parser.add_argument("--ffmpeg", default="ffmpeg")
parser.add_argument("--output", default="build/foundation.mp4")
args = parser.parse_args()
frames = Path("run/foundation/motion")
sound = Path("src/gameTest/resources/assets/exora/sounds/foundation")
if any(not (frames / f"frame-{i}.png").is_file() for i in range(120)):
    raise SystemExit("Run gradlew runClient -PfoundationStudy=motion first")
# 30 fps. Latch, bottom dead center at frame 30, two seconds of spindle starting at frame 60.
mix = ("[1:a]volume=0.47,adelay=125[a];[2:a]volume=0.86,adelay=1000[b];"
       "[3:a]volume=0.28,afade=t=in:d=0.09,afade=t=out:st=1.8:d=0.2,adelay=2000[c];"
       "[a][b][c]amix=inputs=3:normalize=0[mix]")
subprocess.run([args.ffmpeg, "-nostdin", "-loglevel", "error", "-framerate", "30", "-i", frames / "frame-%d.png",
                "-i", sound / "detent.ogg", "-i", sound / "stroke.ogg", "-i", sound / "spindle.ogg",
                "-filter_complex", mix, "-map", "0:v", "-map", "[mix]", "-t", "4", "-c:v", "libx264",
                "-crf", "15", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "160k", "-movflags", "+faststart",
                args.output], check=True)
