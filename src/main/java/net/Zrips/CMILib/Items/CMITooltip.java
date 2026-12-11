package net.Zrips.CMILib.Items;

import org.bukkit.inventory.ItemStack;

import net.Zrips.CMILib.Version.Version;
import net.Zrips.CMILib.Version.PaperMethods.PaperTooltipDisplay;

/**
 * Version safe tooltip helpers. Methods do nothing on versions or server
 * software which do not support the given feature.
 */
public final class CMITooltip {

    private static Boolean splitLinesSupported = null;

    private CMITooltip() {
    }

    /**
     * Whether automatic tooltip line splitting can be controlled on this
     * server. Requires Paper 26.4+
     */
    public static boolean isSplitLinesSupported() {
        if (splitLinesSupported == null)
            splitLinesSupported = Version.isPaperBranch() && Version.isCurrentEqualOrHigher(Version.v26_4_0);
        return splitLinesSupported;
    }

    /**
     * Enables or disables automatic splitting of long tooltip lines. Does
     * nothing on unsupported versions.
     *
     * @return true if the value was applied
     */
    public static boolean setSplitLines(ItemStack item, boolean splitLines) {
        if (item == null || CMIMaterial.isAir(item.getType()) || !isSplitLinesSupported())
            return false;

        try {
            PaperTooltipDisplay.setSplitLines(item, splitLines);
            return true;
        } catch (LinkageError e) {
            // API missing or changed on this build, stop trying
            splitLinesSupported = false;
        }
        return false;
    }

    /**
     * @return true if automatic tooltip line splitting is enabled for this
     *         item, false if it isn't or the version doesn't support it
     */
    public static boolean isSplitLines(ItemStack item) {
        if (item == null || CMIMaterial.isAir(item.getType()) || !isSplitLinesSupported())
            return false;

        try {
            return PaperTooltipDisplay.isSplitLines(item);
        } catch (LinkageError e) {
            splitLinesSupported = false;
        }
        return false;
    }
}
