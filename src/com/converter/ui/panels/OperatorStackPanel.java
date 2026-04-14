package com.converter.ui.panels;

import com.converter.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CAPA DE PRESENTACIÓN — Visualización de la pila de operadores.
 *
 * La pila crece hacia arriba: el tope (top) es la celda de arriba.
 * Cuando se empuja un operador aparece en verde; cuando se saca, en rojo.
 * Este panel es el corazón educativo del Shunting Yard.
 */
public class OperatorStackPanel extends JPanel {

    private static final int CELL_W  = 52;
    private static final int CELL_H  = 42;
    private static final int SPACING = 6;

    private List<String> stack    = new ArrayList<>();
    private String       lastPush = null;   // para animación verde
    private String       lastPop  = null;   // para animación roja

    public OperatorStackPanel() {
        setBackground(AppTheme.BG_DARK);
        setBorder(AppTheme.titledBorder("  Pila de Operadores"));
        setPreferredSize(new Dimension(100, 0));
    }

    /** Actualiza el estado completo de la pila (bottom→top). */
    public void setState(List<String> stack, String lastPush, String lastPop) {
        this.stack    = new ArrayList<>(stack);
        this.lastPush = lastPush;
        this.lastPop  = lastPop;
        repaint();
    }

    public void reset() {
        stack.clear();
        lastPush = null;
        lastPop  = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int cx = getWidth() / 2;

        // Etiqueta "TOP"
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.setColor(AppTheme.FG_SECONDARY);
        if (!stack.isEmpty()) {
            g2.drawString("TOP", cx - 14, 32);
        }

        // Dibujar celdas de la pila de arriba a abajo
        // stack.get(stack.size()-1) = top
        int n = stack.size();
        int bottomY = getHeight() - 30;
        int startY  = bottomY - n * (CELL_H + SPACING);

        for (int i = 0; i < n; i++) {
            String val  = stack.get(i);
            boolean isTop = (i == n - 1);
            int y = startY + i * (CELL_H + SPACING);

            // Color: top en push=verde, top en pop=rojo, resto normal
            Color cellColor;
            if (isTop && lastPush != null && lastPush.equals(val)) {
                cellColor = new Color(0x2D5A2D);   // verde oscuro → push
            } else if (lastPop != null && lastPop.equals(val) && i == n - 1) {
                cellColor = new Color(0x5A2D2D);   // rojo oscuro → pop
            } else {
                cellColor = isTop ? new Color(0x3D3500) : AppTheme.BG_LIGHT;
            }

            Color borderColor = isTop ? AppTheme.OP_COLOR : AppTheme.BORDER;

            g2.setColor(cellColor);
            g2.fillRoundRect(cx - CELL_W / 2, y, CELL_W, CELL_H, 8, 8);
            g2.setColor(borderColor);
            g2.setStroke(isTop ? new BasicStroke(2f) : new BasicStroke(1f));
            g2.drawRoundRect(cx - CELL_W / 2, y, CELL_W, CELL_H, 8, 8);
            g2.setStroke(new BasicStroke(1f));

            // Valor
            g2.setFont(isTop ? AppTheme.MONO_BOLD : AppTheme.MONO);
            g2.setColor(isTop ? AppTheme.OP_COLOR : AppTheme.FG_PRIMARY);
            FontMetrics fm = g2.getFontMetrics();
            int tx = cx - fm.stringWidth(val) / 2;
            int ty = y + (CELL_H + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(val, tx, ty);
        }

        // Base de la pila
        g2.setColor(AppTheme.BORDER);
        g2.setStroke(new BasicStroke(2f));
        int baseY = bottomY + 6;
        g2.drawLine(cx - CELL_W / 2 - 4, baseY, cx + CELL_W / 2 + 4, baseY);

        // Etiqueta vacío
        if (stack.isEmpty()) {
            g2.setFont(AppTheme.UI);
            g2.setColor(AppTheme.FG_SECONDARY);
            g2.drawString("vacía", cx - 18, baseY - 12);
        }

        g2.dispose();
    }
}
