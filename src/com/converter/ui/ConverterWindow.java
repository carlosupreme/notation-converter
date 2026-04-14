package com.converter.ui;

import com.converter.service.ConversionEvent;
import com.converter.service.ConversionListener;
import com.converter.service.ShuntingYardService;
import com.converter.ui.panels.*;
import com.converter.ui.theme.AppTheme;

import javax.swing.*;
import java.awt.*;

/**
 * CAPA DE PRESENTACIÓN — Ventana principal del conversor de notación.
 *
 * Ensambla todos los paneles y los conecta al ShuntingYardService
 * mediante el patrón Observer. No contiene lógica de conversión.
 *
 * Layout:
 * ┌─────────────────────────────────────────────────┐
 * │  [ConverterControlPanel — entrada + controles]  │
 * ├────────────────────────────┬────────────────────┤
 * │  InputTapePanel            │                    │
 * ├────────────────────────────┤  ExpressionTree    │
 * │  OutputQueuePanel          │  Panel             │
 * ├────────────────────────────┤                    │
 * │  OperatorStackPanel        ├────────────────────┤
 * │                            │  ResultPanel       │
 * └────────────────────────────┴────────────────────┘
 */
public class ConverterWindow extends JFrame implements ConversionListener {

    private final ShuntingYardService   service  = new ShuntingYardService();

    private final InputTapePanel        tapePanel    = new InputTapePanel();
    private final OperatorStackPanel    stackPanel   = new OperatorStackPanel();
    private final OutputQueuePanel      outputPanel  = new OutputQueuePanel();
    private final ExpressionTreePanel   treePanel    = new ExpressionTreePanel();
    private final ResultPanel           resultPanel  = new ResultPanel();
    private final ConverterControlPanel controls     = new ConverterControlPanel();

    private final JLabel statusLabel = buildStatus();
    private boolean converting = false;
    private boolean paused     = false;

    public ConverterWindow() {
        super("🔢  Conversor de Notación: Infija → Prefija / Postfija");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1260, 780);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.BG_MEDIUM);

        buildUI();
        wireControls();
        service.addListener(this);
        setVisible(true);
    }

    // ── Construcción de UI ────────────────────────────────────────────────
    private void buildUI() {
        setLayout(new BorderLayout(0, 0));

        // ── Panel izquierdo: cinta + cola + pila ──────────────────────────
        JPanel leftPanel = new JPanel(new BorderLayout(0, 6));
        leftPanel.setBackground(AppTheme.BG_MEDIUM);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 3));
        leftPanel.add(tapePanel,   BorderLayout.NORTH);
        leftPanel.add(outputPanel, BorderLayout.CENTER);

        // Pila en la parte inferior izquierda
        stackPanel.setPreferredSize(new Dimension(0, 280));
        leftPanel.add(stackPanel, BorderLayout.SOUTH);

        // ── Panel derecho: árbol + resultados ─────────────────────────────
        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                treePanel, resultPanel);
        rightSplit.setResizeWeight(0.60);
        rightSplit.setDividerSize(5);
        rightSplit.setBorder(BorderFactory.createEmptyBorder(6, 3, 6, 6));

        // ── División central ──────────────────────────────────────────────
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                leftPanel, rightSplit);
        mainSplit.setResizeWeight(0.52);
        mainSplit.setDividerSize(6);
        mainSplit.setBorder(BorderFactory.createEmptyBorder());

        add(controls,    BorderLayout.NORTH);
        add(mainSplit,   BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private JLabel buildStatus() {
        JLabel lbl = new JLabel("  Listo. Ingresa una expresión infija y presiona ▶ Convertir");
        lbl.setFont(AppTheme.MONO);
        lbl.setForeground(AppTheme.FG_SECONDARY);
        lbl.setBackground(new Color(0x1A1B1D));
        lbl.setOpaque(true);
        lbl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        lbl.setPreferredSize(new Dimension(0, 26));
        return lbl;
    }

    // ── Conexión de controles ─────────────────────────────────────────────
    private void wireControls() {
        controls.onConvert    (e -> startConversion());
        controls.onPause      (e -> togglePause());
        controls.onStop       (e -> stopConversion());
        controls.onReset      (e -> resetAll());
        controls.onSpeedChange(e -> service.setDelayMs(controls.getDelayMs()));
    }

    private void startConversion() {
        String expr = controls.getExpression();
        if (expr.isBlank()) {
            setStatus("⚠  Escribe una expresión primero.", AppTheme.COLOR_WARN);
            return;
        }

        converting = true;
        paused     = false;
        controls   .setConverting(true);
        controls   .setPaused(false);
        resultPanel.clearLog();
        resultPanel.setInfix(expr);
        tapePanel  .setTokens(new com.converter.service.MathLexer().tokenize(expr));
        outputPanel.reset();
        stackPanel .reset();
        treePanel  .reset();
        service    .setDelayMs(controls.getDelayMs());
        setStatus("▶  Ejecutando Shunting Yard…", AppTheme.COLOR_OK);
        service.startAnimated(expr);
    }

    private void togglePause() {
        if (!converting) return;
        paused = !paused;
        if (paused) { service.pause();  setStatus("⏸  Pausado.", AppTheme.COLOR_WARN); }
        else        { service.resume(); setStatus("▶  Reanudando…", AppTheme.COLOR_OK); }
        controls.setPaused(paused);
    }

    private void stopConversion() {
        service.stop();
        finish("⏹  Detenido.");
    }

    private void resetAll() {
        service.reset();
        tapePanel  .reset();
        outputPanel.reset();
        stackPanel .reset();
        treePanel  .reset();
        resultPanel.clearLog();
        controls   .setConverting(false);
        controls   .setPaused(false);
        converting = false;
        paused     = false;
        setStatus("  Listo. Presiona ▶ Convertir para comenzar.", AppTheme.FG_SECONDARY);
    }

    private void finish(String msg) {
        converting = false;
        paused     = false;
        controls   .setConverting(false);
        controls   .setPaused(false);
        setStatus(msg, AppTheme.COLOR_INFO);
    }

    // ── Observer ──────────────────────────────────────────────────────────
    @Override
    public void onConversionEvent(ConversionEvent e) {
        // Ya estamos en el EDT (proceso de SwingWorker)
        resultPanel.appendLog(e.getMessage());

        switch (e.getType()) {
            case STARTED:
                setStatus("▶  " + e.getMessage(), AppTheme.COLOR_OK);
                break;

            case READ_TOKEN:
                if (e.getCurrentToken() != null)
                    tapePanel.setCurrentIndex(e.getCurrentToken().getIndex());
                setStatus("  " + e.getMessage(), AppTheme.FG_PRIMARY);
                break;

            case NUMBER_OUTPUT:
                outputPanel.setState(e.getOutputState());
                setStatus("  " + e.getMessage(), AppTheme.NUM_COLOR);
                break;

            case OP_PUSH:
                stackPanel.setState(e.getStackState(),
                        e.getCurrentToken() != null ? e.getCurrentToken().getValue() : null,
                        null);
                setStatus("  " + e.getMessage(), AppTheme.OP_COLOR);
                break;

            case OP_POP:
            case CLEANUP_POP:
                stackPanel.setState(e.getStackState(), null,
                        e.getCurrentToken() != null ? e.getCurrentToken().getValue() : null);
                outputPanel.setState(e.getOutputState());
                setStatus("  " + e.getMessage(), AppTheme.ACCENT_ORANGE);
                break;

            case PAREN_PUSH:
                stackPanel.setState(e.getStackState(),
                        "(", null);
                setStatus("  " + e.getMessage(), AppTheme.PAR_COLOR);
                break;

            case PAREN_POP:
                stackPanel.setState(e.getStackState(), null, null);
                outputPanel.setState(e.getOutputState());
                setStatus("  " + e.getMessage(), AppTheme.PAR_COLOR);
                break;

            case TREE_BUILT:
                treePanel.setTree(e.getTree());
                setStatus("  🌳 Árbol construido.", AppTheme.ACCENT_GREEN);
                break;

            case DONE:
                treePanel.setTree(e.getTree());
                resultPanel.setResults(e.getPostfixResult(), e.getPrefixResult());
                finish("✅  Conversión completa — Postfija: " + e.getPostfixResult()
                       + "   |   Prefija: " + e.getPrefixResult());
                break;

            case ERROR:
                finish("❌  " + e.getMessage());
                break;

            case RESET:
                break;
        }
    }

    private void setStatus(String text, Color color) {
        statusLabel.setText("  " + text);
        statusLabel.setForeground(color);
    }
}
