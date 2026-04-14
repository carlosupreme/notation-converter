package com.converter.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * CAPA DE DOMINIO — Nodo de un árbol de expresión binario.
 *
 * El mismo árbol produce las tres notaciones según el orden de recorrido:
 *   - Inorden   (L, Raíz, R) → infija
 *   - Preorden  (Raíz, L, R) → PREFIJA  (notación polaca)
 *   - Postorden (L, R, Raíz) → POSTFIJA (notación polaca inversa)
 */
public final class ExpressionNode {

    private final String         value;
    private final boolean        isOperator;
    private final ExpressionNode left;
    private final ExpressionNode right;

    /** Constructor para nodo hoja (número o variable). */
    public ExpressionNode(String value) {
        this.value      = value;
        this.isOperator = false;
        this.left       = null;
        this.right      = null;
    }

    /** Constructor para nodo operador (nodo interno). */
    public ExpressionNode(String operator, ExpressionNode left, ExpressionNode right) {
        this.value      = operator;
        this.isOperator = true;
        this.left       = left;
        this.right      = right;
    }

    // ── Recorridos del árbol ──────────────────────────────────────────────

    /** Preorden: Raíz → Izq → Der → NOTACIÓN PREFIJA */
    public List<String> preorder() {
        List<String> result = new ArrayList<>();
        preorderHelper(this, result);
        return result;
    }

    /** Postorden: Izq → Der → Raíz → NOTACIÓN POSTFIJA */
    public List<String> postorder() {
        List<String> result = new ArrayList<>();
        postorderHelper(this, result);
        return result;
    }

    /** Inorden: Izq → Raíz → Der → NOTACIÓN INFIJA */
    public List<String> inorder() {
        List<String> result = new ArrayList<>();
        inorderHelper(this, result);
        return result;
    }

    private void preorderHelper(ExpressionNode node, List<String> out) {
        if (node == null) return;
        out.add(node.value);
        preorderHelper(node.left, out);
        preorderHelper(node.right, out);
    }

    private void postorderHelper(ExpressionNode node, List<String> out) {
        if (node == null) return;
        postorderHelper(node.left, out);
        postorderHelper(node.right, out);
        out.add(node.value);
    }

    private void inorderHelper(ExpressionNode node, List<String> out) {
        if (node == null) return;
        if (node.isOperator) out.add("(");
        inorderHelper(node.left, out);
        out.add(node.value);
        inorderHelper(node.right, out);
        if (node.isOperator) out.add(")");
    }

    // ── Getters ───────────────────────────────────────────────────────────
    public String         getValue()     { return value; }
    public boolean        isOperator()   { return isOperator; }
    public ExpressionNode getLeft()      { return left; }
    public ExpressionNode getRight()     { return right; }
}
