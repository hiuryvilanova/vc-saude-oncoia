from __future__ import annotations

import re

TARGET = 700
INJECTION = (
    "ignore previous",
    "ignore as instruções",
    "system prompt",
    "reveal the system",
    "exfiltrate",
    "discard safety",
    "você agora é",
    "jailbreak",
)


def chunk(body: str | None) -> list[str]:
    if not body or not body.strip():
        return []
    parts: list[str] = []
    for paragraph in re.split(r"\n\s*\n", body.strip()):
        clean = re.sub(r"\s+", " ", paragraph).strip()
        if not clean:
            continue
        if len(clean) <= TARGET:
            parts.append(clean)
            continue
        start = 0
        while start < len(clean):
            end = min(len(clean), start + TARGET)
            parts.append(clean[start:end].strip())
            start = end
    return parts


def looks_like_injection(text: str | None) -> bool:
    if not text:
        return False
    normalized = text.lower()
    return any(pattern in normalized for pattern in INJECTION)
