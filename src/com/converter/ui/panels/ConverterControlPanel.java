package com.converter.ui.panels;

import com.converter.ui.theme.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/** CAPA DE PRESENTACIÓN — Campo de entrada + botones + slider de velocidad. */
public class ConverterControlPanel extends JPanel {

    private final JTextField inputField = new JTextField();

    private final JButton btnConvert = makeBtn("▶  Convertir", new Color(0x3A7D44));
    private final JButton btnPause   = makeBtn("⏸  Pausar",   new Color(0x8B6914));
    private final JButton btnStop    = makeBtn("⏹  Detener",  new Color(0x8B2E2E));
    private final JButton btnReset   = makeBtn("↺  Reset",    new Color(0x3A5A8B));

    private final JSlider speedSlider = new JSlider(1, 10, 4);
    private final JLabel  speedLabel  = new JLabel();

    public ConverterControlPanel() {
        setLayout(new BorderLayout(6, 0));
        setBackground(AppTheme.BG_TOOLBAR);
        setBorder(new EmptyBorder(8, 10, 8, 10));

        // ── Campo de expresión ────────────────────────────────────────────
        JLabel lbl = new JLabel("Expresión infija:");
        lbl.setForeground(AppTheme.FG_SECONDARY);
        lbl.setFont(AppTheme.UI_BOLD);

        inputField.setFont(AppTheme.MONO_BOLD);
        inputField.setBackground(AppTheme.BG_DARK);
        inputField.setForeground(AppTheme.ACCENT_ORANGE);
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER),
            new EmptyBorder(4, 8, 4, 8)));
        inputField.setText("3 + 4 * (2 - 1)");

        JPanel inputRow = new JPanel(new BorderLayout(6, 0));
        inputRow.setBackground(AppTheme.BG_TOOLBAR);
        inputRow.add(lbl, BorderLayout.WEST);
        inputRow.add(inputField, BorderLayout.CENTER);

        // ── Botones ───────────────────────────────────────────────────────
        btnPause.setEnabled(false);
        btnStop .setEnabled(false);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.setBackground(AppTheme.BG_TOOLBAR);
        buttons.add(btnConvert);
        buttons.add(btnPause);
        buttons.add(btnStop);
        buttons.add(btnReset);

        // ── Slider ────────────────────────────────────────────────────────
        speedSlider.setBackground(AppTheme.BG_TOOLBAR);
        speedSlider.setForeground(AppTheme.ACCENT_BLUE);
        speedSlider.setPreferredSize(new Dimension(130, 28));
        speedSlider.setMajorTickSpacing(3);
        speedSlider.setPaintTicks(true);

        updateSpeedLabel();
        speedSlider.addChangeListener(e -> updateSpeedLabel());

        speedLabel.setForeground(AppTheme.ACCENT_BLUE);
        speedLabel.setFont(AppTheme.MONO);
        speedLabel.setPreferredSize(new Dimension(80, 20));

        JLabel sLbl = new JLabel("Velocidad:");
        sLbl.setForeground(AppTheme.FG_SECONDARY);
        sLbl.setFont(AppTheme.UI);

        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(sLbl);
        buttons.add(speedSlider);
        buttons.add(speedLabel);

        JPanel right = new JPanel(new BorderLayout(0, 4));
        right.setBackground(AppTheme.BG_TOOLBAR);
        right.add(inputRow, BorderLayout.NORTH);
        right.add(buttons,  BorderLayout.SOUTH);

        add(right, BorderLayout.CENTER);
    }

    // ── Acceso ────────────────────────────────────────────────────────────
    public String getExpression() { return inputField.getText().trim(); }
    public int    getDelayMs()    { return sliderToMs(speedSlider.getValue()); }

    public void setConverting(boolean v) {
        btnConvert.setEnabled(!v);
        btnPause  .setEnabled(v);
        btnStop   .setEnabled(v);
        inputField.setEditable(!v);
    }

    public void setPaused(boolean v) {
        btnPause.setText(v ? "▶  Reanudar" : "⏸  Pausar");
    }

    // ── Listeners ─────────────────────────────────────────────────────────
    public void onConvert(ActionListener l) { btnConvert.addActionListener(l); }
    public void onPause  (ActionListener l) { btnPause  .addActionListener(l); }
    public void onStop   (ActionListener l) { btnStop   .addActionListener(l); }
    public void onReset  (ActionListener l) { btnReset  .addActionListener(l); }
    public void onSpeedChange(javax.swing.event.ChangeListener l) {
        speedSlider.addChangeListener(l);
    }

    // ── Privados ──────────────────────────────────────────────────────────
    private void updateSpeedLabel() {
        speedLabel.setText("~" + sliderToMs(speedSlider.getValue()) + " ms");
    }

    private static int sliderToMs(int v) {
        // v=1 → lento (~1200ms), v=10 → rápido (~30ms)
        return (int)(1200.0 / (v * v) * 10 + 30);
    }

    private static JButton makeBtn(String text, Color accent) {
        JButton b = new JButton(text);
        b.setBackground(AppTheme.BG_LIGHT);
        b.setForeground(accent);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent.darker()),
            new EmptyBorder(5, 10, 5, 10)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (b.isEnabled()) b.setBackground(accent.darker().darker());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(AppTheme.BG_LIGHT);
            }
        });
        return b;
    }
}
