from __future__ import annotations

import hashlib
import math
import re

DIMENSIONS = 64
MODEL_KEY = "hash-embed-demo"
MODEL_VERSION = "0.1.0-demo"

_TOKEN = re.compile(r"[^\w]+", re.UNICODE)


def tokenize(text: str) -> list[str]:
    parts = _TOKEN.split(text.lower())
    return [part for part in parts if len(part) >= 2]


def embed(text: str) -> list[float]:
    raw = [0.0] * DIMENSIONS
    for token in tokenize(text):
        digest = hashlib.sha256(token.encode("utf-8")).digest()
        index = ((digest[0] << 8) | digest[1]) % DIMENSIONS
        raw[index] += 1.0 if (digest[2] & 1) == 0 else -1.0
    norm = math.sqrt(sum(value * value for value in raw))
    if norm == 0:
        vector = [0.0] * DIMENSIONS
        vector[0] = 1.0
        return vector
    return [value / norm for value in raw]
