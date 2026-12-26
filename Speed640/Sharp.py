"""Witness that the finite additive loss 228 cannot be reduced for arbitrary pasts."""
from pathlib import Path
band = {tuple(map(int, line.split())) for line in
        Path("../Motion64/medium.txt").read_text().splitlines()[1:]}
past = {(52, 130), (51, 131), (52, 132)}
flips = set()
u, w, d = 53, 131, 3  # west
for t in range(93):
    if u == 85:
        if t != 92:
            raise ValueError(t)
        print("First arrival at distance 32 after 92 steps. Deficit", 10*32-t)
        break
    dark = ((u % 64, w) in band if u >= 53 else (u, w) in past)
    dark ^= (u, w) in flips
    flips ^= {(u, w)}
    d = (d + (3 if dark else 1)) % 4
    u += (1, -1, -1, 1)[d]
    w += (1, 1, -1, -1)[d]
else:
    raise ValueError("No arrival")
