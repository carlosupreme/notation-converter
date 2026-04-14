package com.converter.ui.theme;

import javax.swing.*;
import java.awt.*;

/** Constantes visuales para el conversor de notación. */
public final class AppTheme {

    public static final Color BG_DARK    = new Color(0x1E1F22);
    public static final Color BG_MEDIUM  = new Color(0x2B2D30);
    public static final Color BG_LIGHT   = new Color(0x393B40);
    public static final Color BG_TOOLBAR = new Color(0x2B2D30);

    public static final Color FG_PRIMARY   = new Color(0xBCBEC4);
    public static final Color FG_SECONDARY = new Color(0x6C707A);
    public static final Color FG_TITLE     = new Color(0xDFE1E5);

    public static final Color ACCENT_BLUE   = new Color(0x4A9EE6);
    public static final Color ACCENT_GREEN  = new Color(0x57A55A);
    public static final Color ACCENT_ORANGE = new Color(0xE8BF6A);
    public static final Color ACCENT_PURPLE = new Color(0xB99AF0);

    public static final Color BORDER    = new Color(0x43454A);
    public static final Color SELECTION = new Color(0x214283);

    public static final Color COLOR_OK    = new Color(0x57A55A);
    public static final Color COLOR_WARN  = new Color(0xE8BF6A);
    public static final Color COLOR_ERROR = new Color(0xE06666);
    public static final Color COLOR_INFO  = new Color(0x4A9EE6);

    // Colores de token
    public static final Color NUM_COLOR = new Color(0x6897BB);
    public static final Color VAR_COLOR = new Color(0xA9B7C6);
    public static final Color OP_COLOR  = new Color(0xE8BF6A);
    public static final Color PAR_COLOR = new Color(0xCC99CC);

    public static final Font MONO      = new Font("Monospaced", Font.PLAIN,  13);
    public static final Font MONO_BOLD = new Font("Monospaced", Font.BOLD,   14);
    public static final Font UI        = new Font("Segoe UI",   Font.PLAIN,  12);
    public static final Font UI_BOLD   = new Font("Segoe UI",   Font.BOLD,   12);
    public static final Font TITLE_F   = new Font("Segoe UI",   Font.BOLD,   13);

    private AppTheme() {}

    public static void apply() {
        UIManager.put("Panel.background",          BG_MEDIUM);
        UIManager.put("Label.foreground",          FG_PRIMARY);
        UIManager.put("Label.font",                UI);
        UIManager.put("TextField.background",      BG_DARK);
        UIManager.put("TextField.foreground",      FG_PRIMARY);
        UIManager.put("TextField.caretForeground", FG_PRIMARY);
        UIManager.put("TextField.font",            MONO_BOLD);
        UIManager.put("ScrollPane.background",     BG_DARK);
        UIManager.put("Viewport.background",       BG_DARK);
        UIManager.put("TextArea.background",       BG_DARK);
        UIManager.put("TextArea.foreground",       FG_PRIMARY);
        UIManager.put("TextArea.font",             MONO);
        UIManager.put("SplitPane.dividerSize",     5);
        UIManager.put("TitledBorder.titleColor",   FG_PRIMARY);
    }

    public static javax.swing.border.Border titledBorder(String title) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(2, 4, 2, 4),
                title,
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                TITLE_F, FG_PRIMARY)
        );
    }
}
