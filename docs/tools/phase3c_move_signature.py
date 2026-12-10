"""Move EntitySignature from the zombies.rule package to the game package.

Snapshots need to carry the signature; keeping it in the rules package would make game depend on
rules. This script rewrites the package/imports and deletes the old file.
"""
import os
import sys

ROOT = r"F:\Projects\zomrat\src\main\java"
OLD = os.path.join(ROOT, r"dev\m1ckey\zombies\game\zombies\rule\EntitySignature.java")
NEW = os.path.join(ROOT, r"dev\m1ckey\zombies\game\EntitySignature.java")

with open(OLD, "r", encoding="utf-8", newline="") as fh:
    text = fh.read()
text = text.replace("package dev.m1ckey.zombies.game.zombies.rule;",
                    "package dev.m1ckey.zombies.game;")
with open(NEW, "w", encoding="utf-8", newline="") as fh:
    fh.write(text)
os.remove(OLD)
print("moved EntitySignature -> game package")

RULE_DIR = os.path.join(ROOT, r"dev\m1ckey\zombies\game\zombies\rule")
IMPORT = "import dev.m1ckey.zombies.game.EntitySignature;\n"

for name in ("Rule.java", "RuleContext.java", "BossRules.java", "SpecialEnemyRules.java"):
    path = os.path.join(RULE_DIR, name)
    with open(path, "r", encoding="utf-8", newline="") as fh:
        body = fh.read()
    if IMPORT in body:
        continue
    # insert after the package line (before the first import or the first blank after package)
    package_end = body.index(";", body.index("package ")) + 1
    body = body[:package_end + 1] + "\n" + IMPORT + body[package_end + 1:]
    with open(path, "w", encoding="utf-8", newline="") as fh:
        fh.write(body)
    print("import added to", name)

TEST = os.path.join(ROOT, r"dev\m1ckey\zombies\test\ZombiesRulesTest.java")
with open(TEST, "r", encoding="utf-8", newline="") as fh:
    body = fh.read()
body = body.replace("import dev.m1ckey.zombies.game.zombies.rule.EntitySignature;",
                    "import dev.m1ckey.zombies.game.EntitySignature;")
with open(TEST, "w", encoding="utf-8", newline="") as fh:
    fh.write(body)
print("test import updated")
