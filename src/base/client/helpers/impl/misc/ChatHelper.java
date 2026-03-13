package base.client.helpers.impl.misc;

import base.client.Client;
import base.client.feature.impl.client.ChatSettings;
import base.client.helpers.Helper;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;

public class ChatHelper implements Helper {
    public static boolean noevent = false;

    public ChatHelper() {
    }

    public static void addChatMessage(String message) {
        mc.inGameHud.getChatHud().addMessage(Text.translatable(generatechatprefix() + message));
    }

    public static String generatechatprefix() {
        Formatting cf = Formatting.RESET;
        String brackets1 = "";
        String brackets2 = "";
        String var3 = ChatSettings.CommandBrackets.getCurrentMode();
        switch (var3) {
            case "[]":
                brackets1 = "[";
                brackets2 = "]";
                break;
            case "<>":
                brackets1 = "<";
                brackets2 = ">";
                break;
            case "{}":
                brackets1 = "{";
                brackets2 = "}";
        }

        var3 = ChatSettings.ClientNameColor.getCurrentMode();
        switch (var3) {
            case "Blue":
                cf = Formatting.BLUE;
                break;
            case "DarkBlue":
                cf = Formatting.DARK_BLUE;
                break;
            case "Red":
                cf = Formatting.RED;
                break;
            case "DarkRed":
                cf = Formatting.DARK_RED;
                break;
            case "Yellow":
                cf = Formatting.YELLOW;
                break;
            case "Green":
                cf = Formatting.GREEN;
                break;
            case "DarkGreen":
                cf = Formatting.DARK_GREEN;
                break;
            case "Gray":
                cf = Formatting.GRAY;
                break;
            case "DarkGray":
                cf = Formatting.DARK_GRAY;
        }

        return "\u00a77" + brackets1 + cf + Client.clientName + Formatting.RESET + "\u00a77" + brackets2 + " " + Formatting.RESET;
    }

    public static String legacySanitize(String input) {
        return input.replaceAll(
            "[^\\p{L}\\p{N}\\p{P}\\p{S}\u203a\u00ab\u00bb\u201e\u201c\u201d\u2018\u2019\u2013\u2014\u00a7\u00a9\u00ae\u00b1\u00b0\u00b5\u00b7\u00d7\u00f7\u2190\u2191\u2192\u2193\u2194\u2195\u21a8\u2202\u2206\u220f\u2211\u221a\u221e\u2248\u2260\u2264\u2265\u2302\u2310\u2320\u2321\u2500\u2502\u250c\u2510\u2514\u2518\u251c\u2524\u252c\u2534\u253c\u2550\u2551\u2552\u2553\u2554\u2555\u2556\u2557\u2558\u2559\u255a\u255b\u255c\u255d\u255e\u255f\u2560\u2561\u2562\u2563\u2564\u2565\u2566\u2567\u2568\u2569\u256a\u256b\u256c\u2580\u2584\u2588\u258c\u2590\u2591\u2592\u2593\u25a0\u25a1\u25aa\u25ab\u25ca\u25cb\u25cf\u263a\u263b\u263c\u2640\u2642\u2660\u2663\u2665\u2666\u266a\u266b ]",
            ""
        );
    }
}
