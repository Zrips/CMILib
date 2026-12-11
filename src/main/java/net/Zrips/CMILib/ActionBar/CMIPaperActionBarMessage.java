package net.Zrips.CMILib.ActionBar;

import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.entity.Player;

import net.Zrips.CMILib.CMILib;
import net.Zrips.CMILib.Container.CMINumber;
import net.Zrips.CMILib.RawMessages.PaperRawMessage;
import net.Zrips.CMILib.RawMessages.RawMessage;
import net.Zrips.CMILib.RawMessages.RawMessageParser;
import net.Zrips.CMILib.Version.Schedulers.CMIScheduler;
import net.Zrips.CMILib.Version.Schedulers.CMITask;
import net.kyori.adventure.text.Component;

public class CMIPaperActionBarMessage {

    private static ConcurrentHashMap<UUID, RepeatingPaperActionBar> actionbarMap = new ConcurrentHashMap<UUID, RepeatingPaperActionBar>();
    private static CMITask timer = null;

    public static synchronized void send(List<Player> receivingPacket, String msg, int keepFor) {

        if (receivingPacket == null)
            return;

        if (msg == null)
            return;

        keepFor--;
        keepFor = CMINumber.clamp(keepFor, 0, 60 * 60);
        try {
            Component component = PaperRawMessage.translateRawMessage(RawMessageParser.sanitizeForVisualsOnly(msg));

            if (keepFor < 1) {
                for (Player player : receivingPacket) {
                    if (player == null)
                        continue;

                    actionbarMap.remove(player.getUniqueId());

                    player.sendActionBar(component);
                }
                return;
            }

            long until = System.currentTimeMillis() + (keepFor * 1000L);

            for (Player player : receivingPacket) {
                if (player == null)
                    continue;

                RepeatingPaperActionBar data = actionbarMap.computeIfAbsent(player.getUniqueId(), k -> new RepeatingPaperActionBar(player));
                data.setUntil(until);
                data.setComponent(component);

                player.sendActionBar(component);
            }

            runTimer();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static void runTimer() {

        if (timer != null)
            return;

        if (actionbarMap.isEmpty())
            return;

        timer = CMIScheduler.runTimerAsync(CMILib.getInstance(), () -> {

            Iterator<Entry<UUID, RepeatingPaperActionBar>> iter = actionbarMap.entrySet().iterator();
            while (iter.hasNext()) {

                RepeatingPaperActionBar data = iter.next().getValue();

                if (data.getUntil() < System.currentTimeMillis() || data.getPlayer() == null || !data.getPlayer().isOnline()) {
                    iter.remove();
                    continue;
                }

                try {
                    data.getPlayer().sendActionBar(data.getComponent());
                } catch (Throwable e) {
                    e.printStackTrace();
                }
            }

            if (!actionbarMap.isEmpty())
                return;

            if (timer != null)
                timer.cancel();
            timer = null;
        }, 0L, 20L);
    }


    private static class RepeatingPaperActionBar {

        private final Player player;
        private volatile Component component;
        private volatile long until = 0L;

        RepeatingPaperActionBar(Player player) {
            this.player = player;
        }

        Player getPlayer() {
            return player;
        }

        Component getComponent() {
            return component;
        }

        void setComponent(Component component) {
            this.component = component;
        }

        long getUntil() {
            return until;
        }

        void setUntil(long until) {
            this.until = until;
        }
    }
}
