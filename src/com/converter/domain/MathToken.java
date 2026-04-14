package com.converter.domain;

/**
 * CAPA DE DOMINIO — Un token dentro de una expresión matemática.
 * Inmutable: una vez reconocido, no cambia.
 */
public final class MathToken {

    private final MathTokenType type;
    private final String        value;
    private final int           index; // posición en la expresión original

    public MathToken(MathTokenType type, String value, int index) {
        this.type  = type;
        this.value = value;
        this.index = index;
    }

    public MathTokenType getType()  { return type; }
    public String        getValue() { return value; }
    public int           getIndex() { return index; }

    @Override public String toString() { return value; }
}
