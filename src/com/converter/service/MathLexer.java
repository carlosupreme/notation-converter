package com.converter.service;

import com.converter.domain.MathToken;
import com.converter.domain.MathTokenType;
import com.converter.domain.Operator;

import java.util.ArrayList;
import java.util.List;

/**
 * CAPA DE SERVICIO — Tokenizador de expresiones matemáticas infijas.
 *
 * Convierte un String como "3 + 4 * (2 - 1)" en una lista de MathToken.
 * Maneja: enteros, decimales, variables (letras), operadores y paréntesis.
 */
public class MathLexer {

    public List<MathToken> tokenize(String expression) {
        List<MathToken> tokens = new ArrayList<>();
        int i = 0;
        String expr = expression.trim();

        while (i < expr.length()) {
            char c = expr.charAt(i);

            // Ignorar espacios
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            // Número (entero o decimal)
            if (Character.isDigit(c) || (c == '.' && i + 1 < expr.length() && Character.isDigit(expr.charAt(i + 1)))) {
                int start = i;
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    i++;
                }
                tokens.add(new MathToken(MathTokenType.NUMBER, expr.substring(start, i), tokens.size()));
                continue;
            }

            // Variable (letra o secuencia de letras)
            if (Character.isLetter(c)) {
                int start = i;
                while (i < expr.length() && Character.isLetterOrDigit(expr.charAt(i))) {
                    i++;
                }
                tokens.add(new MathToken(MathTokenType.VARIABLE, expr.substring(start, i), tokens.size()));
                continue;
            }

            // Paréntesis
            if (c == '(') {
                tokens.add(new MathToken(MathTokenType.LPAREN, "(", tokens.size()));
                i++;
                continue;
            }
            if (c == ')') {
                tokens.add(new MathToken(MathTokenType.RPAREN, ")", tokens.size()));
                i++;
                continue;
            }

            // Operador de dos caracteres: ** como alias de ^ (para teclados con tecla muerta)
            if (c == '*' && i + 1 < expr.length() && expr.charAt(i + 1) == '*') {
                tokens.add(new MathToken(MathTokenType.OPERATOR, "^", tokens.size()));
                i += 2;
                continue;
            }

            // Operador simple reconocido
            if (Operator.isOperator(String.valueOf(c))) {
                tokens.add(new MathToken(MathTokenType.OPERATOR, String.valueOf(c), tokens.size()));
                i++;
                continue;
            }

            // Carácter desconocido — omitir
            i++;
        }

        return tokens;
    }
}
