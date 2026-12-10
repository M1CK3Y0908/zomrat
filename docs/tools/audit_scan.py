"""Phase-0 static audit scan for the Zomrat source tree.

Read-only: walks the source tree, extracts facts, writes JSON/TSV/Markdown
summaries under F:\Projects\zomrat\docs\audit\data\.
"""
import json
import os
import re
import sys
from collections import Counter, defaultdict

SRC = r"F:\Projects\OpenArcadium\src\main\java"
OUT = r"F:\Projects\zomrat\docs\audit\data"

PKG_RE = re.compile(r"^\s*package\s+([\w.]+)\s*;", re.M)
IMPORT_RE = re.compile(r"^\s*import\s+(static\s+)?([\w.*]+)\s*;", re.M)
CLASS_RE = re.compile(r"^\s*(?:public\s+|final\s+|abstract\s+|static\s+)*"
                      r"(class|interface|enum)\s+(\w+)", re.M)
EVENTTARGET_RE = re.compile(r"@EventTarget")
MIXIN_RE = re.compile(r"@Mixin\s*\(\s*(?:value\s*=\s*)?\{?\s*([\w.$]+)")
INJECT_RE = re.compile(r"@(Inject|Redirect|Overwrite|ModifyConstant|ModifyArg|ModifyArgs|ModifyVariable|Accessor|Invoker)\b")

# Packages that are part of the client itself
INTERNAL_ROOTS = ("zomrat.", "dev.vonrommel.")
# Vendored / shadowed third-party packages inside src
VENDORED_ROOTS = ("org.slf4j.",)


def rel(path):
    return os.path.relpath(path, SRC).replace("\\", "/")


def main():
    os.makedirs(OUT, exist_ok=True)
    files = []
    for root, _dirs, names in os.walk(SRC):
        for n in names:
            if n.endswith(".java"):
                files.append(os.path.join(root, n))
    files.sort()

    records = []
    pkg_stats = defaultdict(lambda: {"files": 0, "loc": 0, "classes": 0})
    ext_imports = Counter()
    int_edges = Counter()          # (pkg_a, pkg_b) -> count
    eventtarget_classes = []
    mixin_rows = []

    for path in files:
        with open(path, "rb") as fh:
            raw = fh.read()
        # 168 files use malformed CRCRLF endings; normalise before counting so the
        # numbers are logical lines, not parser artifacts.
        if b"\r\r\n" in raw:
            text = raw.replace(b"\r\r\n", b"\n").decode("utf-8", "replace")
        else:
            text = raw.replace(b"\r\n", b"\n").decode("utf-8", "replace")
        logical = text.split("\n")
        if logical and logical[-1] == "":
            logical.pop()
        loc = len(logical)
        pm = PKG_RE.search(text)
        pkg = pm.group(1) if pm else "?"
        r = rel(path)
        imports = [m.group(2) for m in IMPORT_RE.finditer(text)]
        classes = [(m.group(1), m.group(2)) for m in CLASS_RE.finditer(text)]

        pkg_stats[pkg]["files"] += 1
        pkg_stats[pkg]["loc"] += loc
        pkg_stats[pkg]["classes"] += len(classes)

        internal = [i for i in imports if i.startswith(INTERNAL_ROOTS)]
        external = [i for i in imports if not i.startswith(INTERNAL_ROOTS)
                    and not i.startswith(VENDORED_ROOTS)]
        for e in external:
            ext_imports[".".join(e.split(".")[:2])] += 1
        for i in internal:
            target_pkg = ".".join(i.split(".")[:-1])
            if target_pkg != pkg:
                int_edges[(pkg, target_pkg)] += 1

        n_et = len(EVENTTARGET_RE.findall(text))
        if n_et:
            eventtarget_classes.append({"file": r, "package": pkg,
                                        "class": classes[0][1] if classes else "?",
                                        "event_handlers": n_et})

        mm = MIXIN_RE.search(text)
        if mm or "clientmain/mixin" in r.replace("\\", "/"):
            mixin_rows.append({
                "file": r,
                "package": pkg,
                "target": mm.group(1) if mm else "",
                "injections": Counter(INJECT_RE.findall(text)),
            })

        records.append({
            "file": r, "package": pkg, "loc": loc,
            "classes": [c[1] for c in classes],
            "imports_internal": len(internal),
            "imports_external": len(external),
            "event_handlers": n_et,
            "is_mixin": mm is not None,
        })

    # package-level rollups (first three segments = module boundary)
    def boundary(p):
        parts = p.split(".")
        return ".".join(parts[:3]) if len(parts) >= 3 else p

    boundaries = defaultdict(lambda: {"files": 0, "loc": 0, "classes": 0, "packages": set()})
    for p, st in pkg_stats.items():
        b = boundary(p)
        boundaries[b]["files"] += st["files"]
        boundaries[b]["loc"] += st["loc"]
        boundaries[b]["classes"] += st["classes"]
        boundaries[b]["packages"].add(p)

    b_edges = Counter()
    for (a, b), c in int_edges.items():
        ba, bb = boundary(a), boundary(b)
        if ba != bb:
            b_edges[(ba, bb)] += c

    total_loc = sum(r["loc"] for r in records)

    summary = {
        "source_root": SRC,
        "java_files": len(files),
        "total_loc": total_loc,
        "packages": len(pkg_stats),
        "mixin_classes": sum(1 for r in records if r["is_mixin"]),
        "event_handler_methods": sum(r["event_handlers"] for r in records),
        "event_handler_classes": len(eventtarget_classes),
        "modules": len([r for r in records if "clientother/module/modules/" in r["file"]]),
    }

    with open(os.path.join(OUT, "files.json"), "w", encoding="utf-8") as fh:
        json.dump(records, fh, indent=1)
    with open(os.path.join(OUT, "packages.json"), "w", encoding="utf-8") as fh:
        json.dump({p: {"files": s["files"], "loc": s["loc"], "classes": s["classes"]}
                   for p, s in sorted(pkg_stats.items())}, fh, indent=1)
    with open(os.path.join(OUT, "boundaries.json"), "w", encoding="utf-8") as fh:
        json.dump({b: {"files": s["files"], "loc": s["loc"], "classes": s["classes"],
                       "packages": sorted(s["packages"])}
                   for b, s in sorted(boundaries.items())}, fh, indent=1)
    with open(os.path.join(OUT, "summary.json"), "w", encoding="utf-8") as fh:
        json.dump(summary, fh, indent=1)
    with open(os.path.join(OUT, "external-imports.tsv"), "w", encoding="utf-8") as fh:
        fh.write("root\timport_count\n")
        for k, v in ext_imports.most_common():
            fh.write(f"{k}\t{v}\n")
    with open(os.path.join(OUT, "boundary-edges.tsv"), "w", encoding="utf-8") as fh:
        fh.write("from\tto\timports\n")
        for (a, b), c in sorted(b_edges.items(), key=lambda kv: -kv[1]):
            fh.write(f"{a}\t{b}\t{c}\n")
    with open(os.path.join(OUT, "eventtarget-classes.tsv"), "w", encoding="utf-8") as fh:
        fh.write("class\tpackage\thandlers\tfile\n")
        for e in sorted(eventtarget_classes, key=lambda x: -x["event_handlers"]):
            fh.write(f"{e['class']}\t{e['package']}\t{e['event_handlers']}\t{e['file']}\n")
    with open(os.path.join(OUT, "mixins.tsv"), "w", encoding="utf-8") as fh:
        fh.write("file\ttarget\tinjections\n")
        for m in mixin_rows:
            inj = ",".join(f"{k}x{v}" for k, v in sorted(m["injections"].items()))
            fh.write(f"{m['file']}\t{m['target']}\t{inj}\n")

    # mermaid graph: only edges with >=2 imports to keep it readable
    lines = ["graph LR"]
    ids = {b: f"P{i}" for i, b in enumerate(sorted(boundaries))}
    for b, s in sorted(boundaries.items()):
        lines.append(f'  {ids[b]}["{b}<br/>{s["files"]}f / {s["loc"]} loc"]')
    for (a, b), c in sorted(b_edges.items(), key=lambda kv: -kv[1]):
        if c >= 2:
            lines.append(f'  {ids[a]} -->|{c}| {ids[b]}')
    with open(os.path.join(OUT, "dependency-graph.mmd"), "w", encoding="utf-8") as fh:
        fh.write("\n".join(lines) + "\n")

    # module inventory table (module dir), sorted
    mods = [r for r in records if "clientother/module/modules/" in r["file"]]
    print(json.dumps(summary, indent=2))
    print("\nTop packages by LOC:")
    for p, s in sorted(pkg_stats.items(), key=lambda kv: -kv[1]["loc"])[:15]:
        print(f"  {s['loc']:6d}  {s['files']:3d}f  {p}")
    print("\nTop boundaries by LOC:")
    for b, s in sorted(boundaries.items(), key=lambda kv: -kv[1]["loc"])[:15]:
        print(f"  {s['loc']:6d}  {s['files']:3d}f  {b}")
    print("\nTop external import roots:")
    for k, v in ext_imports.most_common(15):
        print(f"  {v:4d}  {k}")
    print("\nMost-connected boundaries:")
    for (a, b), c in sorted(b_edges.items(), key=lambda kv: -kv[1])[:15]:
        print(f"  {c:3d}  {a} -> {b}")
    print(f"\nmodules: {len(mods)}  mixins: {summary['mixin_classes']}  "
          f"event-handler methods: {summary['event_handler_methods']}")


if __name__ == "__main__":
    sys.exit(main())
