package com.converter.ui.panels;

import com.converter.domain.ExpressionNode;
import com.converter.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;
import java.util.*;

/**
 * CAPA DE PRESENTACIÓN — Visualización del árbol de expresión.
 *
 * Dibuja el árbol binario con un layout basado en recorrido inorden para
 * asignar posiciones X únicas, y la profundidad para la posición Y.
 *
 * El árbol deja ver visualmente por qué las tres notaciones son equivalentes:
 * cambia el orden de visita, no la estructura del árbol.
 */
public class ExpressionTreePanel extends JPanel {

    private static final int NODE_R   = 20;  // radio del nodo
    private static final int H_GAP    = 52;  // espaciado horizontal entre hojas
    private static final int V_GAP    = 55;  // espaciado vertical entre niveles
    private static final int MARGIN_Y = 36;

    private ExpressionNode root;
    private Map<ExpressionNode, Point> positions;

    public ExpressionTreePanel() {
        setBackground(AppTheme.BG_DARK);
        setBorder(AppTheme.titledBorder("  Árbol de Expresión"));
    }

    public void setTree(ExpressionNode root) {
        this.root      = root;
        this.positions = new HashMap<>();
        if (root != null) computePositions();
        repaint();
    }

    public void reset() {
        root      = null;
        positions = null;
        repaint();
    }

    // ── Layout: inorder counter para X, depth para Y ──────────────────────
    private void computePositions() {
        int[] counter = {0};
        assignX(root, 0, counter);
        // Centrar en el panel
        if (positions.isEmpty()) return;
        int minX = positions.values().stream().mapToInt(p -> p.x).min().orElse(0);
        int maxX = positions.values().stream().mapToInt(p -> p.x).max().orElse(0);
        int treeW = maxX - minX + 1;
        int offset = (getWidth() - treeW) / 2 - minX;
        for (Point p : positions.values()) p.x += offset;
    }

    private void assignX(ExpressionNode node, int depth, int[] counter) {
        if (node == null) return;
        assignX(node.getLeft(), depth + 1, counter);
        int x = counter[0]++ * H_GAP + NODE_R + 10;
        int y = depth * V_GAP + MARGIN_Y + NODE_R;
        positions.put(node, new Point(x, y));
        assignX(node.getRight(), depth + 1, counter);
    }

    // ── Dibujo ────────────────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (root == null || positions == null || positions.isEmpty()) {
            g2.setFont(AppTheme.UI);
            g2.setColor(AppTheme.FG_SECONDARY);
            g2.drawString("El árbol aparecerá aquí al finalizar la conversión.", 16, getHeight() / 2);
            g2.dispose();
            return;
        }

        // Recentrar en cada repaint (por si cambió el ancho del panel)
        computePositions();

        // Aristas primero (para que queden bajo los nodos)
        drawEdges(g2, root);
        // Nodos encima
        drawNodes(g2, root);

        g2.dispose();
    }

    private void drawEdges(Graphics2D g2, ExpressionNode node) {
        if (node == null) return;
        Point p = positions.get(node);
        if (p == null) return;

        g2.setStroke(new BasicStroke(1.8f));
        g2.setColor(AppTheme.BORDER.brighter());

        if (node.getLeft() != null) {
            Point lp = positions.get(node.getLeft());
            if (lp != null) g2.drawLine(p.x, p.y, lp.x, lp.y);
            drawEdges(g2, node.getLeft());
        }
        if (node.getRight() != null) {
            Point rp = positions.get(node.getRight());
            if (rp != null) g2.drawLine(p.x, p.y, rp.x, rp.y);
            drawEdges(g2, node.getRight());
        }
    }

    private void drawNodes(Graphics2D g2, ExpressionNode node) {
        if (node == null) return;

        Point p = positions.get(node);
        if (p == null) return;

        Color fill   = node.isOperator() ? new Color(0x3D3000) : new Color(0x1A2E3D);
        Color border = node.isOperator() ? AppTheme.OP_COLOR   : AppTheme.NUM_COLOR;
        Color text   = node.isOperator() ? AppTheme.OP_COLOR   : AppTheme.NUM_COLOR;

        g2.setColor(fill);
        g2.fillOval(p.x - NODE_R, p.y - NODE_R, NODE_R * 2, NODE_R * 2);
        g2.setColor(border);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(p.x - NODE_R, p.y - NODE_R, NODE_R * 2, NODE_R * 2);
        g2.setStroke(new BasicStroke(1f));

        g2.setFont(AppTheme.MONO_BOLD);
        g2.setColor(text);
        FontMetrics fm = g2.getFontMetrics();
        String val = node.getValue();
        g2.drawString(val,
            p.x - fm.stringWidth(val) / 2,
            p.y + fm.getAscent() / 2 - 2);

        drawNodes(g2, node.getLeft());
        drawNodes(g2, node.getRight());
    }
}
