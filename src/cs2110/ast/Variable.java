package cs2110.ast;

/**
 * An expression representing a variable with a given name.
 */
public record Variable(char name) implements Expression {

    /** Constructs a variable with the given `name`. Requires that `name` is a lower-case
     *  Latin character.
     */
    public Variable {
        assert 'a' <= name && name <= 'z';
    }
    /* The above is special syntax that we use to insert defensive programming assertions into a
     * record class constructor. */

    /**
     * This method creates a string representation of the Variable record.
     * No preconditions, given the class is initialized properly, and has no side effects.
     */
    @Override
    public String infixString() {
        return String.valueOf(name);
    }

    /**
     * Throws `UnassignedVariable`, since a variable cannot be evaluated to a specific `int`
     * without first being replaced by another expression.
     * No side effects.
     */
    @Override
    public int evaluate() throws UnassignedVariable {
        throw new UnassignedVariable();
    }

    /**
     * Returns `expr` when this variable's name matches `variable`; otherwise returns this
     * variable unchanged.
     * No side effects.
     */
    @Override
    public Expression substitute(char variable, Expression expr) {
        if (name == variable) {
            return expr;
        }
        return this;
    }

    /**
     * Returns this variable unchanged, since variables cannot be simplified by constant folding.
     * No additional preconditions and no side effects.
     */
    @Override
    public Expression simplify() {
        return this;
    }

    /**
     * Returns itself, as variables cannot be expanded.
     */
    @Override
    public Expression expand() {
        return this;
    }

    @Override
    public String[] treeStringLinesRecursive() {
        return new String[]{Character.toString(name)};
    }
}
