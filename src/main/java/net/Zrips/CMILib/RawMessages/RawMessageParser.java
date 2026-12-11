package net.Zrips.CMILib.RawMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.Zrips.CMILib.CMILib;
import net.Zrips.CMILib.Colors.CMIChatColor;
import net.Zrips.CMILib.Items.CMIItemStack;
import net.Zrips.CMILib.Shadow.ShadowCommand;
import net.Zrips.CMILib.Shadow.ShadowCommandType;
import net.Zrips.CMILib.commands.CommandsHandler;

public class RawMessageParser {

    public static RawMessage translateRawMessage(CommandSender sender, String textLine) {
        return translateRawMessage(sender, textLine, false);
    }

    public static RawMessage translateTextOnlyRawMessage(String textLine) {

        textLine = RawMessage.supportsAdventureComponents() ? textLine : textLine.replace("\n", "\\n");

        List<String> split = new ArrayList<String>();
        if (textLine.contains("<Next>"))
            split.addAll(Arrays.asList(textLine.split("<Next>")));
        else
            split.add(textLine);

        RawMessage rm = new RawMessage();

        ArrayList<String> temp = new ArrayList<String>(split);
        split.clear();
        for (String one : temp) {
            if (one.split("<T>").length > 2) {
                for (String spone : one.split("<T>")) {
                    if (spone == null || spone.isEmpty())
                        continue;
                    split.add("<T>" + spone);
                }
            } else
                split.add(one);
        }

        for (String message : split) {
            processText(rm, message);
            processHover(rm, message);
        }

        return rm;
    }

    public static RawMessage translateRawMessage(CommandSender sender, String textLine, boolean book) {

        RawMessage rm = new RawMessage();
        if (textLine == null)
            return rm;
        
        textLine = RawMessage.supportsAdventureComponents() ? textLine : textLine.replace("\n", "\\n");

        List<String> split = new ArrayList<String>();
        if (textLine.contains("<Next>"))
            split.addAll(Arrays.asList(textLine.split("<Next>")));
        else
            split.add(textLine);

        ArrayList<String> temp = new ArrayList<String>(split);
        split.clear();
        for (String one : temp) {
            if (one.split("<T>").length > 2) {
                for (String spone : one.split("<T>")) {
                    if (spone == null || spone.isEmpty())
                        continue;
                    split.add("<T>" + spone);
                }
            } else
                split.add(one);
        }


        // [sprite:name] variables in text and hover, Paper 1.21.9+ only. Left as plain
        // text elsewhere
        if (RawMessageSprites.containsVariable(textLine) && RawMessageSprites.isSupported())
            rm.setSprites(true);

        for (String message : split) {

            processText(rm, message);
            processHover(rm, message);
            processCommand(rm, message);

            if (message.contains("<ITEM>")) {
                String st = RawMessage.extractTag(message, "ITEM");
                CMIItemStack stack = null;
                if (st.equalsIgnoreCase("%itemInHand%")) {
                    if (sender instanceof Player)
                        stack = new CMIItemStack(CMIItemStack.getItemInMainHand((Player) sender));
                } else if (st.equalsIgnoreCase("%itemInOffHand%")) {
                    if (sender instanceof Player)
                        stack = new CMIItemStack(CMIItemStack.getItemInOffHand((Player) sender));
                } else
                    stack = CMILib.getInstance().getItemManager().getItem(st);

                if (stack != null)
                    rm.addItem(stack.getItemStack());
            }

            if (message.contains("<URL>")) {
                rm.addUrl(RawMessage.extractTag(message, "URL"));
            }

            String command = null;

            if (sender instanceof Player) {
                Player player = (Player) sender;

                if (message.contains("<CC>")) {
                    String consoleCommand = RawMessage.extractTag(message, "CC");
                    String id = ShadowCommand.addShadowCmd(player, consoleCommand, false, ShadowCommandType.Console);
                    command = CommandsHandler.getLabel() + " shadowcmd " + id + " (" + consoleCommand + ")";
                    if (book)
                        command = consoleCommand;
                }
                if (message.contains("<CCI>")) {
                    String consoleCommand = RawMessage.extractTag(message, "CCI");
                    String id = ShadowCommand.addShadowCmd(player, consoleCommand, true, ShadowCommandType.Console);
                    command = CommandsHandler.getLabel() + " shadowcmd " + id + " (" + consoleCommand + ")";
                    if (book)
                        command = consoleCommand;
                }
            }

            if (message.contains("<SC>")) {
                rm.addSuggestion(RawMessage.extractTag(message, "SC"));
            }

            if (message.contains("<SI>")) {
                rm.addInsertion(RawMessage.extractTag(message, "SI"));
            }

            rm.addCommand(command);
        }

        return rm;
    }

    private static void processHover(RawMessage rm, String message) {
        if (!message.contains("<H>"))
            return;

        rm.addHover(RawMessage.extractTag(message, "H"));
    }

    private static void processCommand(RawMessage rm, String message) {
        if (!message.contains("<C>"))
            return;

        rm.addCommand(RawMessage.extractTag(message, "C"));
    }

    private static void processText(RawMessage rm, String message) {
        if (!message.contains("<T>"))
            return;

        String text = RawMessage.extractTag(message, "T");

        Matcher match = RawMessage.patern.matcher(text);

        if (match.find()) {
            String url = match.group();

            String potentialName = url.substring(url.lastIndexOf('.') + 1);

            Player player = potentialName.isEmpty() ? null : Bukkit.getPlayerExact("." + potentialName);

            // Bedrock users have a dot in their name, so we need to check if the player is
            // online first before we assume it's a url
            if (player != null) {
                rm.addText(text);
            } else {

                String[] sp = text.split(url);
                if (sp.length > 0) {
                    if (sp[0].endsWith("&")) {
                        rm.addText(CMIChatColor.translate(sp[0]) + url.substring(0, 1));
                        url = url.substring(1);
                    } else {
                        String t = CMIChatColor.translate(sp[0]);
                        if (!t.equals(url))
                            rm.addText(t);
                    }
                }

                rm.addText(url);
                rm.addUrl(url);
                if (sp.length > 1) {
                    rm.addText(sp[1]);
                }
            }
        } else {
            rm.addText(text);
        }
    }

    private static final String[][] VISUAL_ONLY_TAGS = {
            { "<H>", "</H>" },
            { "<C>", "</C>" },
            { "<CC>", "</CC>" },
            { "<CCI>", "</CCI>" } };

    /**
     * Removes hover and command blocks (&lt;H&gt;, &lt;C&gt;, &lt;CC&gt;, &lt;CCI&gt; with their content) so
     * only the visible part of a raw message is left. A block without a closing tag is removed to
     * the end of the text, a closing tag without an opening one is dropped.
     */
    public static String sanitizeForVisualsOnly(String text) {

        if (text == null)
            return null;

        int lt = text.indexOf('<');
        if (lt < 0)
            return text;

        int len = text.length();
        StringBuilder sb = null;
        int copyFrom = 0;
        int i = lt;

        while (i >= 0 && i < len) {
            int skipTo = -1;

            for (String[] tag : VISUAL_ONLY_TAGS) {
                if (text.startsWith(tag[0], i)) {
                    int close = text.indexOf(tag[1], i + tag[0].length());
                    skipTo = close < 0 ? len : close + tag[1].length();
                    break;
                }
                if (text.startsWith(tag[1], i)) {
                    skipTo = i + tag[1].length();
                    break;
                }
            }

            if (skipTo < 0) {
                i = text.indexOf('<', i + 1);
                continue;
            }

            if (sb == null)
                sb = new StringBuilder(len);
            sb.append(text, copyFrom, i);
            copyFrom = skipTo;
            i = skipTo < len ? text.indexOf('<', skipTo) : -1;
        }

        if (sb == null)
            return text;

        sb.append(text, copyFrom, len);
        return sb.toString();
    }
}
