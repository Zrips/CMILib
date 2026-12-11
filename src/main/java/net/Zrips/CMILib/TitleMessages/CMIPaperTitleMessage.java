package net.Zrips.CMILib.TitleMessages;

import java.time.Duration;

import org.bukkit.entity.Player;

import net.Zrips.CMILib.RawMessages.PaperRawMessage;
import net.Zrips.CMILib.RawMessages.RawMessageParser;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;

public class CMIPaperTitleMessage {

    public static void send(final Player receivingPacket, String title, String subtitle, final int fadeIn, final int keep, final int fadeOut) {

        if (receivingPacket == null)
            return;

        Times times = Times.times(Duration.ofMillis(fadeIn * 50L), Duration.ofMillis(keep * 50L), Duration.ofMillis(fadeOut * 50L));
        receivingPacket
                .showTitle(Title.title(PaperRawMessage.translateRawMessage(RawMessageParser.sanitizeForVisualsOnly(title)), PaperRawMessage.translateRawMessage(RawMessageParser.sanitizeForVisualsOnly(subtitle)), times));
    }

}
