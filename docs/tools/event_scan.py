"""Extract every @EventTarget handler: class, method, event type, priority."""
import os
import re
import json
from collections import Counter, defaultdict

SRC = r"F:\Projects\OpenArcadium\src\main\java"
OUT = r"F:\Projects\zomrat\docs\audit\data"

SIG_RE = re.compile(
    r"@EventTarget(?:\(\s*(?:Priority\.)?(\w+)\s*\))?\s*"
    r"(?:@\w+(?:\([^)]*\))?\s*)*"
    r"public\s+void\s+(\w+)\s*\(\s*(?:final\s+)?(\w+)\s+\w+\s*\)",
    re.S,
)
PKG_RE = re.compile(r"^\s*package\s+([\w.]+)\s*;", re.M)
CLASS_RE = re.compile(r"^\s*(?:public\s+)?(?:final\s+|abstract\s+)?class\s+(\w+)", re.M)

rows = []
per_event = Counter()
per_priority = Counter()

for root, _d, names in os.walk(SRC):
    for n in names:
        if not n.endswith(".java"):
            continue
        p = os.path.join(root, n)
        text = open(p, encoding="utf-8", errors="replace").read()
        pkg = (PKG_RE.search(text) or [None, "?"])[1]
        cm = CLASS_RE.search(text)
        cls = cm.group(1) if cm else n[:-5]
        rel = os.path.relpath(p, SRC).replace("\\", "/")
        for m in SIG_RE.finditer(text):
            prio = m.group(1) or "NORMAL"
            method, ev = m.group(2), m.group(3)
            rows.append({"file": rel, "package": pkg, "class": cls,
                         "method": method, "event": ev, "priority": prio})
            per_event[ev] += 1
            per_priority[prio] += 1

os.makedirs(OUT, exist_ok=True)
with open(os.path.join(OUT, "event-handlers.json"), "w", encoding="utf-8") as fh:
    json.dump(rows, fh, indent=1)
with open(os.path.join(OUT, "event-handlers.tsv"), "w", encoding="utf-8") as fh:
    fh.write("class\tmethod\tevent\tpriority\tfile\n")
    for r in sorted(rows, key=lambda x: (x["event"], x["class"])):
        fh.write(f"{r['class']}\t{r['method']}\t{r['event']}\t{r['priority']}\t{r['file']}\n")

print(f"handlers: {len(rows)}")
print("\nBy event type:")
for k, v in per_event.most_common():
    print(f"  {v:3d}  {k}")
print("\nBy priority:")
for k, v in per_priority.most_common():
    print(f"  {v:3d}  {k}")

print("\nPacketEvent listeners (run on Netty thread):")
for r in rows:
    if r["event"] == "PacketEvent":
        print(f"  {r['class']}.{r['method']}  ({r['file']})")
print("\nRender2DEvent listeners:")
for r in rows:
    if r["event"] in ("Render2DEvent",):
        print(f"  {r['class']}.{r['method']}  prio={r['priority']}  ({r['file']})")
print("\nRender3DEvent listeners:")
for r in rows:
    if r["event"] in ("Render3DEvent",):
        print(f"  {r['class']}.{r['method']}  prio={r['priority']}  ({r['file']})")
