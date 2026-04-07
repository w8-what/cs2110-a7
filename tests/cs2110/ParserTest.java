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
import cs2110.ast.Variable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Contains tests for the `ExpressionParser.parse()` method.
 */
public class ParserTest {

    /**
     * Helper method to return a BinaryOperation representing the addition of the given `left` and
     * `right` operands.
     */
    public Expression addExpr(Expression left, Expression right) {
        return new BinaryOperation(left, right, '+', ADDITION);
    }

    /**
     *  Helper method to return a BinaryOperation representing the multiplication of the given
     *  `left` and `right` operands.
     */
    public Expression multExpr(Expression left, Expression right) {
        return new BinaryOperation(left, right, '*', MULTIPLICATION);
    }

    /**
     * Helper method to return a BinaryOperation representing the subtraction of the given `left`
     * and `right` operands.
     */
    public Expression subtractExpr(Expression left, Expression right) {
        return new BinaryOperation(left, right, '-', SUBTRACTION);
    }

    /**
     * Helper method to return a UnaryOperation representing the negation of the given `arg`.
     */
    public Expression negExpr(Expression arg) {
        return new UnaryOperation(arg, '-', NEGATION);
    }

    @DisplayName("WHEN an expression consists of a just a single-digit, THEN it is parsed "
            + "correctly to a Constant expression with the correct value.")
    @Test
    void testDigit() throws MalformedExpression {
        Expression expected = new Constant(0);
        Expression actual = ExpressionParser.parse("0");
        assertEquals(expected, actual);

        expected = new Constant(1);
        actual = ExpressionParser.parse("1");
        assertEquals(expected, actual);

        expected = new Constant(5);
        actual = ExpressionParser.parse("5");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN an expression consists of a single lowercase letter, THEN it is parsed "
            + "correctly to a Variable expression with the matching name.")
    @Test
    void testVariable() throws MalformedExpression {
        Expression expected = new Variable('x');
        Expression actual = ExpressionParser.parse("x");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse an expression containing one addition operation applied to two "
            + "single-digit operands, THEN a BinaryOperation expression is returned that contains "
            + "the correct symbol, operation BiFunction, and operands (in the correct order).")
    @Test
    void testAddConstants() throws MalformedExpression {
        Expression expected = addExpr(new Constant(2), new Constant(3));
        Expression actual = ExpressionParser.parse("2+3");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse an expression containing one multiplication operation applied to "
            + "two single-digit operands, THEN a BinaryOperation expression is returned that "
            + "contains the correct symbol, operation BiFunction, and operands (in the correct "
            + "order).")
    @Test
    void testMultiplyConstants() throws MalformedExpression {
        Expression expected = multExpr(new Constant(2), new Constant(3));
        Expression actual = ExpressionParser.parse("2*3");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse an expression containing addition followed by multiplication, THEN "
            + "the multiplication sub-expression appears as the right operand of the addition "
            + "operation.")
    @Test
    void testMultiplicationAfterAddition() throws MalformedExpression {
        Expression expected = addExpr(new Constant(1), multExpr(new Constant(2), new Constant(3)));
        Expression actual = ExpressionParser.parse("1+2*3");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse the expression \"2*(3+4)\", THEN the addition BinaryOperation "
            + "appears the right operand of the multiplication BinaryOperation.")
    @Test
    void testAddParensAfterMult() throws MalformedExpression {
        Expression expected = multExpr(new Constant(2), addExpr(new Constant(3), new Constant(4)));
        Expression actual = ExpressionParser.parse("2*(3+4)");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse an expression containing nested parentheses and repeated "
            + "operators of the same precedence, THEN the resulting AST respects left "
            + "associativity and parenthesized grouping.")
    @Test
    void testNestedParenthesesAndLeftAssociativity() throws MalformedExpression {
        Expression expected = multExpr(addExpr(new Constant(1), new Constant(2)),
                addExpr(new Constant(3), new Constant(4)));
        Expression actual = ExpressionParser.parse("(1+2)*(3+4)");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse an expression containing variables and multi-digit constants, "
            + "THEN the variable and constant nodes appear in the correct places.")
    @Test
    void testVariablesAndMultiDigitConstants() throws MalformedExpression {
        Expression expected = addExpr(new Variable('x'), multExpr(new Constant(12),
                new Variable('y')));
        Expression actual = ExpressionParser.parse("x+12*y");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse an expression containing only a multi-digit constant, THEN the "
            + "entire digit sequence becomes one Constant node.")
    @Test
    void testMultiDigitConstant() throws MalformedExpression {
        Expression expected = new Constant(2110);
        Expression actual = ExpressionParser.parse("2110");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse an expression containing whitespace, subtraction, and unary "
            + "negation, THEN whitespace is ignored and the AST reflects the intended structure.")
    @Test
    void testWhitespaceSubtractionAndNegation() throws MalformedExpression {
        Expression expected = subtractExpr(negExpr(new Variable('a')),
                multExpr(new Constant(5), negExpr(new Constant(3))));
        Expression actual = ExpressionParser.parse(" -a - 5 * -3 ");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse an expression containing subtraction followed by addition, THEN "
            + "the AST reflects that these operators are jointly left associative.")
    @Test
    void testAdditionAndSubtractionAreLeftAssociative() throws MalformedExpression {
        Expression expected = addExpr(subtractExpr(new Constant(10), new Constant(2)),
                new Constant(1));
        Expression actual = ExpressionParser.parse("10-2+1");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse an expression containing repeated subtraction, THEN the leftmost "
            + "subtraction is evaluated first.")
    @Test
    void testSubtractionIsLeftAssociative() throws MalformedExpression {
        Expression expected = subtractExpr(subtractExpr(new Constant(10), new Constant(2)),
                new Constant(1));
        Expression actual = ExpressionParser.parse("10-2-1");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse a negated constant, THEN the AST uses UnaryOperation on a "
            + "non-negative Constant rather than a negative Constant node.")
    @Test
    void testNegativeConstantUsesUnaryNegation() throws MalformedExpression {
        Expression expected = negExpr(new Constant(32));
        Expression actual = ExpressionParser.parse("-32");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse a negated parenthesized expression, THEN the unary negation node "
            + "appears above the grouped subexpression.")
    @Test
    void testNegatedParenthesizedExpression() throws MalformedExpression {
        Expression expected = negExpr(addExpr(new Variable('a'), new Constant(5)));
        Expression actual = ExpressionParser.parse("-(a+5)");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN we parse an expression where unary negation appears before a multiplied "
            + "operand, THEN negation binds more tightly than multiplication.")
    @Test
    void testNegationHasHigherPrecedenceThanMultiplication() throws MalformedExpression {
        Expression expected = multExpr(negExpr(new Variable('a')), new Variable('b'));
        Expression actual = ExpressionParser.parse("-a*b");
        assertEquals(expected, actual);
    }

    @DisplayName("WHEN a malformed expression is empty or contains only whitespace, THEN "
            + "parse() throws MalformedExpression.")
    @Test
    void testEmptyExpressionThrows() {
        try {
            ExpressionParser.parse("");
            fail("Expected a MalformedExpression for an empty expression.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }

        try {
            ExpressionParser.parse("   \t");
            fail("Expected a MalformedExpression for a whitespace-only expression.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }
    }

    @DisplayName("WHEN a malformed expression contains an invalid character, THEN parse() "
            + "throws MalformedExpression.")
    @Test
    void testInvalidCharacterThrows() {
        try {
            ExpressionParser.parse("3&4");
            fail("Expected a MalformedExpression for an invalid character.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }
    }

    @DisplayName("WHEN whitespace appears between digits of what would otherwise be a multi-digit "
            + "constant, THEN parse() throws MalformedExpression.")
    @Test
    void testWhitespaceBetweenDigitsThrows() {
        try {
            ExpressionParser.parse("1 + 2 3");
            fail("Expected a MalformedExpression for whitespace between digits.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }
    }

    @DisplayName("WHEN parentheses are mismatched, THEN parse() throws MalformedExpression.")
    @Test
    void testMismatchedParenthesesThrow() {
        try {
            ExpressionParser.parse("(3+4");
            fail("Expected a MalformedExpression for an extra opening parenthesis.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }

        try {
            ExpressionParser.parse("3+4)");
            fail("Expected a MalformedExpression for an extra closing parenthesis.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }
    }

    @DisplayName("WHEN multiple lowercase letters appear without operators between them, THEN "
            + "parse() throws MalformedExpression because multi-character variable names are not "
            + "allowed.")
    @Test
    void testMultiCharacterVariableNameThrows() {
        try {
            ExpressionParser.parse("xy");
            fail("Expected a MalformedExpression for adjacent variables.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }

        try {
            ExpressionParser.parse("abc+1");
            fail("Expected a MalformedExpression for a multi-character variable name.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }
    }

    @DisplayName("WHEN an operator appears where an operand is expected, THEN parse() throws "
            + "MalformedExpression.")
    @Test
    void testExpectedOperandThrows() {
        try {
            ExpressionParser.parse("+6");
            fail("Expected a MalformedExpression for a leading binary operator.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }

        try {
            ExpressionParser.parse("3++4");
            fail("Expected a MalformedExpression for two consecutive operators.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }

        try {
            ExpressionParser.parse("3*(+2)");
            fail("Expected a MalformedExpression when '+' appears where an operand is expected.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }
    }

    @DisplayName("WHEN an operand appears where an operator is expected or the expression ends "
            + "with an operator, THEN parse() throws MalformedExpression.")
    @Test
    void testExpectedOperatorOrTrailingOperatorThrows() {
        try {
            ExpressionParser.parse("3x");
            fail("Expected a MalformedExpression for adjacent operands.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }

        try {
            ExpressionParser.parse("3(4+5)");
            fail("Expected a MalformedExpression for missing operator before '('.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }

        try {
            ExpressionParser.parse("3+");
            fail("Expected a MalformedExpression for an expression ending with an operator.");
        } catch (MalformedExpression e) {
            // Expected exception.
        }
    }
}
