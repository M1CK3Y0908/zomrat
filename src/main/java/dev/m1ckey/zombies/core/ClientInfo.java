package dev.m1ckey.zombies.core;

/**
 * Identity of the client build.
 *
 * <p>The legacy display strings ({@code Zomrat}, its chat prefix and the version shown in the window
 * title) are intentionally <em>not</em> changed here: renaming user-visible identity is a product
 * decision plus a config/UI concern, and Phase 1 must not change behaviour. See the roadmap,
 * Phase 7.</p>
 */
public final class ClientInfo {

    public static final String NAME = "M1CK3Y Zombies";
    public static final String ID = "m1ckey-zombies";
    public static final String VERSION = "0.1.0-phase1";
    public static final String MINECRAFT_VERSION = "1.8.9";
    public static final String DEVELOPER = "M1CK3Y";

    private ClientInfo() {
    }
}
