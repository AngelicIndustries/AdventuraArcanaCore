package industries.angelic.adventuraarcanacore.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.InventoryEffectRenderer;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.mixins.early.minecraft.AccessorChatLines;
import industries.angelic.adventuraarcanacore.mixins.early.minecraft.AccessorInventoryBounds;

/** A narrow view of recent messages. The main chat keeps its own wrapping, history and scroll position. */
public final class InventoryChat extends GuiNewChat {

    private final boolean faces = Loader.isModLoaded("tabfaces");
    private final List<ChatLine> recent = new ArrayList<>();
    private int width;
    private int rows;
    private float scale;

    public InventoryChat(Minecraft mc) {
        super(mc);
    }

    @Override
    public int func_146228_f() {
        return width;
    }

    public static int rightEdge(int screenWidth, int guiLeft) {
        // Leave four pixels before either the container or the first heart.
        return Math.max(0, Math.min(guiLeft, screenWidth / 2 - 91) - 4);
    }

    static int textWidth(int right, float scale, boolean faces) {
        // Two pixels of origin, four of background padding, and the face TabFaces adds at draw time.
        return right - 6 - (faces ? (int) Math.ceil(11 * scale) : 0);
    }

    static int availableRows(int height, int guiTop, int effects, float scale, int limit) {
        if (effects == 0) return limit;
        // InventoryEffectRenderer reduces spacing beyond five cards. Chat ends 28 pixels above the bottom.
        int bottom = guiTop + 32 + Math.min(4, effects - 1) * 33;
        return Math.min(limit, Math.max(1, (int) ((height - 28 - bottom) / (9 * scale))));
    }

    static int rowsBelowCards(Minecraft mc, GuiContainer screen, float scale, int limit) {
        if (!(screen instanceof InventoryEffectRenderer)) return limit;
        return availableRows(
            screen.height,
            ((AccessorInventoryBounds) screen).aac$top(),
            mc.thePlayer.getActivePotionEffects()
                .size(),
            scale,
            limit);
    }

    public void drawBeside(Minecraft mc, GuiContainer screen, List<ChatLine> history, int right, int ticks) {
        float chatScale = func_146244_h();
        int wrap = textWidth(right, chatScale, faces);
        // The vanilla splitter needs enough room to consume at least one character on every pass.
        if (chatScale <= 0 || wrap < 40 * chatScale) return;
        int limit = rowsBelowCards(mc, screen, chatScale, func_146232_i());
        List<ChatLine> messages = history.subList(0, Math.min(history.size(), limit));
        if (width != wrap || scale != chatScale || rows != limit || !recent.equals(messages)) {
            width = wrap;
            rows = limit;
            scale = chatScale;
            recent.clear();
            recent.addAll(messages);
            reflow();
        }
        drawChat(ticks);
    }

    private void reflow() {
        AccessorChatLines chat = (AccessorChatLines) (Object) this;
        List<ChatLine> lines = chat.aac$displayLines();
        List<ChatLine> visible = new ArrayList<>();
        for (ChatLine message : recent) {
            lines.clear();
            // Use Minecraft's refresh path so formatting and emoji hooks run without logging the message again.
            chat.aac$wrapMessage(message.func_151461_a(), 0, message.getUpdatedCounter(), true);
            if (visible.size() + lines.size() > rows) {
                // Lines are newest first. If only part of the latest message fits, keep the sender.
                if (visible.isEmpty()) {
                    visible.addAll(lines.subList(lines.size() - rows, lines.size()));
                    // Only the freshly wrapped display component gets a continuation marker.
                    visible.get(0)
                        .func_151461_a()
                        .appendText("...");
                }
                break;
            }
            visible.addAll(lines);
            if (visible.size() == rows) break;
        }
        lines.clear();
        lines.addAll(visible);
    }
}
