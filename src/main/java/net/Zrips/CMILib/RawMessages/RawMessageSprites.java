package net.Zrips.CMILib.RawMessages;

import net.Zrips.CMILib.Version.Version;

/**
 * Version safe [sprite:name] variable support for raw messages. Only Paper
 * 1.21.9+ servers with the Adventure backend can show sprites, on anything else
 * variables are left as plain text.
 */
public final class RawMessageSprites {

    public static final String VARIABLE_PREFIX = "[sprite:";

    private static Boolean supported = null;

    private RawMessageSprites() {
    }

    public static boolean isSupported() {
        if (supported == null) {
            boolean result = false;
            if (RawMessage.supportsAdventureComponents() && Version.isCurrentEqualOrHigher(Version.v1_21_9)) {
                try {
                    Class.forName("net.kyori.adventure.text.object.ObjectContents");
                    result = true;
                } catch (Throwable e) {
                }
            }
            supported = result;
        }
        return supported;
    }

    public static boolean containsVariable(String text) {
        return text != null && text.contains(VARIABLE_PREFIX);
    }

    static void disable() {
        supported = false;
    }
}
