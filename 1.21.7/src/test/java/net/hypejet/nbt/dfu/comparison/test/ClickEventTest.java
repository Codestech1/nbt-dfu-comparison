package net.hypejet.nbt.dfu.comparison.test;

import net.hypejet.nbt.dfu.comparison.test.adapter.NBTAdapter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.BinaryTag;
import net.kyori.adventure.nbt.IntBinaryTag;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.util.Optional;

import static net.hypejet.nbt.dfu.comparison.test.TestUtil.TAG_STRING_CODEC;
import static net.kyori.adventure.text.event.ClickEvent.changePage;
import static net.kyori.adventure.text.event.ClickEvent.copyToClipboard;
import static net.kyori.adventure.text.event.ClickEvent.custom;
import static net.kyori.adventure.text.event.ClickEvent.openUrl;
import static net.kyori.adventure.text.event.ClickEvent.runCommand;
import static net.kyori.adventure.text.event.ClickEvent.suggestCommand;
import static net.kyori.adventure.text.format.Style.style;

final class ClickEventTest {
    @Test
    public void testOpenUrl() {
        String url = "https://github.com/";
        TestUtil.test(
                Style.EMPTY.withClickEvent(new ClickEvent.OpenUrl(URI.create(url))),
                style().clickEvent(openUrl(url)).build()
        );
    }

    @Test
    public void testRunCommand() {
        String command = "/say Hello, world!";
        TestUtil.test(
                Style.EMPTY.withClickEvent(new ClickEvent.RunCommand(command)),
                style().clickEvent(runCommand(command)).build()
        );
    }

    @Test
    public void testSuggestCommand() {
        String command = "/?";
        TestUtil.test(
                Style.EMPTY.withClickEvent(new ClickEvent.SuggestCommand(command)),
                style().clickEvent(suggestCommand(command)).build()
        );
    }

    // The show dialog action is not implemented as adventure does not support it yet

    @Test
    public void testChangePage() {
        int page = 56;
        TestUtil.test(
                Style.EMPTY.withClickEvent(new ClickEvent.ChangePage(page)),
                style().clickEvent(changePage(page)).build()
        );
    }

    @Test
    public void testCopyToClipboard() {
        String contents = "I love JUnit tests!";
        TestUtil.test(
                Style.EMPTY.withClickEvent(new ClickEvent.CopyToClipboard(contents)),
                style().clickEvent(copyToClipboard(contents)).build()
        );
    }

    @Test
    public void testCustom() throws IOException {
        String id = "some:click-event/custom";
        BinaryTag payload = IntBinaryTag.intBinaryTag(234);

        TestUtil.test(
                Style.EMPTY.withClickEvent(new ClickEvent.Custom(
                        ResourceLocation.parse(id),
                        Optional.of(NBTAdapter.convert(payload))
                )),
                style().clickEvent(custom(Key.key(id), BinaryTagHolder.encode(payload, TAG_STRING_CODEC))).build()
        );
    }

    // Adventure does not support custom click event with null payload, so a test for it is not implemented
}