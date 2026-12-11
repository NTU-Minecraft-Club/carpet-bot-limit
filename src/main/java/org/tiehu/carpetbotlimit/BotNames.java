package org.tiehu.carpetbotlimit;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Naming rules for the fake players a player owns: {@code <n>_<base>}, where
 * {@code n} is 1-99 and {@code base} is the player's name, cut to 13 characters
 * when the name plus the longest prefix ("99_") would pass Minecraft's 16-character limit.
 */
public final class BotNames {
    /** Minecraft's player-name length limit. */
    public static final int MAX_NAME_LENGTH = 16;
    /** Highest possible bot number; its prefix "99_" is the longest one. */
    public static final int MAX_BOT_NUMBER = 99;
    /** Room left for the player's name after the longest prefix. */
    public static final int MAX_BASE_LENGTH = MAX_NAME_LENGTH - (String.valueOf(MAX_BOT_NUMBER).length() + 1);

    // No leading zero: "01_Steve" must not count as a second name for bot 1.
    private static final Pattern BOT_NAME = Pattern.compile("([1-9][0-9]?)_(.+)");

    private BotNames() {
    }

    /** The player's name as it appears after the prefix. */
    public static String baseName(String playerName) {
        return playerName.length() > MAX_BASE_LENGTH
                ? playerName.substring(0, MAX_BASE_LENGTH)
                : playerName;
    }

    /** The exact name of the player's bot number {@code n}. */
    public static String botName(String playerName, int n) {
        return n + "_" + baseName(playerName);
    }

    /**
     * The bot number {@code target} has as one of {@code playerName}'s bots
     * (case-insensitive, like Minecraft's player lookup), or -1 if it is not one.
     */
    public static int ownedBotNumber(String playerName, String target) {
        Matcher m = BOT_NAME.matcher(target);
        if (!m.matches() || !m.group(2).equalsIgnoreCase(baseName(playerName))) return -1;
        return Integer.parseInt(m.group(1));
    }

    /** Whether {@code target} is exactly a name the player may spawn with the given limit. */
    public static boolean isSpawnable(String playerName, String target, int maxBots) {
        int n = ownedBotNumber(playerName, target);
        return n >= 1 && n <= maxBots && target.equals(botName(playerName, n));
    }

    /** Readable list of allowed names for error messages, e.g. "1_Steve, 2_Steve" or "1_Steve ~ 10_Steve". */
    public static String describeAllowed(String playerName, int maxBots) {
        if (maxBots <= 0) return "";
        if (maxBots == 1) return botName(playerName, 1);
        if (maxBots <= 3) {
            StringBuilder sb = new StringBuilder(botName(playerName, 1));
            for (int i = 2; i <= maxBots; i++) sb.append(", ").append(botName(playerName, i));
            return sb.toString();
        }
        return botName(playerName, 1) + " ~ " + botName(playerName, maxBots);
    }
}
