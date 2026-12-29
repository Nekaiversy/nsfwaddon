"""Check rendered foreground against measurements of the reviewed 854x480 frames."""
import sys
from pathlib import Path
from PIL import Image, ImageChops

folder = Path(sys.argv[1])


def read(label):
    path, = folder.glob(f"*_{label}.png")
    image = Image.open(path).convert("RGB")
    assert image.size == (854, 480), (path, image.size)
    return image


def difference(a, b):
    mask = ImageChops.difference(a, b).convert("L").point(lambda v: 255 if v > 16 else 0)
    return mask.histogram()[255]


# Compare only the torso. The same clock phase must have no effect during arrest.
rect = (396, 219, 472, 295)
expanded, beat, stopped = (read(f"scene-{i}00").crop(rect) for i in (3, 4, 5))
pulse = difference(expanded, beat)
rest = difference(expanded, stopped)
assert pulse > 420 and rest < pulse * .15, (pulse, rest)
assert difference(read("scene-100").crop((340, 40, 515, 450)),
                  read("scene-200").crop((340, 40, 515, 450))) > 4500

# Check silhouette coverage and spread. Do not compare the animated world behind the scene.
reference = {20: (8847, 134), 46: (9694, 148), 50: (9450, 107), 67: (6531, 209), 82: (2493, 377)}
for phase, (area, width) in reference.items():
    frame = read(f"scene{phase}")
    xs = [i % frame.width for i, (r, g, b) in enumerate(frame.getdata())
          if (r > 100 and r > 1.23 * b and r > 1.1 * g) or (g > 124 and g > 1.55 * b and g > r)]
    assert abs(len(xs) / area - 1) < .22, (phase, len(xs), area)
    assert abs((max(xs) - min(xs) + 1) / width - 1) < .18, (phase, min(xs), max(xs))
print(f"SCENES_PASS pulse={pulse} arrested={rest} totem={len(reference)}")
