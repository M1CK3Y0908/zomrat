package arcadium.clientother.module.modules;

import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;

import java.util.Arrays;
import java.util.List;

public class ChatBypass extends Module {

    public final BooleanProperty filterKnownWords = new BooleanProperty("Only Known Words", true);

    private final List<String> filteredWords = Arrays.asList(
            // blocked words
            "kill", "retard", "anal", "beaner", "bestiality", "blowjob", "cameltoe", "chink", "clit", "cock", "coon", "cunnilingus", "cunt", "dick", "dildo", "dilf", "dyke", "ejaculate", "ejaculati",
            "fag", "foreskin", "gilf", "hentai", "jerkoff", "jizz", "kike", "kill yourself", "kill urself", "kys", "loli", "masturbate", "masturbati", "milf", "nazi", "nigga", "nigger",
            "orgy", "pedo", "penis", "porn", "pussy", "rape", "raping", "redtube", "retard", "schlong", "shemale", "sex", "swastika", "tits", "titties", "trannie", "tranny", "vagina", "whore", "xhamster",
            "xvideos", "end",
            // censored words
            "arse", "ass", "bastard", "bitch", "boob", "douche", "fuck", "hitler", "shit", "twat", "wank", "hack", "cheater", "ez", "trash", "noob", "hacks", "cheating"
    );

    private final List<String> allowedCommands = Arrays.asList(
            "ac", "achat", "pc", "pchat", "gc", "gchat", "shout", "msg", "message", "r", "reply", "t", "tell", "w", "whisper"
    );

    private final String replace_a = "\u00E1";
    private final String replace_e = "\u00E9";
    private final String replace_i = "\u00A1";
    private final String replace_o = "\u00F3";
    private final String replace_u = "\u00FA";
    private final String replace_y = "\u00FF";
    private final String replace_A = "\u00C1";
    private final String replace_E = "\u00C9";
    private final String replace_I = "\u00A1";
    private final String replace_O = "\u00D3";
    private final String replace_U = "\u00DA";
    private final String replace_Y = "\u00FF";

    public ChatBypass() {
        super("ChatBypass", false);
    }

    public String processMessage(String msg) {
        if (!this.isEnabled() || msg == null || msg.isEmpty()) {
            return msg;
        }

        String[] split = splitCommand(msg);
        if (split == null || split[1] == null || split[1].isEmpty()) {
            return msg;
        }

        String text = split[1];

        if (filterKnownWords.getValue()) {
            StringBuilder newMsg = new StringBuilder();
            String[] words = text.split(" ");
            for (String word : words) {
                String lowerCaseWord = word.toLowerCase();
                boolean matchedAny = false;
                for (String filteredWord : filteredWords) {
                    int index = lowerCaseWord.indexOf(filteredWord.toLowerCase());
                    if (index != -1) {
                        String matched = word.substring(index, index + filteredWord.length());
                        String replaced = doReplace(matched);
                        word = word.substring(0, index) + replaced + word.substring(index + filteredWord.length());
                        matchedAny = true;
                    }
                }
                newMsg.append(word).append(" ");
            }
            text = newMsg.toString().trim();
        } else {
            text = doReplace(text);
        }

        if (split[0] != null) {
            return split[0] + " " + text;
        }
        return text;
    }

    private String[] splitCommand(String msg) {
        if (msg.startsWith("/")) {
            if (!isValidCommand(msg)) {
                return null;
            }
            int spaceIndex = msg.indexOf(" ");
            if (spaceIndex != -1) {
                return new String[]{
                        msg.substring(0, spaceIndex),
                        msg.substring(spaceIndex + 1)
                };
            }
            return null;
        }
        return new String[]{null, msg};
    }

    private String doReplace(String text) {
        return text
                .replace("a", replace_a).replace("e", replace_e).replace("i", replace_i)
                .replace("o", replace_o).replace("u", replace_u).replace("y", replace_y)
                .replace("A", replace_A).replace("E", replace_E).replace("I", replace_I)
                .replace("O", replace_O).replace("U", replace_U).replace("Y", replace_Y);
    }

    private boolean isValidCommand(String msg) {
        for (String cmd : allowedCommands) {
            String c = "/" + cmd + " ";
            if (msg.toLowerCase().startsWith(c)) {
                return true;
            }
        }
        return false;
    }
}
