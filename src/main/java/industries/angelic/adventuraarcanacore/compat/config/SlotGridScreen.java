package industries.angelic.adventuraarcanacore.compat.config;

import java.util.function.IntConsumer;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import org.lwjgl.input.Keyboard;

import carbonconfiglib.gui.base.screen.LayeredScreen;

final class SlotGridScreen extends GuiScreen {

    private static final int PITCH = 24;
    private final String title;
    private final SlotGrid grid;
    private final int selected;
    private final IntConsumer choose;

    SlotGridScreen(String title, SlotGrid grid, int selected, IntConsumer choose) {
        this.title = title;
        this.grid = grid;
        this.selected = selected;
        this.choose = choose;
    }

    static String name(int cell) {
        return I18n.format("adventuraarcanacore.slot.position." + cell);
    }

    @Override
    public void initGui() {
        int span = PITCH * grid.side;
        int left = (width - span) / 2 + 2;
        int top = (height - span) / 2 - 10;
        for (int cell = 0; cell < grid.side * grid.side; cell++) {
            buttonList.add(
                new GuiButton(
                    cell,
                    left + PITCH * (cell % grid.side),
                    top + PITCH * (cell / grid.side),
                    20,
                    20,
                    Integer.toString(grid.value(cell))));
        }
        buttonList.add(new GuiButton(-1, width / 2 - 46, (height + span) / 2 + 8, 92, 20, I18n.format("gui.cancel")));
    }

    @Override
    public void drawScreen(int mx, int my, float partial) {
        drawRect(0, 0, width, height, 0xA0000000);
        int half = PITCH * grid.side / 2;
        int cx = width / 2, cy = height / 2;
        int radius = Math.min(cx - 4, Math.max(62, fontRendererObj.getStringWidth(title) / 2 + 12));
        drawRect(cx - radius - 1, cy - half - 34, cx + radius + 1, cy + half + 38, 0xFF000000);
        drawRect(cx - radius, cy - half - 33, cx + radius, cy + half + 37, 0xFFAAAAAA);
        drawRect(cx - radius + 1, cy - half - 32, cx + radius - 1, cy + half + 36, 0xFF181818);
        drawCenteredString(
            fontRendererObj,
            fontRendererObj.trimStringToWidth(title, radius * 2 - 10),
            cx,
            cy - half - 25,
            0xFFFFFF);

        int focus = selected;
        for (Object item : buttonList) {
            GuiButton b = (GuiButton) item;
            if (b.id < 0) continue;
            int x = b.xPosition, y = b.yPosition;
            boolean over = b.mousePressed(mc, mx, my);
            if (over) focus = b.id;
            if (selected == b.id || over)
                drawRect(x - 1, y - 1, x + 21, y + 21, selected == b.id ? 0xFFFFAA00 : 0xFFFFFFFF);
        }
        super.drawScreen(mx, my, partial);
        if (focus >= 0) drawCenteredString(fontRendererObj, name(focus), cx, cy + half - 6, 0xFFFFFF);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id >= 0) choose.accept(button.id);
        LayeredScreen.popGuiLayer();
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) LayeredScreen.popGuiLayer();
    }
}
