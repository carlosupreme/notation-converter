package com.converter;

import com.converter.ui.ConverterWindow;
import com.converter.ui.theme.AppTheme;

import javax.swing.*;

/** Punto de entrada del conversor de notación infija → prefija / postfija. */
public class App {

    public static void main(String[] args) {
        // HiDPI scaling — antes de cualquier inicialización AWT/Swing
        System.setProperty("sun.java2d.uiScale", "2.0");

        AppTheme.apply();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                AppTheme.apply();
            } catch (Exception ignored) {}
            new ConverterWindow();
        });
    }
}
