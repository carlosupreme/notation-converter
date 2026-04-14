package com.converter.service;

import com.converter.domain.ExpressionNode;
import com.converter.domain.MathToken;
import com.converter.domain.MathTokenType;
import com.converter.domain.Operator;

import javax.swing.SwingWorker;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * CAPA DE SERVICIO — Algoritmo Shunting Yard animado.
 *
 * Implementa el algoritmo de Dijkstra paso a paso, publicando un
 * ConversionEvent en cada decisión para que la UI lo visualice.
 *
 * Al terminar, construye el árbol de expresión a partir del postfijo,
 * del cual se derivan ambas notaciones (prefija y postfija) por recorrido.
 */
public class ShuntingYardService {

    private final MathLexer lexer = new MathLexer();
    private final List<ConversionListener> listeners = new ArrayList<>();
    private SwingWorker<Void, ConversionEvent> worker;
    private final AtomicBoolean paused = new AtomicBoolean(false);
    private volatile int delayMs = 600;

    // ── Gestión de observadores ───────────────────────────────────────────
    public void addListener(ConversionListener l)    { listeners.add(l); }
    public void removeListener(ConversionListener l) { listeners.remove(l); }
    public void setDelayMs(int ms)  { this.delayMs = Math.max(50, ms); }
    public int  getDelayMs()        { return delayMs; }

    // ── Control ───────────────────────────────────────────────────────────
    public void pause()  { paused.set(true); }
    public void resume() { paused.set(false); }
    public boolean isPaused() { return paused.get(); }

    public void stop() {
        if (worker != null && !worker.isDone()) worker.cancel(true);
        paused.set(false);
    }

    public void reset() {
        stop();
        fire(ConversionEvent.of(ConversionEvent.Type.RESET).msg("Reiniciado").build());
    }

    /** Inicia la conversión animada de la expresión infija. */
    public void startAnimated(String expression) {
        stop();
        paused.set(false);

        final List<MathToken> tokens = lexer.tokenize(expression);

        worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                publish(ConversionEvent.of(ConversionEvent.Type.STARTED)
                        .msg("Iniciando Shunting Yard para: " + expression).build());
                Thread.sleep(500);

                // ── Estado del algoritmo ──────────────────────────────────
                Deque<MathToken> opStack  = new ArrayDeque<>();  // pila de operadores
                List<MathToken>  output   = new ArrayList<>();   // cola de salida (postfija)

                for (MathToken token : tokens) {
                    if (isCancelled()) return null;
                    waitIfPaused();

                    // ── 1. Leer token ─────────────────────────────────────
                    publish(ConversionEvent.of(ConversionEvent.Type.READ_TOKEN)
                            .token(token)
                            .stack(stackNames(opStack))
                            .output(outNames(output))
                            .msg("📖 Leyendo: '" + token.getValue() + "'  ("
                                 + token.getType().getDisplayName() + ")")
                            .build());
                    Thread.sleep(delayMs / 2);

                    // ── 2. Aplicar regla según tipo ───────────────────────
                    switch (token.getType()) {

                        case NUMBER:
                        case VARIABLE:
                            output.add(token);
                            publish(ConversionEvent.of(ConversionEvent.Type.NUMBER_OUTPUT)
                                    .token(token)
                                    .stack(stackNames(opStack))
                                    .output(outNames(output))
                                    .msg("➡ Número/variable '" + token.getValue()
                                         + "' va directo a la salida.")
                                    .build());
                            Thread.sleep(delayMs);
                            break;

                        case OPERATOR:
                            Operator incoming = Operator.from(token.getValue());

                            // Sacar operadores de mayor o igual precedencia (left-assoc)
                            while (!opStack.isEmpty()
                                   && opStack.peek().getType() == MathTokenType.OPERATOR
                                   && Operator.shouldPop(
                                       Operator.from(opStack.peek().getValue()), incoming)) {

                                waitIfPaused();
                                MathToken popped = opStack.pop();
                                output.add(popped);
                                Operator poppedOp = Operator.from(popped.getValue());

                                publish(ConversionEvent.of(ConversionEvent.Type.OP_POP)
                                        .token(popped)
                                        .stack(stackNames(opStack))
                                        .output(outNames(output))
                                        .msg("⬆ Sacando '" + popped.getValue()
                                             + "' (prec=" + poppedOp.getPrecedence() + ")"
                                             + " porque tiene ≥ precedencia que '"
                                             + incoming.getSymbol()
                                             + "' (prec=" + incoming.getPrecedence() + ")")
                                        .build());
                                Thread.sleep(delayMs);
                            }

                            opStack.push(token);
                            publish(ConversionEvent.of(ConversionEvent.Type.OP_PUSH)
                                    .token(token)
                                    .stack(stackNames(opStack))
                                    .output(outNames(output))
                                    .msg("⬇ Empujando '" + incoming.getSymbol()
                                         + "' (" + incoming.getName()
                                         + ", prec=" + incoming.getPrecedence()
                                         + ", asoc=" + incoming.getAssoc() + ") a la pila.")
                                    .build());
                            Thread.sleep(delayMs);
                            break;

                        case LPAREN:
                            opStack.push(token);
                            publish(ConversionEvent.of(ConversionEvent.Type.PAREN_PUSH)
                                    .token(token)
                                    .stack(stackNames(opStack))
                                    .output(outNames(output))
                                    .msg("⬇ '(' empujado a la pila (marca de agrupación).")
                                    .build());
                            Thread.sleep(delayMs);
                            break;

                        case RPAREN:
                            publish(ConversionEvent.of(ConversionEvent.Type.PAREN_POP)
                                    .token(token)
                                    .stack(stackNames(opStack))
                                    .output(outNames(output))
                                    .msg("')' encontrado → sacamos operadores hasta encontrar '('.")
                                    .build());
                            Thread.sleep(delayMs / 2);

                            while (!opStack.isEmpty()
                                   && opStack.peek().getType() != MathTokenType.LPAREN) {
                                waitIfPaused();
                                MathToken popped = opStack.pop();
                                output.add(popped);
                                publish(ConversionEvent.of(ConversionEvent.Type.OP_POP)
                                        .token(popped)
                                        .stack(stackNames(opStack))
                                        .output(outNames(output))
                                        .msg("⬆ Sacando '" + popped.getValue()
                                             + "' de la pila por el ')'")
                                        .build());
                                Thread.sleep(delayMs);
                            }
                            // Descartar el '('
                            if (!opStack.isEmpty()) opStack.pop();
                            publish(ConversionEvent.of(ConversionEvent.Type.PAREN_POP)
                                    .token(token)
                                    .stack(stackNames(opStack))
                                    .output(outNames(output))
                                    .msg("🗑 '(' descartado de la pila (no va a la salida).")
                                    .build());
                            Thread.sleep(delayMs);
                            break;

                        default:
                            break;
                    }
                }

                // ── 3. Vaciar pila al final ───────────────────────────────
                while (!opStack.isEmpty() && !isCancelled()) {
                    waitIfPaused();
                    MathToken popped = opStack.pop();
                    output.add(popped);
                    publish(ConversionEvent.of(ConversionEvent.Type.CLEANUP_POP)
                            .token(popped)
                            .stack(stackNames(opStack))
                            .output(outNames(output))
                            .msg("🏁 Vaciando pila: '" + popped.getValue()
                                 + "' → salida.")
                            .build());
                    Thread.sleep(delayMs);
                }

                if (isCancelled()) return null;

                // ── 4. Construir árbol de expresión desde postfija ────────
                ExpressionNode tree = buildTree(output);
                String postfix = output.stream().map(MathToken::getValue)
                                       .collect(Collectors.joining(" "));
                String prefix  = tree != null
                        ? String.join(" ", tree.preorder())
                        : "(error)";

                publish(ConversionEvent.of(ConversionEvent.Type.TREE_BUILT)
                        .tree(tree)
                        .stack(List.of())
                        .output(outNames(output))
                        .postfix(postfix)
                        .prefix(prefix)
                        .msg("🌳 Árbol construido. Preorden=Prefija | Postorden=Postfija.")
                        .build());
                Thread.sleep(delayMs);

                publish(ConversionEvent.of(ConversionEvent.Type.DONE)
                        .tree(tree)
                        .postfix(postfix)
                        .prefix(prefix)
                        .msg("✅ Conversión completa.")
                        .build());
                return null;
            }

            @Override
            protected void process(List<ConversionEvent> events) {
                events.forEach(ShuntingYardService.this::fire);
            }
        };

        worker.execute();
    }

    // ── Construcción del árbol desde postfija ─────────────────────────────
    private ExpressionNode buildTree(List<MathToken> postfix) {
        Deque<ExpressionNode> stack = new ArrayDeque<>();
        for (MathToken t : postfix) {
            if (t.getType() == MathTokenType.OPERATOR) {
                if (stack.size() < 2) continue;
                ExpressionNode right = stack.pop();
                ExpressionNode left  = stack.pop();
                stack.push(new ExpressionNode(t.getValue(), left, right));
            } else {
                stack.push(new ExpressionNode(t.getValue()));
            }
        }
        return stack.isEmpty() ? null : stack.pop();
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private List<String> stackNames(Deque<MathToken> stack) {
        List<String> names = new ArrayList<>();
        // Iteramos en orden natural de Deque (top primero), luego invertimos
        // para que la lista sea bottom→top (útil para el panel)
        Iterator<MathToken> it = stack.descendingIterator();
        while (it.hasNext()) names.add(it.next().getValue());
        return names;
    }

    private List<String> outNames(List<MathToken> out) {
        List<String> names = new ArrayList<>();
        for (MathToken t : out) names.add(t.getValue());
        return names;
    }

    private void waitIfPaused() throws InterruptedException {
        while (paused.get()) Thread.sleep(50);
    }

    private void fire(ConversionEvent e) {
        for (ConversionListener l : listeners) l.onConversionEvent(e);
    }
}
