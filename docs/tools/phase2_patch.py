"""Phase 2 patch: module subscription lifecycle + ESP framebuffer size check.

Checks every replacement matches exactly once, so a silent no-op cannot pass.
"""
import re
import sys

ROOT = r"F:\Projects\zomrat\src\main\java"


def patch(path, pattern, replacement, label):
    with open(path, "r", encoding="utf-8", newline="") as fh:
        text = fh.read()
    matches = list(re.finditer(pattern, text, re.S))
    if len(matches) != 1:
        print(f"FAIL {label}: {len(matches)} matches")
        sys.exit(1)
    new_text = text[:matches[0].start()] + replacement + text[matches[0].end():]
    with open(path, "w", encoding="utf-8", newline="") as fh:
        fh.write(new_text)
    print(f"ok   {label}")


module_path = ROOT + r"\zomrat\clientother\module\Module.java"
patch(
    module_path,
    r"public void setEnabled\(boolean enabled\) \{\s*if \(this\.enabled != enabled\) \{\s*"
    r"this\.enabled = enabled;\s*if \(enabled\) \{\s*this\.onEnabled\(\);\s*\}\s*"
    r"else \{\s*this\.onDisabled\(\);\s*\}\s*\}\s*\}",
    """public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            if (enabled) {
                // Phase 2: enabled modules are subscribed, disabled ones are not (audit finding M-1).
                zomrat.clientmisc.event.EventManager.register(this);
                this.onEnabled();
            } else {
                zomrat.clientmisc.event.EventManager.unregister(this);
                this.onDisabled();
            }
        }
    }""",
    "Module.setEnabled -> bus subscription lifecycle",
)

esp_path = ROOT + r"\zomrat\clientother\module\modules\ESP.java"
patch(
    esp_path,
    r"if \(this\.framebuffer == null\) \{\s*this\.framebuffer = "
    r"new Framebuffer\(mc\.displayWidth, mc\.displayHeight, false\);\s*\}",
    """if (this.framebuffer == null
                            || this.framebuffer.framebufferWidth != mc.displayWidth
                            || this.framebuffer.framebufferHeight != mc.displayHeight) {
                        if (this.framebuffer != null) {
                            this.framebuffer.deleteFramebuffer();
                        }
                        this.framebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, false);
                    }""",
    "ESP outline framebuffer -> size-checked allocation",
)
print("done")
