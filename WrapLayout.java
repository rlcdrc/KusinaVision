import java.awt.*;
import javax.swing.*;

public class WrapLayout extends FlowLayout {
    public WrapLayout() {
        super();
    }

    public WrapLayout(int align) {
        super(align);
    }

    public WrapLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return computeSize(target, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        return computeSize(target, false);
    }

    private Dimension computeSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            Container container = target;
            while (container != null && !(container instanceof JViewport)) {
                container = container.getParent();
            }
            int width = (container instanceof JViewport)
                ? ((JViewport) container).getWidth()
                : target.getWidth();

            if (width <= 0) width = Integer.MAX_VALUE;

            Insets insets = target.getInsets();
            int hgap = getHgap();
            int vgap = getVgap();
            int x = insets.left;
            int y = insets.top;
            int rowHeight = 0;
            int maxWidth = 0;

            for (int i = 0; i < target.getComponentCount(); i++) {
                Component c = target.getComponent(i);
                if (!c.isVisible()) continue;

                Dimension d = preferred ? c.getPreferredSize() : c.getMinimumSize();
                if (x + d.width > width - insets.right) {
                    // Wrap to next line
                    x = insets.left;
                    y += rowHeight + vgap;
                    rowHeight = 0;
                }
                x += d.width + hgap;
                rowHeight = Math.max(rowHeight, d.height);
                maxWidth = Math.max(maxWidth, x - hgap);
            }

            return new Dimension(maxWidth + insets.right, y + rowHeight + insets.bottom);
        }
    }
}