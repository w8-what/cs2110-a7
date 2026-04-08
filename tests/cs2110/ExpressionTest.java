package cs2110;

import cs2110.ast.Expression;
import org.junit.jupiter.api.Test;

/**
 * Contains tests for the `evaluate()`, `substitute()`, and `simplify()` methods
 * for all the `Expression` subclasses.
 */
public class ExpressionTest {
    /*
     * TODO 4.1E-4.3E: Add unit tests to cover the `evaluate()`, `substitute()`, and `simplify()`
     *  definitions in the `Constant`, `Variable`, `BinaryOperation`, and `UnaryOperation`
     *  classes.
     */

    // evaluate()
    @Test
    void evaluateExpressions() throws MalformedExpression {
        ExpressionParser parser = new ExpressionParser();
        Expression expected = parser.parse("1+2*3+4*5+6");
    }


}
