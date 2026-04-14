package com.converter.domain;

import java.awt.Color;

/**
 * CAPA DE DOMINIO — Tipos de tokens en una expresión matemática infija.
 */
public enum MathTokenType {
    NUMBER   ("Número",      new Color(0x6897BB)),
    VARIABLE ("Variable",    new Color(0xA9B7C6)),
    OPERATOR ("Operador",    new Color(0xE8BF6A)),
    LPAREN   ("Paréntesis (", new Color(0xCC99CC)),
    RPAREN   ("Paréntesis )", new Color(0xCC99CC)),
    EOF      ("Fin",         new Color(0x666666));

    private final String displayName;
    private final Color  color;

    MathTokenType(String displayName, Color color) {
        this.displayName = displayName;
        this.color       = color;
    }

    public String getDisplayName() { return displayName; }
    public Color  getColor()       { return color; }
}
