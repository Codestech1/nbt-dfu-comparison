package net.hypejet.nbt.dfu.comparison.test;

import com.mojang.serialization.Codec;
import net.hypejet.nbt.dfu.comparison.test.adapter.NBTAdapter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.EndBinaryTag;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.nbt.NBTDataComponentValue;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.event.HoverEvent.showEntity;
import static net.kyori.adventure.text.event.HoverEvent.showItem;
import static net.kyori.adventure.text.event.HoverEvent.showText;
import static net.kyori.adventure.text.format.Style.style;

final class HoverEventTest {
    @Test
    public void testSimpleShowText() {
        String text = "This is a test!";
        TestUtil.test(
                Style.EMPTY.withHoverEvent(new HoverEvent.ShowText(Component.literal(text))),
                style().hoverEvent(showText(text(text))).build()
        );
    }

    @Test
    public void testShowTextWithColorAndBold() {
        String text = "A test... A what?";
        TestUtil.test(
                Style.EMPTY.withHoverEvent(new HoverEvent.ShowText(
                        Component.literal(text).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                )),
                style().hoverEvent(showText(text(text, NamedTextColor.DARK_RED, TextDecoration.BOLD))).build()
        );
    }

    @Test
    public void testShowItemWithoutComponents() {
        int count = 30;
        TestUtil.test(
                Style.EMPTY.withHoverEvent(new HoverEvent.ShowItem(new ItemStack(Items.DIAMOND_SWORD, count))),
                style().hoverEvent(showItem(Key.key("diamond_sword"), count)).build()
        );
    }

    @Test
    public void testShowItemWithComponentsAndCountOfOne() {
        int count = 1;

        ItemStack cobweb = new ItemStack(Items.COBWEB, count);
        cobweb.set(DataComponents.DAMAGE, 23);
        cobweb.set(DataComponents.ITEM_NAME, Component.literal("Cobweb"));

        cobweb.set(
                DataComponents.LORE,
                new ItemLore(List.of(
                        Component.literal("A lore of a cobweb item").withStyle(ChatFormatting.BOLD),
                        Component.literal("QWERTY").setStyle(
                                Style.EMPTY
                                        .withItalic(false)
                                        .withColor(ChatFormatting.AQUA)
                        )
                ))
        );

        Map<Key, NBTDataComponentValue> components = new HashMap<>();
        cobweb.getComponentsPatch().entrySet().forEach(entry -> {
            DataComponentType<?> type = entry.getKey();
            Optional<?> value = entry.getValue();

            Codec codec = type.codec(); // We cannot associate type and value, therefore we skip the generic type
            if (codec == null) return; // Transient

            ResourceLocation location = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
            if (location == null) {
                throw new NullPointerException("The data component type has no bound key");
            }

            BinaryTag valueTag;
            if (value.isPresent()) {
                Tag tag = (Tag) codec.encodeStart(NbtOps.INSTANCE, value.get()).getOrThrow();
                valueTag = NBTAdapter.convert(tag);
            } else {
                valueTag = EndBinaryTag.endBinaryTag(); // Removed
            }

            components.put(Key.key(location.toString()), NBTDataComponentValue.nbtDataComponentValue(valueTag));
        });

        TestUtil.test(
                Style.EMPTY.withHoverEvent(new HoverEvent.ShowItem(cobweb)),
                style().hoverEvent(showItem(Key.key("cobweb"), count, components)).build()
        );
    }

    @Test
    public void testShowEntityWithoutName() {
        UUID uuid = UUID.randomUUID();
        TestUtil.test(
                Style.EMPTY.withHoverEvent(new HoverEvent.ShowEntity(
                        new HoverEvent.EntityTooltipInfo(EntityType.BLAZE, uuid, Optional.empty())
                )),
                style().hoverEvent(showEntity(Key.key("blaze"), uuid)).build()
        );
    }

    @Test
    public void testShowEntityWithName() {
        UUID uuid = UUID.randomUUID();
        TestUtil.test(
                Style.EMPTY.withHoverEvent(new HoverEvent.ShowEntity(
                        new HoverEvent.EntityTooltipInfo(
                                EntityType.CHICKEN, uuid,
                                Component.empty()
                                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                                        .append(Component.literal("| ").withStyle(ChatFormatting.OBFUSCATED))
                                        .append(Component.literal("Chicken Jockey"))
                                        .append(Component.literal(" |").withStyle(ChatFormatting.OBFUSCATED))
                        )
                )),
                style().hoverEvent(showEntity(
                        Key.key("chicken"), uuid,
                        text().color(NamedTextColor.GOLD)
                                .decorate(TextDecoration.BOLD)
                                .append(text().content("| ").decorate(TextDecoration.OBFUSCATED))
                                .append(text("Chicken Jockey"))
                                .append(text().content(" |").decorate(TextDecoration.OBFUSCATED))
                                .build()
                )).build()
        );
    }
}