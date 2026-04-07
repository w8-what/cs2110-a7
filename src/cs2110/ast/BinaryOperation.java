package cs2110.ast;

import java.util.function.BiFunction;

/**
 * An operation performed on two arithmetic expressions, `left` and `right`, that is represented
 * by the given `symbol` and modeled by the `BiFunction op`.
 */
public record BinaryOperation(Expression left, Expression right, char symbol,
                              BiFunction<Integer, Integer, Integer> op) implements Expression {

    /**
     * Returns the fully parenthesized infix representation of this operation.
     * The result consists of the left operand's infix form, one space, this operation's symbol,
     * one space, and the right operand's infix form, all wrapped in parentheses.
     * No preconditions beyond the record invariant and no side effects.
     */
    @Override
    public String infixString() {
        return "(" + left.infixString() + " " + symbol + " " + right.infixString() + ")";
    }

    /**
     * Evaluates this binary operation by evaluating its left and right operands, then applying
     * this operation's `BiFunction` to those two values in order.
     * Propagates `UnassignedVariable` from either recursive evaluation.
     * Has no side effects.
     */
    @Override
    public int evaluate() throws UnassignedVariable {
        return op.apply(left.evaluate(), right.evaluate());
    }

    /**
     * Returns a new binary operation with substitution applied recursively to both operands.
     * Has no side effects.
     */
    @Override
    public Expression substitute(char variable, Expression expr) {
        return new BinaryOperation(left.substitute(variable, expr),
                right.substitute(variable, expr), symbol, op);
    }

    /**
     * Simplifies this operation by simplifying both operands first, then folding the whole node
     * into a single `Constant` when both simplified operands can be evaluated exactly.
     * Has no side effects.
     */
    @Override
    public Expression simplify() {
        Expression simplifiedLeft = left.simplify();
        Expression simplifiedRight = right.simplify();

        try {
            // If both sides became constants, fold this entire subtree into one Constant.
            return new Constant(op.apply(simplifiedLeft.evaluate(), simplifiedRight.evaluate()));
        } catch (UnassignedVariable e) {
            // Otherwise we keep the same operation shape around the simplified children.
            return new BinaryOperation(simplifiedLeft, simplifiedRight, symbol, op);
        }
    }

    /**
     * Expands this binary operation by recursively expanding its operands and then distributing
     * multiplication over any addition or subtraction child expressions.
     * When both operands could distribute, this method gives precedence to distributing the left
     * child first, which matches the assignment's required subtree ordering.
     * Requires that this expression contains no `UnaryOperation`s and uses only `+`, `-`, and `*`.
     * Has no side effects.
     */
    @Override
    public Expression expand() {
        Expression expandedLeft = left.expand();
        Expression expandedRight = right.expand();

        // Only multiplication can trigger distributivity.
        if (symbol != '*') {
            return new BinaryOperation(expandedLeft, expandedRight, symbol, op);
        }

        return expandedLeft.expandMultiply(expandedRight);
    }

    /**
     * Returns the expanded form of the product `this * right`.
     * If this node is an addition or subtraction, multiplication is distributed over its children
     * before considering distribution by the right operand.
     * Requires that both expressions already satisfy `expand()`'s preconditions.
     * Has no side effects.
     */
    @Override
    public Expression expandMultiply(Expression right) {
        if (symbol == '+' || symbol == '-') {
            // Give the left operand the first chance to distribute, per the assignment spec.
            return new BinaryOperation(left.expandMultiply(right),
                    this.right.expandMultiply(right), symbol, op);
        }
        return Expression.super.expandMultiply(right);
    }

    /**
     * Returns the expanded form of the product `left * this` after `left` has already declined
     * to distribute first.
     * If this node is an addition or subtraction, multiplication is distributed over its children.
     * Requires that both expressions already satisfy `expand()`'s preconditions.
     * Has no side effects.
     */
    @Override
    public Expression expandMultiplyFromLeft(Expression left) {
        if (symbol == '+' || symbol == '-') {
            // If the left side did not distribute, distribute across this side instead.
            return new BinaryOperation(left.expandMultiply(this.left),
                    left.expandMultiply(right), symbol, op);
        }
        return Expression.super.expandMultiplyFromLeft(left);
    }

    @Override
    public String[] treeStringLinesRecursive() {
        String[] leftLines = left.treeStringLinesRecursive();   // left subtree String
        String[] rightLines = right.treeStringLinesRecursive(); // right subtree String
        int rows = 2 + Math.max(leftLines.length, rightLines.length);
        StringBuilder[] sb = new StringBuilder[rows]; // we'll use StringBuilder to make repeated concatenations more performant
        for (int i = 0; i < rows; i++) {
            sb[i] = new StringBuilder(); // all rows start as empty strings
        }

        sb[1].append(" ".repeat(rootIndex(leftLines[0]))); // padding for left half of left subtree
        sb[1].append("┌"); // branch down to left subtree
        sb[1].append("─".repeat(leftLines[0].length() - rootIndex(leftLines[0]) - 1)); // horizontal bar
        sb[1].append("┴"); // branch up to root, both subtrees
        sb[0].append(" ".repeat(sb[1].length() - 1)); // left padding
        sb[0].append(symbol);
        for (int i = 0; i < leftLines.length; i++) {
            sb[i + 2].append(leftLines[i]); // left subtree's rows
            sb[i + 2].append(" "); // right padding
        }
        for (int j = leftLines.length + 2; j < rows; j++) {
            sb[j].append(" ".repeat(sb[0].length()));
        }

        sb[1].append("─".repeat(rootIndex(rightLines[0]))); // horizontal bar
        sb[1].append("┐"); // branch down to right subtree
        sb[1].append(" ".repeat(rightLines[0].length() - rootIndex(rightLines[0]) - 1)); // right padding
        sb[0].append(" ".repeat(sb[1].length() - sb[0].length())); // right padding
        for (int i = 0; i < rightLines.length; i++) {
            sb[i + 2].append(rightLines[i]); // right subtree's rows
        }
        for (int j = rightLines.length + 2; j < rows; j++) {
            sb[j].append(" ".repeat(rightLines[0].length()));
        }

        // convert StringBuilder[] array to String[] array
        String[] lines = new String[rows];
        int length = sb[0].toString().length();
        for (int i = 0; i < rows; i++) {
            lines[i] = sb[i].toString();
            assert length == lines[i].length();
        }
        return lines;
    }

    /**
     * Returns the index of the rootIndex of the String excluding its leading and trailing spaces.
     * Used to determine where to position the parent connection for the subtree root.
     */
    private static int rootIndex(String s) {
        int i = 0;
        /* Loop invariant: s[..i) = ' ' */
        while (i < s.length() && s.charAt(i) == ' ') {
            i++;
        }
        return i;
    }
}
