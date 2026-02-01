package angst.angstapi.utils;

import net.minecraft.text.Text;
import net.minecraft.text.MutableText;

import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

public class MessageUtils {
    
    public static Text format(String message, Object... args) {
        return Text.of(String.format(message, args));
    }
    
    public static Text colored(String message, Formatting color) {
        return Text.literal(message).formatted(color);
    }
    
    public static Text colored(String message, int rgb) {
        return Text.literal(message).styled(style -> style.withColor(TextColor.fromRgb(rgb)));
    }
    
    public static Text bold(String message) {
        return Text.literal(message).formatted(Formatting.BOLD);
    }
    
    public static Text italic(String message) {
        return Text.literal(message).formatted(Formatting.ITALIC);
    }
    
    public static Text underline(String message) {
        return Text.literal(message).formatted(Formatting.UNDERLINE);
    }
    
    public static Text strikethrough(String message) {
        return Text.literal(message).formatted(Formatting.STRIKETHROUGH);
    }
    
    public static Text obfuscated(String message) {
        return Text.literal(message).formatted(Formatting.OBFUSCATED);
    }
    
    public static MutableText join(Text... texts) {
        MutableText result = Text.empty();
        for (Text text : texts) {
            result.append(text);
        }
        return result;
    }
    
    public static String formatCoins(long amount) {
        if (amount >= 1000000) {
            return String.format("%.1fm", amount / 1000000.0);
        } else if (amount >= 1000) {
            return String.format("%.1fk", amount / 1000.0);
        }
        return String.valueOf(amount);
    }
    
    public static String formatPoints(long amount) {
        return String.format("%,d", amount);
    }
    
    public static Text createActionBar(String message) {
        return Text.literal(message);
    }
    
    public static Text createTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        MutableText result = Text.empty();
        result.append(Text.literal(title));
        result.append(Text.literal("\n"));
        result.append(Text.literal(subtitle));
        return result;
    }
}
