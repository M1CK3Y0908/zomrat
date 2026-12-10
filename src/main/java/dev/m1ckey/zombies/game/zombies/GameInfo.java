package dev.m1ckey.zombies.game.zombies;

/**
 * Parsed scoreboard state: the fields the client needs from the sidebar.
 *
 * <p>Immutable. Produced by {@link ScoreboardParser} from sidebar text, cached by the live service
 * and published inside {@link ZombiesSnapshot} so rendering never parses text.</p>
 */
public final class GameInfo {

    public static final GameInfo EMPTY = new GameInfo("", "", "", "", "");

    private final String round;
    private final String zombiesLeft;
    private final String difficulty;
    private final String time;
    private final String area;

    public GameInfo(String round, String zombiesLeft, String difficulty, String time, String area) {
        this.round = round == null ? "" : round;
        this.zombiesLeft = zombiesLeft == null ? "" : zombiesLeft;
        this.difficulty = difficulty == null ? "" : difficulty;
        this.time = time == null ? "" : time;
        this.area = area == null ? "" : area;
    }

    /** Raw round text, e.g. {@code "Round 7"} or {@code "回合: 7"}. */
    public String round() {
        return this.round;
    }

    public String zombiesLeft() {
        return this.zombiesLeft;
    }

    public String difficulty() {
        return this.difficulty;
    }

    public String time() {
        return this.time;
    }

    public String area() {
        return this.area;
    }

    public boolean isEmpty() {
        return this.round.isEmpty() && this.zombiesLeft.isEmpty() && this.difficulty.isEmpty()
                && this.time.isEmpty() && this.area.isEmpty();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GameInfo)) {
            return false;
        }
        GameInfo that = (GameInfo) other;
        return this.round.equals(that.round) && this.zombiesLeft.equals(that.zombiesLeft)
                && this.difficulty.equals(that.difficulty) && this.time.equals(that.time)
                && this.area.equals(that.area);
    }

    @Override
    public int hashCode() {
        int result = this.round.hashCode();
        result = 31 * result + this.zombiesLeft.hashCode();
        result = 31 * result + this.difficulty.hashCode();
        result = 31 * result + this.time.hashCode();
        result = 31 * result + this.area.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "GameInfo{round=" + this.round + ", left=" + this.zombiesLeft
                + ", difficulty=" + this.difficulty + ", time=" + this.time + ", area=" + this.area + '}';
    }
}
