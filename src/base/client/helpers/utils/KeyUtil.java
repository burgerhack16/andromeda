package base.client.helpers.utils;

import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.InputUtil.Key;

public class KeyUtil {
    public KeyUtil() {
    }

    public static String KeyToString(int key, int scancode) {
        return InputUtil.fromKeyCode(key, scancode).getTranslationKey().replaceFirst("^key.keyboard.", "");
    }

    public static String KeyToString(int key) {
        return InputUtil.fromKeyCode(key, key).getTranslationKey().replaceFirst("^key.keyboard.", "");
    }

    public static Key StringToKey(String key) {
        return key.startsWith("key.keyboard.") ? InputUtil.fromTranslationKey(key) : InputUtil.fromTranslationKey("key.keyboard." + key.toLowerCase());
    }
}
