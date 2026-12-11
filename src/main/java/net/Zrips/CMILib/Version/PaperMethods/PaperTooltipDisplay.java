package net.Zrips.CMILib.Version.PaperMethods;

import org.bukkit.inventory.ItemStack;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.TooltipDisplay;

/**
 * Paper 26.4+ only. Do not reference this class directly, use
 * {@link net.Zrips.CMILib.Items.CMITooltip} which guards against older versions
 * so this class never gets loaded where its API is missing.
 */
public final class PaperTooltipDisplay {

    private PaperTooltipDisplay() {
    }

    public static void setSplitLines(ItemStack item, boolean splitLines) {
        TooltipDisplay current = item.getData(DataComponentTypes.TOOLTIP_DISPLAY);

        if (current == null && !splitLines)
            return;

        if (current != null && current.splitLines() == splitLines)
            return;

        TooltipDisplay.Builder builder = TooltipDisplay.tooltipDisplay().splitLines(splitLines);

        // Component is replaced as a whole, keep existing values
        if (current != null) {
            builder.hideTooltip(current.hideTooltip());
            builder.hiddenComponents(current.hiddenComponents());
        }

        item.setData(DataComponentTypes.TOOLTIP_DISPLAY, builder.build());
    }

    public static boolean isSplitLines(ItemStack item) {
        TooltipDisplay current = item.getData(DataComponentTypes.TOOLTIP_DISPLAY);
        return current != null && current.splitLines();
    }
}
