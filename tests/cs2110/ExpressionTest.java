package cs2110;

import static cs2110.ExpressionParser.ADDITION;
import static cs2110.ExpressionParser.MULTIPLICATION;
import static cs2110.ExpressionParser.NEGATION;
import static cs2110.ExpressionParser.SUBTRACTION;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import cs2110.ast.BinaryOperation;
import cs2110.ast.Constant;
import cs2110.ast.Expression;
import cs2110.ast.UnaryOperation;
import cs2110.ast.UnassignedVariable;
import cs2110.ast.Variable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Contains tests for the `evaluate()`, `substitute()`, and `simplify()` methods
 * for all the `Expression` subclasses.
 */
public class ExpressionTest {

    /**
     * Helper method to return a BinaryOperation representing the addition of the given `left` and
     * `right` operands.
     */
    public Expression addExpr(Expression left, Expression right) {
        return new BinaryOperation(left, right, '+', ADDITION);
    }

    /**
     * Helper method to return a BinaryOperation representing the subtraction of the given `left`
     * and `right` operands.
     */
    public Expression subtractExpr(Expression left, Expression right) {
        return new BinaryOperation(left, right, '-', SUBTRACTION);
    }

    /**
     * Helper method to return a BinaryOperation representing the multiplication of the given
     * `left` and `right` operands.
     */
    public Expression multExpr(Expression left, Expression right) {
        return new BinaryOperation(left, right, '*', MULTIPLICATION);
    }

    /**
     * Helper method to return a UnaryOperation representing the negation of the given `arg`.
     */
    public Expression negExpr(Expression arg) {
        return new UnaryOperation(arg, '-', NEGATION);
    }

    @DisplayName("WHEN evaluate() is called on a Constant, THEN it returns that constant's "
            + "stored value.")
    @Test
    void testEvaluateConstant() throws UnassignedVariable {
        assertEquals(2110, new Constant(2110).evaluate());
        assertEquals(-8, new Constant(-8).evaluate());
    }

    @DisplayName("WHEN evaluate() is called on a constant-only expression tree, THEN the result "
            + "matches the recursive arithmetic encoded by the AST.")
    @Test
    void testEvaluateConstantOnlyTree() throws MalformedExpression, UnassignedVariable {
        Expression expr = ExpressionParser.parse("-(3+4*5)");
        assertEquals(-23, expr.evaluate());
    }

    @DisplayName("WHEN evaluate() is called on a Variable or an expression containing one, THEN "
            + "it throws UnassignedVariable.")
    @Test
    void testEvaluateThrowsForVariables() throws MalformedExpression {
        try {
            new Variable('x').evaluate();
            fail("Expected evaluate() on a Variable to throw UnassignedVariable.");
        } catch (UnassignedVariable e) {
            // Expected exception.
        }

        try {
            ExpressionParser.parse("2*x+3").evaluate();
            fail("Expected evaluate() on an expression with a Variable to throw "
                    + "UnassignedVariable.");
        } catch (UnassignedVariable e) {
            // Expected exception.
        }
    }

    @DisplayName("WHEN substitute() is called on a Constant, THEN the constant is unchanged.")
    @Test
    void testSubstituteLeavesConstantUnchanged() {
        Expression expected = new Constant(9);
        Expression actual = new Constant(9).substitute('x', new Constant(4));
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN substitute() is called on a Variable, THEN it replaces matching names and "
            + "leaves non-matching names unchanged.")
    @Test
    void testSubstituteVariable() throws MalformedExpression {
        Expression replacement = ExpressionParser.parse("y+2");
        assertEquals(replacement, new Variable('x').substitute('x', replacement));
        assertEquals(new Variable('z'), new Variable('z').substitute('x', replacement));
    }

    @DisplayName("WHEN substitute() is called on a composite tree, THEN substitution is applied "
            + "recursively to every occurrence in binary and unary subexpressions.")
    @Test
    void testSubstituteRecursively() throws MalformedExpression {
        Expression original = ExpressionParser.parse("x*(y+2)+-x");
        Expression replacement = ExpressionParser.parse("a+3");
        Expression expected = addExpr(multExpr(addExpr(new Variable('a'), new Constant(3)),
                        addExpr(new Variable('y'), new Constant(2))),
                negExpr(addExpr(new Variable('a'), new Constant(3))));

        assertEquals(expected, original.substitute('x', replacement));
    }

    @DisplayName("WHEN substitute() inserts an expression, THEN the inserted expression is not "
            + "simplified automatically.")
    @Test
    void testSubstituteDoesNotSimplify() throws MalformedExpression {
        Expression original = ExpressionParser.parse("x+1");
        Expression replacement = ExpressionParser.parse("2+3");
        Expression expected = addExpr(addExpr(new Constant(2), new Constant(3)),
                new Constant(1));

        assertEquals(expected, original.substitute('x', replacement));
    }

    @DisplayName("WHEN simplify() is called on Constants and Variables, THEN they are returned "
            + "unchanged.")
    @Test
    void testSimplifyLeavesLeafExpressionsUnchanged() {
        assertEquals(new Constant(14), new Constant(14).simplify());
        assertEquals(new Variable('k'), new Variable('k').simplify());
    }

    @DisplayName("WHEN simplify() is called on a unary operation with a constant argument, THEN "
            + "the operation is constant-folded into one Constant.")
    @Test
    void testSimplifyUnaryConstantFolds() throws MalformedExpression {
        Expression expr = ExpressionParser.parse("-(3+4)");
        assertEquals(new Constant(-7), expr.simplify());
    }

    @DisplayName("WHEN simplify() is called on a unary operation whose simplified argument still "
            + "contains a Variable, THEN the unary node remains in the tree.")
    @Test
    void testSimplifyUnaryWithVariableStaysUnary() throws MalformedExpression {
        Expression expr = ExpressionParser.parse("-(x+1)");
        Expression expected = negExpr(addExpr(new Variable('x'), new Constant(1)));
        assertEquals(expected, expr.simplify());
    }

    @DisplayName("WHEN simplify() is called on a binary operation with constant-only children, "
            + "THEN the operation is folded into one Constant.")
    @Test
    void testSimplifyBinaryConstantFolds() throws MalformedExpression {
        Expression expr = ExpressionParser.parse("(2+3)*(4-1)");
        assertEquals(new Constant(15), expr.simplify());
    }

    @DisplayName("WHEN simplify() is called on an expression with mixed constant and variable "
            + "subtrees, THEN only fully constant subexpressions are folded.")
    @Test
    void testSimplifyPartiallyConstantExpression() throws MalformedExpression {
        Expression expr = ExpressionParser.parse("x*(3+7)");
        Expression expected = multExpr(new Variable('x'), new Constant(10));
        assertEquals(expected, expr.simplify());
    }

    @DisplayName("WHEN simplify() is called on a larger expression tree, THEN constant folding is "
            + "applied recursively at every possible subtree.")
    @Test
    void testSimplifyRecursivelyAcrossTree() throws MalformedExpression {
        Expression expr = ExpressionParser.parse("(x+(2*3))*(4-1)");
        Expression expected = multExpr(addExpr(new Variable('x'), new Constant(6)),
                new Constant(3));
        assertEquals(expected, expr.simplify());
    }
}
