package industries.angelic.adventuraarcanacore.compat.nei;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import codechicken.nei.Widget;

public class ItemPanelLayoutTest {

    private static Widget widget(int left, int top, int width, int height) {
        Widget widget = new Widget() {

            @Override
            public void draw(int mx, int my) {}
        };
        widget.x = left;
        widget.y = top;
        widget.w = width;
        widget.h = height;
        return widget;
    }

    @Test
    public void centerBetweenVisibleButtons() {
        Widget prev = widget(200, 2, 16, 16);
        Widget next = widget(292, 2, 16, 16);
        Widget groups = widget(274, 2, 16, 16);
        Widget label = widget(254, 7, 0, 0);
        assertEquals(18, ItemPanelLayout.header(prev, next, groups, label, 42, 18));
        assertEquals(245, label.x);
        assertEquals(18, ItemPanelLayout.header(prev, next, null, label, 42, 18));
        assertEquals(254, label.x);
    }

    @Test
    public void narrowHeadersReserveSpaceAboveGrid() {
        for (int width : new int[] { 18, 36, 54, 72, 90 }) {
            Widget prev = widget(200, 2, 16, 16);
            Widget next = widget(200 + width - 16, 2, 16, 16);
            Widget groups = widget(next.x - 18, 2, 16, 16);
            Widget label = widget(0, 7, 0, 0);
            int header = ItemPanelLayout.header(prev, next, groups, label, 42, 18);
            assertEquals(200 + width / 2, label.x);
            assertTrue(prev.x + prev.w <= groups.x || prev.y + prev.h <= groups.y);
            assertTrue(groups.x + groups.w <= next.x || groups.y + groups.h <= next.y);
            assertTrue(label.y >= next.y + next.h);
            assertTrue(label.y + 9 <= prev.y + header);
        }
    }

    @Test
    public void shortSideSearchUsesTheWholeRow() {
        Widget panel = widget(200, 2, 72, 218);
        Widget search = widget(200, 200, 21, 20);
        Widget field = widget(222, 200, 32, 20);
        Widget less = widget(254, 210, 18, 10);
        Widget more = widget(254, 200, 18, 10);
        ItemPanelLayout.stackSearch(panel, search, field, less, more);
        ItemPanelLayout.quantity(field, less, more, 49);
        assertEquals(72, search.w);
        assertEquals(200, field.x);
        assertEquals(61, field.w);
        assertEquals(search.y, field.y + field.h);
        assertEquals(field.y, more.y);
        assertEquals(search.y, less.y + less.h);
        assertEquals(272, more.x + more.w);
    }

    @Test
    public void sideSearchKeepsItsSpace() {
        Widget field = widget(250, 200, 32, 20);
        Widget less = widget(282, 210, 18, 10);
        Widget more = widget(282, 200, 18, 10);
        ItemPanelLayout.quantity(field, less, more, 50);
        assertEquals(250, field.x);
        assertEquals(40, field.w);
        assertEquals(field.x + field.w, more.x);
        assertEquals(300, more.x + more.w);
        assertEquals(more.x, less.x);
        assertEquals(more.y + more.h, less.y);
    }

    @Test
    public void keepQuantityControlsInsideThePanel() {
        for (int width : new int[] { 18, 36, 54, 72, 90, 108 }) {
            Widget field = widget(221, 200, width - 43, 20);
            Widget less = widget(200, 200, 20, 20);
            Widget more = widget(200 + width - 21, 200, 20, 20);
            ItemPanelLayout.quantity(field, less, more, 50);
            assertTrue(field.x >= 200);
            assertTrue(field.w >= (width >= 72 ? 62 : 18));
            assertTrue(field.x + field.w <= more.x || field.y + field.h <= more.y);
            assertTrue(less.x + less.w <= more.x || more.y + more.h <= less.y);
            assertEquals(200 + width - (width == 108 ? 1 : 0), more.x + more.w);
            assertEquals(220, less.y + less.h);
        }
    }

    @Test
    public void subsetMenusLeaveRoomForTheScreenEdgeOnEitherSide() {
        assertEquals(211, ItemPanelLayout.subsetWidth(234, 135, 212));
        assertEquals(211, ItemPanelLayout.subsetWidth(234, 212, 135));
        assertEquals(76, ItemPanelLayout.subsetWidth(76, 135, 212));
    }

    @Test
    public void bookmarkControlsStayInsideTheFooter() {
        Widget toggle = widget(24, 218, 20, 20);
        for (int width : new int[] { 25, 43, 61, 79, 97, 115, 151 }) {
            for (boolean chest : new boolean[] { false, true }) {
                Widget panel = widget(2, 40, width, 198);
                Widget prev = widget(0, 222, 16, 16);
                Widget next = widget(0, 222, 16, 16);
                Widget label = widget(0, 227, 0, 0);
                Widget pull = chest ? widget(0, 222, 16, 16) : null;
                int textWidth = width < 46 ? 6 : 18;
                int footer = ItemPanelLayout.bookmarkFooter(panel, toggle, prev, next, label, pull, textWidth, 18);
                assertEquals(prev.y, next.y);
                assertTrue(prev.x + prev.w <= next.x);
                assertTrue(
                    prev.y + prev.h <= label.y
                        || (prev.x + prev.w <= label.x - textWidth / 2 && next.x >= label.x + textWidth / 2));
                if (chest) assertTrue(next.x + next.w <= pull.x || label.y + 9 <= pull.y);
                for (Widget button : new Widget[] { prev, next, pull }) {
                    if (button == null) continue;
                    assertTrue(button.x >= panel.x && button.x + button.w <= panel.x + width);
                    assertTrue(button.y >= 238 - footer && button.y + button.h <= 238);
                    assertTrue(button.y + button.h <= toggle.y || button.x >= toggle.x + toggle.w);
                }
            }
        }
    }
}
