import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import java.util.Arrays;
import javax.swing.UIManager;

public final class AppTheme {

    public static final Color BACKGROUND = new Color(0xF6F7F1);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_MUTED = new Color(0xEDF1EA);
    public static final Color INK = new Color(0x222B27);
    public static final Color MUTED = new Color(0x66756D);
    public static final Color LEAF = new Color(0x24483F);
    public static final Color LEAF_HOVER = new Color(0x1B3B33);
    public static final Color CALAMANSI = new Color(0xD6E66A);
    public static final Color BORDER = new Color(0xDCE3DB);
    public static final Color SUCCESS = new Color(0x347457);
    public static final Color WARNING = new Color(0xA56A16);
    public static final Color DANGER = new Color(0xB6463B);

    private AppTheme() {
    }

    public static boolean install() {
        if (!FlatLightLaf.setup()) {
            return false;
        }

        String fontFamily = Arrays.asList(
                java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
        ).contains("Inter") ? "Inter" : "Segoe UI";

        UIManager.put("defaultFont", new Font(fontFamily, Font.PLAIN, 14));
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.track", BACKGROUND);
        UIManager.put("Component.focusColor", LEAF);
        UIManager.put("Button.focusedBorderColor", LEAF);
        UIManager.put("Button.default.background", CALAMANSI);
        UIManager.put("Button.default.foreground", INK);
        UIManager.put("Button.default.focusedBackground", new Color(0xC8DA58));
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", INK);
        return true;
    }
}
