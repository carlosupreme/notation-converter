package com.converter.ui.panels;

import com.converter.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CAPA DE PRESENTACIÓN — Cola de salida (tokens en notación postfija).
 *
 * Crece de izquierda a derecha conforme el algoritmo va emitiendo tokens.
 * El último token añadido se resalta brevemente.
 */
public class OutputQueuePanel extends JPanel {

    private static final int CELL_W = 42;
    private static final int CELL_H = 38;
    private static final int GAP    = 6;

    private List<String> output    = new ArrayList<>();
    private int          lastAdded = -1;

    public OutputQueuePanel() {
        setBackground(AppTheme.BG_DARK);
        setBorder(AppTheme.titledBorder("  Cola de Salida  (Postfija en construcción)"));
        setPreferredSize(new Dimension(0, CELL_H + 50));
    }

    public void setState(List<String> output) {
        int prev = this.output.size();
        this.output    = new ArrayList<>(output);
        this.lastAdded = output.size() > prev ? output.size() - 1 : -1;
        repaint();
    }

    public void reset() {
        output.clear();
        lastAdded = -1;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (output.isEmpty()) {
            g2.setFont(AppTheme.UI);
            g2.setColor(AppTheme.FG_SECONDARY);
            g2.drawString("(esperando tokens...)", 16, getHeight() / 2 + 12);
            g2.dispose();
            return;
        }

        int y      = (getHeight() - CELL_H) / 2 + 6;
        int startX = 12;

        for (int i = 0; i < output.size(); i++) {
            String val    = output.get(i);
            int    x      = startX + i * (CELL_W + GAP);
            boolean isNew = (i == lastAdded);

            Color cellBg = isNew ? new Color(0x2D4A2D) : AppTheme.BG_LIGHT;
            Color cellFg = isOperator(val) ? AppTheme.OP_COLOR :
                           isNumber(val)   ? AppTheme.NUM_COLOR :
                                             AppTheme.VAR_COLOR;

            g2.setColor(cellBg);
            g2.fillRoundRect(x, y, CELL_W, CELL_H, 6, 6);
            g2.setColor(isNew ? AppTheme.ACCENT_GREEN : AppTheme.BORDER);
            g2.setStroke(isNew ? new BasicStroke(2f) : new BasicStroke(1f));
            g2.drawRoundRect(x, y, CELL_W, CELL_H, 6, 6);
            g2.setStroke(new BasicStroke(1f));

            g2.setFont(isNew ? AppTheme.MONO_BOLD : AppTheme.MONO);
            g2.setColor(cellFg);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(val,
                x + (CELL_W - fm.stringWidth(val)) / 2,
                y + (CELL_H + fm.getAscent() - fm.getDescent()) / 2);

            // Flecha entre celdas
            if (i < output.size() - 1) {
                g2.setColor(AppTheme.FG_SECONDARY);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.drawString("→", x + CELL_W + 1, y + CELL_H / 2 + 5);
            }
        }

        g2.dispose();
    }

    private boolean isOperator(String v) {
        return v.matches("[+\\-*/^%]");
    }
    private boolean isNumber(String v) {
        return v.matches("[0-9.]+");
    }
}
