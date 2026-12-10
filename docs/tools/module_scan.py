"""Mechanical module inventory: constructor args, properties, handlers, scans."""
import json
import os
import re

SRC = r"F:\Projects\OpenArcadium\src\main\java"
MODDIR = os.path.join(SRC, "zomrat", "clientother", "module", "modules")
OUT = r"F:\Projects\zomrat\docs\audit\data"

CTOR_RE = re.compile(r"super\s*\(\s*\"([^\"]+)\"\s*,\s*(true|false)\s*(?:,\s*(true|false)\s*)?\)")
PROP_RE = re.compile(
    r"(?:public|private|protected)\s+(?:static\s+)?(?:final\s+)?"
    r"([\w.]*\b\w*Property)\s+(\w+)\s*=\s*new\s+[\w.]+\s*\(\s*(?:\"([^\"]*)\")?", re.S)
HANDLER_RE = re.compile(r"@EventTarget(?:\(\s*(?:Priority\.)?(\w+)\s*\))?\s*"
                        r"(?:@\w+(?:\([^)]*\))?\s*)*public\s+void\s+(\w+)\s*\(\s*(\w+)")
SCAN_RE = re.compile(r"loadedEntityList|playerEntities|findNearestEntityWithinAABB|getEntitiesWithinAABB")
CLASS_RE = re.compile(r"public\s+class\s+(\w+)")

rows = []
for name in sorted(os.listdir(MODDIR)):
    if not name.endswith(".java"):
        continue
    path = os.path.join(MODDIR, name)
    text = open(path, encoding="utf-8", errors="replace").read()
    loc = text.count("\n") + 1
    cm = CLASS_RE.search(text)
    cls = cm.group(1) if cm else name[:-5]
    ctor = CTOR_RE.search(text)
    props = []
    for m in PROP_RE.finditer(text):
        props.append({"field": m.group(2), "type": m.group(1), "key": m.group(3) or ""})
    handlers = [{"prio": h.group(1) or "NORMAL", "method": h.group(2), "event": h.group(3)}
                for h in HANDLER_RE.finditer(text)]
    scans = len(SCAN_RE.findall(text))
    rows.append({
        "class": cls,
        "file": name,
        "loc": loc,
        "module_name": ctor.group(1) if ctor else "",
        "default_enabled": (ctor.group(2) == "true") if ctor else None,
        "default_hidden": (ctor.group(3) == "true") if ctor and ctor.group(3) else False,
        "property_count": len(props),
        "properties": props,
        "handlers": handlers,
        "scan_sites": scans,
    })

with open(os.path.join(OUT, "module-inventory.json"), "w", encoding="utf-8") as fh:
    json.dump(rows, fh, indent=1)

with open(os.path.join(OUT, "module-inventory.tsv"), "w", encoding="utf-8") as fh:
    fh.write("class\tmoduleName\tdefaultOn\thidden\tloc\tprops\thandlers\tevents\tscanSites\tfile\n")
    for r in sorted(rows, key=lambda x: x["class"].lower()):
        ev = ",".join(sorted({h["event"] for h in r["handlers"]}))
        fh.write(f"{r['class']}\t{r['module_name']}\t{r['default_enabled']}\t{r['default_hidden']}\t"
                 f"{r['loc']}\t{r['property_count']}\t{len(r['handlers'])}\t{ev}\t{r['scan_sites']}\t{r['file']}\n")

print(f"modules parsed: {len(rows)}")
print(f"{'class':32s} {'name':22s} on  props hnd events")
for r in sorted(rows, key=lambda x: -x["loc"]):
    ev = ",".join(sorted({h["event"] for h in r["handlers"]})) or "-"
    on = "Y" if r["default_enabled"] else "n"
    print(f"{r['class']:32s} {r['module_name']:22s} {on:2s} {r['property_count']:5d} "
          f"{len(r['handlers']):3d} {ev}")
print("\nmodules with entity scans in module code:")
for r in sorted(rows, key=lambda x: -x["scan_sites"]):
    if r["scan_sites"]:
        print(f"  {r['scan_sites']:2d}  {r['class']} ({r['file']})")
print("\nno @EventTarget handler (pure utility or listener-free):")
for r in rows:
    if not r["handlers"]:
        print(f"  {r['class']} ({r['file']})")
