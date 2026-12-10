"""Minecraft 1.8.9 ships Gson 2.2.4, whose JsonObject does not extend Map.

keySet()/size() therefore do not exist; entrySet() does (and has existed in every version).
"""
import sys

PATH = r"F:\Projects\zomrat\src\main\java\dev\m1ckey\zombies\config\ConfigDocument.java"

with open(PATH, "r", encoding="utf-8", newline="") as fh:
    text = fh.read()

OLD = """    /** Module names present in the document, in file order. */
    public List<String> moduleNames() {
        List<String> names = new ArrayList<String>();
        for (String name : this.root.keySet()) {
            names.add(name);
        }
        return Collections.unmodifiableList(names);
    }

    public int size() {
        return this.root.size();
    }"""

NEW = """    /**
     * Module names present in the document, in file order.
     *
     * <p>Uses {@code entrySet()} rather than {@code keySet()}/{@code size()}: Minecraft 1.8.9 ships Gson
     * 2.2.4, whose {@code JsonObject} does not yet extend {@code Map}. This is a real portability
     * constraint of the target environment, not a style choice.</p>
     */
    public List<String> moduleNames() {
        List<String> names = new ArrayList<String>();
        for (java.util.Map.Entry<String, JsonElement> entry : this.root.entrySet()) {
            names.add(entry.getKey());
        }
        return Collections.unmodifiableList(names);
    }

    public int size() {
        return this.root.entrySet().size();
    }"""

if OLD not in text:
    print("FAIL: moduleNames block not found")
    sys.exit(1)
text = text.replace(OLD, NEW, 1)

old_to_string = 'return "ConfigDocument{modules=" + this.root.size() + \'}\';'
new_to_string = 'return "ConfigDocument{modules=" + this.root.entrySet().size() + \'}\';'
if old_to_string in text:
    text = text.replace(old_to_string, new_to_string, 1)
    print("ok: toString updated")

with open(PATH, "w", encoding="utf-8", newline="") as fh:
    fh.write(text)
print("ok: gson 2.2.4 compatible")
