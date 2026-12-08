"""Generate original, royalty-free ambient tones for COSMOS (no external audio)."""
import math, wave, array, sys
from pathlib import Path
out = Path(sys.argv[1])
out.parent.mkdir(parents=True, exist_ok=True)
rate, duration = 22050, 16
samples = array.array('h')
for i in range(rate*duration):
    t=i/rate
    value=0.065*math.sin(2*math.pi*55*t)+0.032*math.sin(2*math.pi*82.5*t)+0.025*math.sin(2*math.pi*110*t)*(0.65+0.35*math.cos(2*math.pi*t/8))+0.014*math.sin(2*math.pi*165*t)*(0.65+0.35*math.cos(2*math.pi*t/16))
    samples.append(int(32767*value))
if sys.byteorder != 'little': samples.byteswap()
with wave.open(str(out),'wb') as w:
    w.setnchannels(1)
    w.setsampwidth(2)
    w.setframerate(rate)
    w.writeframes(samples.tobytes())
