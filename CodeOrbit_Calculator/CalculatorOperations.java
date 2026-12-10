public class CalculatorOperations {

    // Evaluates a normal mathematical expression.
    public static double evaluate(String expression) {

        Parser parser = new Parser(expression);
        double result = parser.parse();

        if (!Double.isFinite(result)) {
            throw new ArithmeticException("Invalid calculation");
        }

        return result;
    }

    // Performs scientific functions.
    // Trigonometric functions use degrees.
    public static double applyUnary(String function, double value) {

        double result;

        switch (function) {

            case "√":
                if (value < 0) {
                    throw new ArithmeticException(
                        "Cannot find square root of a negative number"
                    );
                }
                result = Math.sqrt(value);
                break;

            case "x²":
                result = value * value;
                break;

            case "sin":
                result = Math.sin(Math.toRadians(value));
                break;

            case "cos":
                result = Math.cos(Math.toRadians(value));
                break;

            case "tan":
                if (Math.abs(Math.cos(Math.toRadians(value))) < 1e-12) {
                    throw new ArithmeticException("Tan is undefined here");
                }
                result = Math.tan(Math.toRadians(value));
                break;

            case "log":
                if (value <= 0) {
                    throw new ArithmeticException(
                        "Logarithm requires a positive number"
                    );
                }
                result = Math.log10(value);
                break;

            case "ln":
                if (value <= 0) {
                    throw new ArithmeticException(
                        "Natural log requires a positive number"
                    );
                }
                result = Math.log(value);
                break;

            default:
                throw new IllegalArgumentException("Unknown function");
        }

        if (!Double.isFinite(result)) {
            throw new ArithmeticException("Invalid result");
        }

        return result;
    }

    // Recursive-descent expression parser.
    private static class Parser {

        private final String input;
        private int position = 0;

        Parser(String input) {
            this.input = input
                    .replace("×", "*")
                    .replace("÷", "/")
                    .replace("−", "-")
                    .replace("π", Double.toString(Math.PI))
                    .replace("e", Double.toString(Math.E))
                    .replaceAll("\\s+", "");
        }

        double parse() {

            double result = expression();

            if (position < input.length()) {
                throw new IllegalArgumentException("Invalid expression");
            }

            if (!Double.isFinite(result)) {
                throw new ArithmeticException("Invalid calculation");
            }

            return result;
        }

        // Addition and subtraction.
        private double expression() {

            double result = term();

            while (position < input.length()) {

                char operator = input.charAt(position);

                if (operator == '+') {
                    position++;
                    result += term();
                } else if (operator == '-') {
                    position++;
                    result -= term();
                } else {
                    break;
                }
            }

            return result;
        }

        // Multiplication, division and modulus.
        private double term() {

            double result = power();

            while (position < input.length()) {

                char operator = input.charAt(position);

                if (operator == '*') {
                    position++;
                    result *= power();
                } else if (operator == '/') {
                    position++;

                    double divisor = power();

                    if (divisor == 0) {
                        throw new ArithmeticException("Cannot divide by zero");
                    }

                    result /= divisor;

                } else if (operator == '%') {
                    position++;

                    double divisor = power();

                    if (divisor == 0) {
                        throw new ArithmeticException("Cannot divide by zero");
                    }

                    result %= divisor;

                } else {
                    break;
                }
            }

            return result;
        }

        // Exponentiation.
        private double power() {

            double result = unary();

            if (position < input.length()
                    && input.charAt(position) == '^') {

                position++;
                result = Math.pow(result, power());
            }

            return result;
        }

        // Handles positive and negative numbers.
        private double unary() {

            if (position < input.length()
                    && input.charAt(position) == '+') {

                position++;
                return unary();
            }

            if (position < input.length()
                    && input.charAt(position) == '-') {

                position++;
                return -unary();
            }

            return primary();
        }

        // Handles numbers and brackets.
        private double primary() {

            if (position >= input.length()) {
                throw new IllegalArgumentException("Incomplete expression");
            }

            if (input.charAt(position) == '(') {

                position++;

                double result = expression();

                if (position >= input.length()
                        || input.charAt(position) != ')') {

                    throw new IllegalArgumentException(
                        "Missing closing bracket"
                    );
                }

                position++;
                return result;
            }

            return number();
        }

        // Reads a decimal number.
        private double number() {

            int start = position;
            boolean decimalFound = false;

            while (position < input.length()) {

                char current = input.charAt(position);

                if (Character.isDigit(current)) {
                    position++;
                } else if (current == '.' && !decimalFound) {
                    decimalFound = true;
                    position++;
                } else {
                    break;
                }
            }

            if (start == position) {
                throw new IllegalArgumentException("Invalid number");
            }

            return Double.parseDouble(
                input.substring(start, position)
            );
        }
    }
}