"""Phase 2 patch 2: move the delayed-packet flush from the network thread to the client thread.

F-18: shouldDelay() runs on Netty; on join/respawn it called setDelayState(false) which calls
packet.processPacket(...) - vanilla world initialisation off the client thread. The flush is now
requested and performed on the next client tick (POST), preserving order and cancellation.
"""
import re
import sys

PATH = r"F:\Projects\zomrat\src\main\java\zomrat\clientother\management\DelayManager.java"


def patch(pattern, replacement, label):
    with open(PATH, "r", encoding="utf-8", newline="") as fh:
        text = fh.read()
    matches = list(re.finditer(pattern, text, re.S))
    if len(matches) != 1:
        print(f"FAIL {label}: {len(matches)} matches")
        sys.exit(1)
    text = text[:matches[0].start()] + replacement + text[matches[0].end():]
    with open(PATH, "w", encoding="utf-8", newline="") as fh:
        fh.write(text)
    print(f"ok   {label}")


# 1. field for the deferred request
patch(
    r"public long delay = 0L;",
    """public long delay = 0L;

    // Phase 2 (F-18): set from the network thread, consumed on the next client tick.
    private volatile boolean flushRequested;""",
    "DelayManager.flushRequested field",
)

# 2. do not drain on the network thread
patch(
    r"\} else \{\s*this\.setDelayState\(false, this\.delayModule\);\s*return false;\s*\}",
    """} else {

            // Phase 2 (F-18): never process packets on the Netty thread. Request a client-thread
            // flush instead; the join/respawn packet itself still passes through undelayed.
            this.flushRequested = true;

            return false;

        }""",
    "DelayManager.shouldDelay -> defer flush",
)

# 3. perform the flush on the client thread
patch(
    r"if \(event\.getType\(\) == EventType\.POST\) \{\s*if \(mc\.thePlayer\.isDead\) \{",
    """if (event.getType() == EventType.POST) {

            if (this.flushRequested) {

                this.flushRequested = false;

                this.setDelayState(false, this.delayModule);

            }

            if (mc.thePlayer.isDead) {""",
    "DelayManager.onTick -> client-thread flush",
)
print("done")
