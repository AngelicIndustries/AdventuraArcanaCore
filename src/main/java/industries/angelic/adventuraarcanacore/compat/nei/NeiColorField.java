package industries.angelic.adventuraarcanacore.compat.nei;

import java.util.List;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.config.OptionIntegerField;
import industries.angelic.adventuraarcanacore.compat.config.AngelColorPicker;

public final class NeiColorField extends OptionIntegerField {

    private static final int SIZE = 18;
    private final NeiColor color;

    public NeiColorField(String name, long min, long max, NeiColor color) {
        super(name, min, max);
        this.color = color;
    }

    private int left() {
        return getSlot().slotWidth() - SIZE - 1;
    }

    private boolean hovered(int x, int y) {
        return isEnabled() && x >= left() && x < left() + SIZE && y >= 1 && y < 1 + SIZE;
    }

    @Override
    public void draw(int mx, int my, float frame) {
        int left = left();
        textField.w = GuiDraw.getStringWidth("0xFFFFFFFF") + 16;
        textField.x = left - 3 - textField.w;
        OptionLabel.draw(getPrefix(), 10, 6, -1, textField.x, GuiDraw::drawString);
        textField.draw(mx, my);
        Gui.drawRect(left, 1, left + SIZE, 1 + SIZE, hovered(mx, my) ? 0xFFFFFFFF : 0xFFA0A0A0);
        Gui.drawRect(left + 1, 2, left + SIZE - 1, SIZE, getTag().getHexValue() | 0xFF000000);
    }

    @Override
    public List<String> handleTooltip(int x, int y, List<String> lines) {
        if (!hovered(x, y)) return super.handleTooltip(x, y, lines);
        lines.add(I18n.format("angellib.picker.pick"));
        return lines;
    }

    @Override
    public void mouseClicked(int x, int y, int button) {
        if (button != 0 || !hovered(x, y)) {
            super.mouseClicked(x, y, button);
            return;
        }
        playClickSound();
        int original = color.argb(getTag().getHexValue());
        AngelColorPicker.open(original, value -> {
            if (value == original) return;
            String hex = color.encode(value);
            getTag().setValue(hex);
            textField.setText(hex);
        });
    }
}
