package arcadium.clientother.zombies.data;

import arcadium.clientother.util.text.I18n;

public enum DetectionConfidence {
    CONFIRMED("Confirmed (Official/Authoritative)"),
    VERIFIED("Verified In-game"),
    PROBABLE("Probable"),
    UNVERIFIED("Unverified/Speculative"),
    UNKNOWN("Unknown");

    private final String description;

    DetectionConfidence(String description) {
        this.description = description;
    }

    public String getDescription() {
        return I18n.get(this.name() + "_CONFIDENCE");
    }
}
