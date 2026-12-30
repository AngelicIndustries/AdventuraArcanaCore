package industries.angelic.adventuraarcanacore.compat.config;

import net.minecraft.client.gui.Gui;
import net.minecraft.util.ChatComponentText;

import carbonconfiglib.gui.api.node.IValueNode;
import carbonconfiglib.gui.base.screen.LayeredScreen;
import carbonconfiglib.gui.base.widgets.CarbonButton;
import carbonconfiglib.gui.nodes.base.ValueElement;

public final class SlotGridElement extends ValueElement {

    private final CarbonButton button;
    private final SlotGrid grid;
    private int selected;
    private String label;

    public SlotGridElement(IValueNode node, SlotGrid grid) {
        super(node);
        this.grid = grid;
        button = addChild(new CarbonButton(0, 0, 20, 20, new ChatComponentText(""), b -> open()));
        readValue();
    }

    private void open() {
        LayeredScreen.pushGuiLayer(new SlotGridScreen(getName().getUnformattedText(), grid, selected, cell -> {
            if (cell == selected) return;
            setBulkEdit(true);
            setValue(Integer.toString(grid.value(cell)));
            readValue();
        }));
    }

    @Override
    protected void readValue() {
        selected = grid.cell(node.get());
        label = selected < 0 ? node.get() : SlotGridScreen.name(selected);
    }

    @Override
    protected boolean allowSuggestions() {
        return false;
    }

    @Override
    public void setEditable(boolean editable) {
        // Like the color picker, allow previews before Carbon starts editing. Only a changed choice enables the row.
    }

    @Override
    protected void setRightComponentsVisible(boolean visible) {
        button.visible = visible;
    }

    @Override
    public void renderRightPart(int x, int y, int width, int rowWidth, int height, int mx, int my, boolean hovered,
        float partial) {
        button.setX(x);
        button.setY(y);
        button.setWidth(width);
        button.setHeight(height);
        boolean icon = selected >= 0 && width >= 20;
        int inset = icon ? 16 : 0;
        int length = font.getStringWidth(label);
        boolean showLabel = length <= width - inset - 6;
        button.render(mx, my, partial);
        if (!button.visible) return;
        if (showLabel) {
            font.drawStringWithShadow(
                label,
                x + inset + (width - inset - length) / 2,
                y + (height - 8) / 2,
                button.isMouseOver(mx, my) ? 0xFFFFA0 : 0xFFFFFF);
        }
        if (!icon) return;

        int left = x + (showLabel ? 4 : (width - 11) / 2);
        int top = y + (height - 11) / 2;
        Gui.drawRect(left, top, left + 11, top + 11, 0xFF000000);
        for (int cell = 0; cell < 9; cell++) {
            int dx = left + 1 + 3 * (cell % 3);
            int dy = top + 1 + 3 * (cell / 3);
            Gui.drawRect(dx, dy, dx + 3, dy + 3, cell == selected ? 0xFFFFAA00 : 0xFF555555);
            if (cell != selected) Gui.drawRect(dx, dy, dx + 2, dy + 2, 0xFF888888);
        }
    }
}
