package cs2110;

import cs2110.ast.Constant;
import cs2110.ast.Expression;
import cs2110.ast.BinaryOperation;
import cs2110.ast.UnaryOperation;
import cs2110.ast.Variable;
import cs2110.lib.LinkedStack;
import cs2110.lib.Stack;
import java.util.Scanner;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Provides a `parse()` utility method to convert expression Strings into ASTs of type `Expression`.
 */
public class ExpressionParser {

    /** Models the addition operation on integers. */
    public static BiFunction<Integer, Integer, Integer> ADDITION = (x,y) -> x + y;

    /** Models the subtraction operation on integers. */
    public static BiFunction<Integer, Integer, Integer> SUBTRACTION = (x,y) -> x - y;

    /** Models the multiplication operation on integers. */
    public static BiFunction<Integer, Integer, Integer> MULTIPLICATION = (x,y) -> x * y;

    /** Models the negation operation on integers. */
    public static Function<Integer, Integer> NEGATION = x -> -1 * x;

    /**
     * Constructs and returns an AST corresponding to the given `expr`ession String.
     * Throws `MalformedExpression` to indicate that the expression String was not well-formed.
     * A well-formed expression String will contain only digits, lowercase Latin characters,
     * whitespace characters, and the symbols '(', ')', '+', '-', and '*' in an order that gives
     * a valid mathematical expression.
     */
    public static Expression parse(String expr) throws MalformedExpression {
        validateExpression(expr);

        Stack<Expression> operands = new LinkedStack<>();
        Stack<Character> operators = new LinkedStack<>();
        boolean expectingOperand = true;

        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);

            if (Character.isWhitespace(c)) {
                // Most whitespace is ignored by the parser.
                continue;
            }

            if (c == '(') {
                // Parentheses defer simplification until the matching ')' is encountered.
                operators.push('(');
                expectingOperand = true;
            } else if (c == '*') {
                while (!operators.isEmpty() && operators.peek() != '('
                        && precedence(operators.peek()) >= precedence(c)) {
                    oneStepSimplify(operands, operators);
                }
                operators.push('*');
                expectingOperand = true;
            } else if (c == '+' || c == '-') {
                if (c == '-' && expectingOperand) {
                    // Internally, '~' marks unary negation so it can share the operators stack.
                    operators.push('~');
                } else {
                    while (!operators.isEmpty() && operators.peek() != '('
                            && precedence(operators.peek()) >= precedence(c)) {
                        oneStepSimplify(operands, operators);
                    }
                    operators.push(c);
                    expectingOperand = true;
                }
            } else if (c == ')') {
                // Reduce everything inside the matching pair of parentheses first.
                while (operators.peek() != '(') {
                    oneStepSimplify(operands, operators);
                }
                operators.pop();
                expectingOperand = false;
            } else if (Character.isDigit(c)) {
                int value = 0;
                // Read the full run of digits so multi-digit constants become one node.
                while (i < expr.length() && Character.isDigit(expr.charAt(i))) {
                    value = value * 10 + (expr.charAt(i) - '0');
                    i++;
                }
                i--;
                operands.push(new Constant(value));
                expectingOperand = false;
            } else {
                // Any remaining valid non-whitespace character must be a variable name.
                operands.push(new Variable(c));
                expectingOperand = false;
            }
        }

        while (!operators.isEmpty()) {
            oneStepSimplify(operands, operators);
        }

        return operands.pop();
    }

    /**
     * Throws `MalformedExpression` if `expr` violates any of the assignment's syntax rules.
     * Performs four checks:
     * `1)` empty or essentially empty expressions, `2)` invalid characters,
     * `3)` mismatched parentheses, and `4)` malformed operator/operand ordering.
     * No side effects.
     */
    private static void validateExpression(String expr) throws MalformedExpression {
        // Check 1: expressions must contain at least one constant literal or variable.
        boolean hasOperand = false;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (Character.isDigit(c) || isLowercaseLetter(c)) {
                hasOperand = true;
            }
        }
        if (!hasOperand) {
            throw new MalformedExpression("expression is empty or contains no operands");
        }

        // Check 2: reject any character outside the allowed expression alphabet.
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (!Character.isWhitespace(c) && !Character.isDigit(c) && !isLowercaseLetter(c)
                    && c != '+' && c != '-' && c != '*' && c != '(' && c != ')') {
                throw new MalformedExpression("invalid character: '" + c + "'");
            }
        }

        // Check 3: verify that parentheses are balanced and properly ordered.
        int balance = 0;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '(') {
                balance++;
            } else if (c == ')') {
                balance--;
                if (balance < 0) {
                    throw new MalformedExpression("mismatched parentheses: extra ')'");
                }
            }
        }
        if (balance > 0) {
            throw new MalformedExpression("mismatched parentheses: extra '('");
        }

        // Check 4: walk the non-whitespace tokens and enforce infix expression order.
        boolean expectingOperand = true;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (Character.isWhitespace(c)) {
                continue;
            }

            if (expectingOperand) {
                if (c == '(' || c == '-') {
                    continue;
                }
                if (Character.isDigit(c)) {
                    while (i + 1 < expr.length() && Character.isDigit(expr.charAt(i + 1))) {
                        i++;
                    }
                    expectingOperand = false;
                } else if (isLowercaseLetter(c)) {
                    expectingOperand = false;
                } else {
                    throw new MalformedExpression("expected operand, got '" + c + "'");
                }
            } else {
                if (c == '+' || c == '-' || c == '*') {
                    expectingOperand = true;
                } else if (c == ')') {
                    expectingOperand = false;
                } else {
                    throw new MalformedExpression("expected operator, got '" + c + "'");
                }
            }
        }

        if (expectingOperand) {
            throw new MalformedExpression("expression ends with an operator");
        }
    }

    /**
     * Helper method that partially simplifies the expression by `pop()`ping one operator from the
     * `operators` stack and then simplifying either one or two operand Expressions from the
     * `operands` stack as appropriate for that operator.
     * Requires that the stacks are in a valid parser state for one reduction step.
     * Mutates both stacks by removing consumed operands/operators and pushing the reduced result.
     */
    private static void oneStepSimplify(Stack<Expression> operands, Stack<Character> operators) {
        char c = operators.pop();

        if (c == '~') {
            Expression arg = operands.pop();
            operands.push(new UnaryOperation(arg, '-', NEGATION));
            return;
        }

        Expression o2 = operands.pop(); // right operand is higher on stack
        Expression o1 = operands.pop();
        BiFunction<Integer, Integer, Integer> op = MULTIPLICATION;
        if (c == '+') {
            op = ADDITION;
        } else if (c == '-') {
            op = SUBTRACTION;
        }
        // Rebuild the reduced subtree and push it back for later use.
        operands.push(new BinaryOperation(o1, o2, c, op));
    }

    /**
     * Returns the precedence of the given operator. Higher returned values indicate higher
     * precedence. Requires that `operator` is one of the internal parser operator symbols.
     * No side effects.
     */
    private static int precedence(char operator) {
        if (operator == '~') {
            return 3;
        }
        if (operator == '*') {
            return 2;
        }
        if (operator == '+' || operator == '-') {
            return 1;
        }
        return 0;
    }

    /**
     * Returns whether `c` is a lowercase Latin letter in the valid variable-name range.
     * No side effects.
     */
    private static boolean isLowercaseLetter(char c) {
        return c >= 'a' && c <= 'z';
    }

    /**
     * Repeatedly queries the user for an expression String and outputs a String representation of
     * the AST for that expression.
     */
    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            while (true) { // repeat indefinitely
                System.out.print("Enter an expression, or enter \"q\" to quit: ");
                String expr = in.nextLine();
                if (expr.equals("q")) {
                    break; // exit loop
                }
                try {
                    System.out.println("= " + System.lineSeparator() + parse(expr).treeString());
                } catch (MalformedExpression m) {
                    System.out.println("Error: " + m.getMessage());
                }
            }
        }
    }
}
