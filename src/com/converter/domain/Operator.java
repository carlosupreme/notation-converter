package com.converter.domain;

/**
 * CAPA DE DOMINIO — Operadores matemáticos soportados.
 *
 * Dos propiedades clave que el Shunting Yard usa para decidir
 * cuándo sacar un operador de la pila:
 *  - precedencia: mayor número = se evalúa antes (*, / antes que +, -)
 *  - asociatividad: LEFT = a+b+c = (a+b)+c, RIGHT = a^b^c = a^(b^c)
 */
public enum Operator {
    ADD("+", 1, Assoc.LEFT,  "Suma"),
    SUB("-", 1, Assoc.LEFT,  "Resta"),
    MUL("*", 2, Assoc.LEFT,  "Multiplicación"),
    DIV("/", 2, Assoc.LEFT,  "División"),
    MOD("%", 2, Assoc.LEFT,  "Módulo"),
    POW("^", 3, Assoc.RIGHT, "Potencia");

    public enum Assoc { LEFT, RIGHT }

    private final String symbol;
    private final int    precedence;
    private final Assoc  assoc;
    private final String name;

    Operator(String symbol, int prec, Assoc assoc, String name) {
        this.symbol     = symbol;
        this.precedence = prec;
        this.assoc      = assoc;
        this.name       = name;
    }

    public String getSymbol()     { return symbol; }
    public int    getPrecedence() { return precedence; }
    public Assoc  getAssoc()      { return assoc; }
    public String getName()       { return name; }

    /** Busca el operador por su símbolo. */
    public static Operator from(String symbol) {
        for (Operator op : values()) {
            if (op.symbol.equals(symbol)) return op;
        }
        throw new IllegalArgumentException("Operador desconocido: " + symbol);
    }

    public static boolean isOperator(String s) {
        for (Operator op : values()) {
            if (op.symbol.equals(s)) return true;
        }
        return false;
    }

    /**
     * Regla de precedencia usada por Shunting Yard:
     * ¿debe o2 (en la pila) salir antes de que o1 (actual) entre?
     */
    public static boolean shouldPop(Operator stackTop, Operator incoming) {
        return stackTop.precedence > incoming.precedence
            || (stackTop.precedence == incoming.precedence
                && incoming.assoc == Assoc.LEFT);
    }
}
