package com.converter.service;

import com.converter.domain.ExpressionNode;
import com.converter.domain.MathToken;

import java.util.List;

/**
 * CAPA DE SERVICIO — Evento publicado durante el análisis Shunting Yard.
 *
 * Cada evento lleva un snapshot completo del estado para que la UI pueda
 * reconstruir la visualización sin referencias a objetos mutables.
 */
public class ConversionEvent {

    public enum Type {
        STARTED,
        READ_TOKEN,      // Se lee el siguiente token de la entrada
        NUMBER_OUTPUT,   // Número/variable → directo a la cola de salida
        OP_PUSH,         // Operador empujado a la pila
        OP_POP,          // Operador sacado de la pila → cola de salida
        PAREN_PUSH,      // '(' empujado a la pila
        PAREN_POP,       // ')' → vaciado hasta '('
        CLEANUP_POP,     // Vaciando pila al final
        TREE_BUILT,      // Árbol de expresión construido
        DONE,
        ERROR,
        RESET
    }

    private final Type             type;
    private final MathToken        currentToken;   // token procesado ahora
    private final List<String>     stackState;     // snapshot pila (bottom→top)
    private final List<String>     outputState;    // snapshot cola de salida
    private final String           message;        // explicación en lenguaje natural
    private final ExpressionNode   tree;           // solo en TREE_BUILT / DONE
    private final String           postfixResult;
    private final String           prefixResult;

    private ConversionEvent(Builder b) {
        this.type          = b.type;
        this.currentToken  = b.currentToken;
        this.stackState    = b.stackState   != null ? List.copyOf(b.stackState)  : List.of();
        this.outputState   = b.outputState  != null ? List.copyOf(b.outputState) : List.of();
        this.message       = b.message;
        this.tree          = b.tree;
        this.postfixResult = b.postfixResult;
        this.prefixResult  = b.prefixResult;
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public Type           getType()          { return type; }
    public MathToken      getCurrentToken()  { return currentToken; }
    public List<String>   getStackState()    { return stackState; }
    public List<String>   getOutputState()   { return outputState; }
    public String         getMessage()       { return message; }
    public ExpressionNode getTree()          { return tree; }
    public String         getPostfixResult() { return postfixResult; }
    public String         getPrefixResult()  { return prefixResult; }

    // ── Builder ───────────────────────────────────────────────────────────
    public static Builder of(Type type) { return new Builder(type); }

    public static class Builder {
        private final Type type;
        private MathToken      currentToken;
        private List<String>   stackState;
        private List<String>   outputState;
        private String         message       = "";
        private ExpressionNode tree;
        private String         postfixResult = "";
        private String         prefixResult  = "";

        Builder(Type type) { this.type = type; }

        public Builder token (MathToken t)      { currentToken  = t;  return this; }
        public Builder stack (List<String> s)   { stackState    = s;  return this; }
        public Builder output(List<String> o)   { outputState   = o;  return this; }
        public Builder msg   (String m)         { message       = m;  return this; }
        public Builder tree  (ExpressionNode n) { tree          = n;  return this; }
        public Builder postfix(String p)        { postfixResult = p;  return this; }
        public Builder prefix (String p)        { prefixResult  = p;  return this; }
        public ConversionEvent build()          { return new ConversionEvent(this); }
    }
}
