package cs2110.ast;

import java.util.function.Function;

/**
 * An operation performed on an arithmetic expression, `arg`, that is represented by the given
 * `symbol` and modeled by the `Function op`.
 */
public record UnaryOperation(Expression arg, char symbol, Function<Integer, Integer> op)
        implements Expression {

    /**
     * This method creates a string representation of the UnaryOperation record.
     * No preconditions, given the class is initialized properly, and has no side effects.
     */
    @Override
    public String infixString() {
        return symbol + arg.infixString();
    }

    /**
     * Evaluates this unary operation by first evaluating its argument, then applying this
     * operation's function to that result.
     * Propagates `UnassignedVariable` from the recursive argument evaluation.
     * Has no side effects.
     */
    @Override
    public int evaluate() throws UnassignedVariable {
        return op.apply(arg.evaluate());
    }

    /**
     * Returns a new unary operation with substitution applied recursively to its argument.
     * Has no side effects.
     */
    @Override
    public Expression substitute(char variable, Expression expr) {
        return new UnaryOperation(arg.substitute(variable, expr), symbol, op);
    }

    /**
     * Simplifies this unary operation by simplifying its argument first, then folding to a single
     * `Constant` if the simplified argument can be evaluated exactly.
     * Has no side effects.
     */
    @Override
    public Expression simplify() {
        Expression simplifiedArg = arg.simplify();

        try {
            // A unary operation on a constant can also be folded to one Constant.
            return new Constant(op.apply(simplifiedArg.evaluate()));
        } catch (UnassignedVariable e) {
            // If a variable remains, keep the unary node around the simplified argument.
            return new UnaryOperation(simplifiedArg, symbol, op);
        }
    }

    /**
     * Returns a unary operation whose argument has been recursively expanded.
     * This is a conservative extension beyond the assignment's required preconditions: it leaves
     * the unary node in place and only delegates distribution work to the argument subtree.
     * Has no side effects.
     */
    @Override
    public Expression expand() {
        return new UnaryOperation(arg.expand(), symbol, op);
    }

    @Override
    public String[] treeStringLinesRecursive() {
        String[] subtreeLines = arg.treeStringLinesRecursive();
        int rows = 2 + subtreeLines.length;
        StringBuilder[] sb = new StringBuilder[rows]; // we'll use StringBuilder to make repeated concatenations more performant
        for (int i = 0; i < rows; i++) {
            sb[i] = new StringBuilder(); // all rows start as empty strings
        }

        // length of bar between root and left subtree root
        int lpad = rootIndex(subtreeLines[0]);
        int rpad = subtreeLines[0].length() - rootIndex(subtreeLines[0]) - 1;
        sb[0].append(" ".repeat(lpad)); // padding for left half of left subtree
        sb[0].append(symbol); // branch down to left subtree
        sb[0].append(" ".repeat(rpad)); // horizontal bar
        sb[1].append(" ".repeat(lpad)); // padding for left half of left subtree
        sb[1].append("│"); // branch down to left subtree
        sb[1].append(" ".repeat(rpad)); // horizontal bar
        for (int i = 2; i < rows; i++) {
            sb[i].append(subtreeLines[i - 2]); // left subtree's rows
        }

        // convert StringBuilder[] array to String[] array
        String[] lines = new String[rows];
        for (int i = 0; i < rows; i++) {
            lines[i] = sb[i].toString();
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
