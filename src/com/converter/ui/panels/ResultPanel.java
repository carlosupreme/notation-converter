package com.converter.ui.panels;

import com.converter.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * CAPA DE PRESENTACIÓN — Panel de resultados de conversión.
 *
 * Muestra las tres notaciones con colores diferenciados y el log
 * paso a paso del algoritmo Shunting Yard.
 */
public class ResultPanel extends JPanel {

    private final JLabel    lblInfix   = resultLabel("—");
    private final JLabel    lblPostfix = resultLabel("—");
    private final JLabel    lblPrefix  = resultLabel("—");
    private final JTextArea logArea    = buildLogArea();

    public ResultPanel() {
        setLayout(new BorderLayout(0, 8));
        setBackground(AppTheme.BG_MEDIUM);
        setBorder(AppTheme.titledBorder("  Resultados & Log"));

        // Tabla de notaciones
        JPanel notations = new JPanel(new GridLayout(3, 2, 6, 6));
        notations.setBackground(AppTheme.BG_MEDIUM);
        notations.setBorder(new EmptyBorder(4, 4, 4, 4));

        notations.add(captionLabel("Infija:",   AppTheme.FG_SECONDARY));
        notations.add(lblInfix);
        notations.add(captionLabel("Postfija:", AppTheme.NUM_COLOR));
        notations.add(lblPostfix);
        notations.add(captionLabel("Prefija:",  AppTheme.ACCENT_PURPLE));
        notations.add(lblPrefix);

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        logScroll.setBackground(AppTheme.BG_DARK);

        add(notations, BorderLayout.NORTH);
        add(logScroll, BorderLayout.CENTER);
    }

    public void setInfix(String expr) {
        lblInfix.setText(expr);
    }

    public void setResults(String postfix, String prefix) {
        lblPostfix.setText(postfix);
        lblPostfix.setForeground(AppTheme.NUM_COLOR);
        lblPrefix .setText(prefix);
        lblPrefix .setForeground(AppTheme.ACCENT_PURPLE);
    }

    public void appendLog(String message) {
        logArea.append(message + "\n");
        // Scroll al final
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public void clearLog() {
        logArea.setText("");
        lblPostfix.setText("—");
        lblPostfix.setForeground(AppTheme.FG_SECONDARY);
        lblPrefix .setText("—");
        lblPrefix .setForeground(AppTheme.FG_SECONDARY);
        lblInfix  .setText("—");
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private static JLabel resultLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppTheme.MONO_BOLD);
        lbl.setForeground(AppTheme.FG_SECONDARY);
        lbl.setBackground(AppTheme.BG_DARK);
        lbl.setOpaque(true);
        lbl.setBorder(new EmptyBorder(3, 8, 3, 8));
        return lbl;
    }

    private static JLabel captionLabel(String text, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppTheme.UI_BOLD);
        lbl.setForeground(color);
        lbl.setHorizontalAlignment(SwingConstants.RIGHT);
        return lbl;
    }

    private static JTextArea buildLogArea() {
        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 11));
        area.setBackground(AppTheme.BG_DARK);
        area.setForeground(AppTheme.FG_PRIMARY);
        area.setEditable(false);
        area.setWrapStyleWord(true);
        area.setLineWrap(true);
        area.setBorder(new EmptyBorder(4, 6, 4, 6));
        return area;
    }
}
