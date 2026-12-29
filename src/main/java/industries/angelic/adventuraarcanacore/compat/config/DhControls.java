package industries.angelic.adventuraarcanacore.compat.config;

import carbonconfiglib.api.ISuggestionProvider.Suggestion;
import carbonconfiglib.gui.api.types.DataType;
import carbonconfiglib.gui.nodes.BooleanElement;
import carbonconfiglib.gui.nodes.NumberElement;
import carbonconfiglib.gui.nodes.SelectionElement;

/** Carbon retains parent widgets while editing a linked setting or applying a preset in another column. */
final class DhControls {

    private DhControls() {}

    static final DataType BOOLEAN = new DataType("false", value -> new BooleanElement(value) {

        private boolean editing;

        @Override
        public void setEditable(boolean editable) {
            editing = editable;
            super.setEditable(editable && ((DhValue<?>) node).enabled());
        }

        @Override
        public void renderRightPart(int left, int top, int desiredWidth, int width, int height, int x, int y,
            boolean selected, float ticks) {
            readValue();
            setEditable(editing);
            super.renderRightPart(left, top, desiredWidth, width, height, x, y, selected, ticks);
        }
    });

    static final DataType INTEGER = new DataType("0", value -> new NumberElement.IntegerElement(value) {

        private String displayed = node.get();

        @Override
        public void renderRightPart(int left, int top, int desiredWidth, int width, int height, int x, int y,
            boolean selected, float ticks) {
            if (!displayed.equals(node.get())) {
                displayed = node.get();
                readValue();
                setSliderValue();
            }
            super.renderRightPart(left, top, desiredWidth, width, height, x, y, selected, ticks);
        }

        @Override
        protected void setValue(String text) {
            displayed = text;
            if (!text.equals(node.get())) super.setValue(text);
        }
    });

    static final DataType ENUM = new DataType("", value -> new SelectionElement(value) {

        @Override
        public void renderRightPart(int left, int top, int desiredWidth, int width, int height, int x, int y,
            boolean selected, float ticks) {
            Suggestion current = state.getSelectedElement();
            if (current == null || !node.get()
                .equals(current.getValue())) {
                state.setValues(node.getSuggestions());
                state.findSelected(
                    option -> option.getValue()
                        .equals(node.get()));
                text.getState()
                    .setSilentValue(node.get());
            }
            super.renderRightPart(left, top, desiredWidth, width, height, x, y, selected, ticks);
        }
    });
}
