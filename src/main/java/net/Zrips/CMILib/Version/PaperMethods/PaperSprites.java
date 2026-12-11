package net.Zrips.CMILib.Version.PaperMethods;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.Zrips.CMILib.Entities.CMIEntityType;
import net.Zrips.CMILib.Items.CMIMaterial;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;

/**
 * Paper 1.21.9+ only (Adventure object components). Do not reference this
 * class directly, use {@link net.Zrips.CMILib.RawMessages.RawMessageSprites}
 * which guards against older versions so this class never gets loaded where
 * its API is missing.
 * <p>
 * Replaces [sprite:name], [sprite:atlas:name] variables inside text
 * components with sprite object components. Examples:
 * [sprite:diamond_sword], [sprite:block/stone],
 * [sprite:minecraft:items:item/apple], [sprite:minecraft:paintings:kebab]
 */
public final class PaperSprites {

    private static final Pattern PATTERN = Pattern.compile("\\[sprite:(?:([A-Za-z0-9_:]+)[:])?([A-Za-z0-9\\/_]+)\\]");

    private PaperSprites() {
    }

    public static Component replace(Component component) {

        if (!component.children().isEmpty()) {
            List<Component> children = new ArrayList<>(component.children().size());
            for (Component child : component.children()) {
                children.add(replace(child));
            }
            component = component.children(children);
        }

        if (!(component instanceof TextComponent))
            return component;

        TextComponent text = (TextComponent) component;
        String content = text.content();

        if (!content.contains("[sprite:"))
            return component;

        Matcher matcher = PATTERN.matcher(content);

        if (!matcher.find())
            return component;

        matcher.reset();

        Style style = text.style();
        List<Component> parts = new ArrayList<>();
        int last = 0;

        while (matcher.find()) {
            if (matcher.start() > last)
                parts.add(Component.text(content.substring(last, matcher.start())));

            Component sprite = null;
            try {
                sprite = createSprite(matcher.group(1), matcher.group(2));
            } catch (Throwable e) {
                // Invalid key or similar, keep original text
            }

            parts.add(sprite != null ? sprite : Component.text(matcher.group()));

            last = matcher.end();
        }

        if (last < content.length())
            parts.add(Component.text(content.substring(last)));

        // Keep any children original text component had
        parts.addAll(text.children());

        // Children inherit style, including hover and click events
        return Component.text().style(style).append(parts).build();
    }

    public static Component createSprite(String atlasName, String spriteName) {
        if (spriteName == null)
            return null;

        spriteName = spriteName.toLowerCase(Locale.ROOT);

        if (atlasName != null)
            return Component.object(ObjectContents.sprite(Key.key(atlasName.toLowerCase(Locale.ROOT)), Key.key(spriteName)));

        String original = spriteName;

        if (spriteName.startsWith("block/"))
            spriteName = spriteName.substring("block/".length());
        else if (spriteName.startsWith("item/"))
            spriteName = spriteName.substring("item/".length());

        CMIMaterial mat = CMIMaterial.get(spriteName);

        if (mat == null || mat.isNone())
            return Component.object(ObjectContents.sprite(Key.key(original)));

        return createSprite(mat);
    }

    public static Component createSprite(CMIMaterial material) {

        if (material == null || material.getMaterial() == null)
            return null;

        if (material.isMonsterHead()) {

            String name = material.toString().replace("_HEAD", "");

            if (name.equals("DRAGON"))
                name = "ender_dragon";

            CMIEntityType entityType = CMIEntityType.get(name);

            if (entityType == null || entityType.getHeadTextures().isEmpty())
                return null;

            PlayerHeadObjectContents head = ObjectContents.playerHead()
                .id(UUID.randomUUID())
                .name("Monster")
                .profileProperty(PlayerHeadObjectContents.property("textures", entityType.getHeadTextures().get(0), null))
                .hat(true)
                .build();

            return Component.object(head).style(Style.style(NamedTextColor.WHITE));
        }

        String key = material.getMaterial().getKey().getKey();

        if (material.isFence()) {
            key = "bamboo_fence";
        } else if (material.isGate()) {
            key = "bamboo_fence_gate";
        } else {
            switch (material) {
            case CROSSBOW:
                key += "_standby";
                break;
            case TIPPED_ARROW:
                key += "_base";
                break;
            default:
                break;
            }
        }

        if (material.getMaterial().isBlock())
            return Component.object(ObjectContents.sprite(Key.key("block/" + key)));

        if (material.getMaterial().isItem())
            return Component.object(ObjectContents.sprite(Key.key("minecraft:items"), Key.key("item/" + key)));

        return null;
    }
}
