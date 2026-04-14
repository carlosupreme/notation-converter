package com.converter.ui.panels;

import com.converter.domain.MathToken;
import com.converter.domain.MathTokenType;
import com.converter.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * CAPA DE PRESENTACIÓN — Cinta de tokens de entrada.
 *
 * Muestra todos los tokens de la expresión como celdas coloreadas.
 * El token que se está leyendo actualmente queda resaltado con borde brillante.
 * Los tokens ya consumidos se atenúan.
 */
public class InputTapePanel extends JPanel {

    private static final int CELL_W = 46;
    private static final int CELL_H = 44;
    private static final int PAD    = 8;

    private List<MathToken> tokens       = new ArrayList<>();
    private int             currentIndex = -1;
    private Set<Integer>    consumed     = new HashSet<>();

    public InputTapePanel() {
        setBackground(AppTheme.BG_DARK);
        setBorder(AppTheme.titledBorder("  Entrada (Expresión Infija)"));
        setPreferredSize(new Dimension(0, CELL_H + 55));
    }

    public void setTokens(List<MathToken> tokens) {
        this.tokens       = new ArrayList<>(tokens);
        this.currentIndex = -1;
        this.consumed     = new HashSet<>();
        repaint();
    }

    public void setCurrentIndex(int idx) {
        if (currentIndex >= 0) consumed.add(currentIndex);
        this.currentIndex = idx;
        repaint();
    }

    public void reset() {
        tokens.clear();
        currentIndex = -1;
        consumed.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (tokens.isEmpty()) {
            g.setColor(AppTheme.FG_SECONDARY);
            g.setFont(AppTheme.UI);
            g.drawString("Ingresa una expresión y presiona ▶ Convertir", 16, getHeight() / 2 + 16);
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int totalW = tokens.size() * (CELL_W + PAD) - PAD;
        int startX = Math.max(PAD, (getWidth() - totalW) / 2);
        int y      = 28;

        for (int i = 0; i < tokens.size(); i++) {
            MathToken token = tokens.get(i);
            int x = startX + i * (CELL_W + PAD);

            boolean isCurrent  = (i == currentIndex);
            boolean isConsumed = consumed.contains(i);

            Color base  = colorFor(token.getType());
            Color bg    = isConsumed ? new Color(base.getRed() / 4, base.getGreen() / 4, base.getBlue() / 4)
                                     : base.darker().darker();
            Color fg    = isConsumed ? base.darker() : base;
            float alpha = isConsumed ? 0.4f : 1.0f;

            // Fondo celda
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(bg);
            g2.fillRoundRect(x, y, CELL_W, CELL_H, 8, 8);

            // Borde
            if (isCurrent) {
                g2.setComposite(AlphaComposite.SrcOver);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(x, y, CELL_W, CELL_H, 8, 8);
                g2.setStroke(new BasicStroke(1f));
            } else {
                g2.setColor(bg.brighter());
                g2.drawRoundRect(x, y, CELL_W, CELL_H, 8, 8);
            }

            // Texto
            g2.setComposite(AlphaComposite.SrcOver);
            g2.setFont(isCurrent ? AppTheme.MONO_BOLD : AppTheme.MONO);
            g2.setColor(isCurrent ? Color.WHITE : fg);
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (CELL_W - fm.stringWidth(token.getValue())) / 2;
            int ty = y + (CELL_H + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(token.getValue(), tx, ty);

            // Flecha indicadora debajo del token actual
            if (isCurrent) {
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.drawString("▲", x + CELL_W / 2 - 5, y + CELL_H + 14);
            }
        }

        g2.dispose();
    }

    private Color colorFor(MathTokenType type) {
        switch (type) {
            case NUMBER:   return AppTheme.NUM_COLOR;
            case VARIABLE: return AppTheme.VAR_COLOR;
            case OPERATOR: return AppTheme.OP_COLOR;
            default:       return AppTheme.PAR_COLOR;
        }
    }
}
