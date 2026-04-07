package cs2110.ast;

/**
 * An expression representing a fixed int value.
 */
public record Constant(int value) implements Expression {

    /**
     * Returns this constant's stored value.
     * No additional preconditions and no side effects.
     */
    @Override
    public int evaluate() {
        return value;
    }

    /**
     * Returns this constant unchanged, since constants do not contain variables to replace.
     * No additional preconditions and no side effects.
     */
    @Override
    public Expression substitute(char variable, Expression expr) {
        return this;
    }

    /**
     * Returns this constant unchanged, since it is already fully simplified.
     * No additional preconditions and no side effects.
     */
    @Override
    public Expression simplify() {
        return this;
    }

    /**
     * This method creates a string representation of the Constant record.
     * No preconditions, given the class is initialized properly, and has no side effects.
     */
    @Override
    public String infixString() {
        return Integer.toString(value);
    }

    /**
     * Returns itself; a constant cannot be expanded.
     */
    @Override
    public Expression expand() {
        return this;
    }

    @Override
    public String[] treeStringLinesRecursive() {
        return new String[]{Integer.toString(value)};
    }
}

