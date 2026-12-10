import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;

public class CalculatorGUI extends JFrame {

    private JTextField display;
    private JLabel statusLabel;

    private StringBuilder expression = new StringBuilder();

    private String pendingFunction = null;
    private String unaryInput = "";

    private boolean justEvaluated = false;

    private ArrayList<String> history = new ArrayList<>();

    // Dark theme colors.
    private final Color BACKGROUND = new Color(22, 25, 34);
    private final Color DISPLAY_COLOR = new Color(31, 36, 48);
    private final Color NUMBER_COLOR = new Color(45, 51, 65);
    private final Color FUNCTION_COLOR = new Color(57, 67, 88);
    private final Color OPERATOR_COLOR = new Color(48, 105, 160);
    private final Color EQUAL_COLOR = new Color(0, 150, 136);
    private final Color TEXT_COLOR = new Color(240, 243, 248);

    public CalculatorGUI() {

        setTitle("Scientific Calculator");
        setSize(520, 690);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout(12, 12));

        createHeader();
        createDisplay();
        createButtons();
        createKeyboardSupport();

        setVisible(false);
    }

    // Header with title and History button.
    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);
        header.setBorder(new EmptyBorder(18, 20, 5, 20));

        JLabel title = new JLabel("SCIENTIFIC CALCULATOR");
        title.setForeground(TEXT_COLOR);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton historyButton = new JButton("History");
        styleButton(historyButton, FUNCTION_COLOR);

        historyButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        historyButton.addActionListener(e -> showHistory());

        header.add(title, BorderLayout.WEST);
        header.add(historyButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // Display panel.
    private void createDisplay() {

        JPanel panel = new JPanel(new BorderLayout(5, 8));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(5, 20, 10, 20));

        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBackground(DISPLAY_COLOR);
        display.setForeground(TEXT_COLOR);
        display.setCaretColor(TEXT_COLOR);
        display.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        display.setBorder(new EmptyBorder(18, 12, 18, 12));

        statusLabel = new JLabel("Ready  |  Trigonometry: Degrees");
        statusLabel.setForeground(new Color(160, 170, 190));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panel.add(display, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BACKGROUND);
        wrapper.add(panel, BorderLayout.CENTER);

        add(wrapper, BorderLayout.CENTER);
    }

    // Creates the calculator button grid.
    private void createButtons() {

        JPanel buttonPanel = new JPanel(new GridLayout(7, 5, 9, 9));
        buttonPanel.setBackground(BACKGROUND);
        buttonPanel.setBorder(new EmptyBorder(5, 20, 20, 20));

        String[] buttons = {

            "sin", "cos", "tan", "log", "ln",

            "√", "x²", "xʸ", "(", ")",

            "π", "e", "C", "DEL", "÷",

            "7", "8", "9", "×", "−",

            "4", "5", "6", "+", "%",

            "1", "2", "3", ".", "=",

            "0", "00", "±", "History", " "

        };

        for (String text : buttons) {

            JButton button = new JButton(text);

            Color buttonColor = NUMBER_COLOR;

            if (text.equals("=")) {
                buttonColor = EQUAL_COLOR;
            } else if ("÷×−+%xʸ".contains(text)
                    && text.length() <= 2) {
                buttonColor = OPERATOR_COLOR;
            } else if ("sin cos tan log ln √ x² π e ( ) C DEL ±".contains(text)) {
                buttonColor = FUNCTION_COLOR;
            }

            styleButton(button, buttonColor);

            button.setFont(new Font("Segoe UI", Font.BOLD, 17));

            if (text.equals(" ")) {
                button.setEnabled(false);
                button.setVisible(false);
            } else if (text.equals("History")) {
                button.setVisible(false);
            } else {
                button.addActionListener(e -> processInput(text));
            }

            buttonPanel.add(button);
        }

        add(buttonPanel, BorderLayout.SOUTH);
    }

    // Common button styling.
    private void styleButton(JButton button, Color color) {

        button.setBackground(color);
        button.setForeground(TEXT_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // Handles all calculator button actions.
    private void processInput(String value) {

        try {

            // Clear everything.
            if (value.equals("C")) {
                clearCalculator();
                return;
            }

            // Delete the last character.
            if (value.equals("DEL")) {
                deleteLastCharacter();
                return;
            }

            // Open history.
            if (value.equals("History")) {
                showHistory();
                return;
            }

            // Scientific functions are entered first.
            if (isUnaryFunction(value)) {
                startUnaryFunction(value);
                return;
            }

            // Input for a pending scientific function.
            if (pendingFunction != null) {

                if (value.equals("=")) {
                    calculateUnary();
                    return;
                }

                if (value.equals("±")) {
                    toggleUnarySign();
                    return;
                }

                if (value.equals("π") || value.equals("e")) {
                    if (unaryInput.isEmpty()) {
                        unaryInput = value;
                    } else {
                        unaryInput += "*" + value;
                    }

                    updateUnaryDisplay();
                    return;
                }

                if (isDigitOrDecimal(value)) {
                    addToUnaryInput(value);
                    return;
                }

                // Do not mix normal operators into a pending unary input.
                statusLabel.setText("Enter the function's number, then press =");
                return;
            }

            // Start a new calculation after a result.
            if (justEvaluated && isDigitOrDecimal(value)) {
                expression.setLength(0);
                justEvaluated = false;
            } else if (justEvaluated && value.equals("(")) {
                expression.setLength(0);
                justEvaluated = false;
            } else if (justEvaluated) {
                justEvaluated = false;
            }

            // Power operator.
            if (value.equals("xʸ")) {
                expression.append("^");
            }

            // Positive / negative sign.
            else if (value.equals("±")) {
                toggleExpressionSign();
            }

            // Constants.
            else if (value.equals("π") || value.equals("e")) {
                expression.append(value);
            }

            // Normal input.
            else if (isDigitOrDecimal(value)
                    || isOperator(value)
                    || value.equals("(")
                    || value.equals(")")) {

                if (value.equals(".") && !canAddDecimal()) {
                    return;
                }

                expression.append(value);
            }

            // Equals.
            else if (value.equals("=")) {
                calculateExpression();
                return;
            }

            updateExpressionDisplay();

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private boolean isUnaryFunction(String value) {

        return value.equals("sin")
                || value.equals("cos")
                || value.equals("tan")
                || value.equals("log")
                || value.equals("ln")
                || value.equals("√")
                || value.equals("x²");
    }

    private boolean isDigitOrDecimal(String value) {

        return value.matches("[0-9]+")
                || value.equals(".")
                || value.equals("00");
    }

    private boolean isOperator(String value) {

        return value.equals("+")
                || value.equals("−")
                || value.equals("-")
                || value.equals("×")
                || value.equals("÷")
                || value.equals("%")
                || value.equals("xʸ");
    }

    // Starts a function-first operation.
    private void startUnaryFunction(String function) {

        pendingFunction = function;
        unaryInput = "";

        expression.setLength(0);
        justEvaluated = false;

        updateUnaryDisplay();

        statusLabel.setText(
            function + " selected. Enter a number and press ="
        );
    }

    private void addToUnaryInput(String value) {

        if (value.equals("00") && unaryInput.isEmpty()) {
            unaryInput = "0";
        } else if (value.equals(".")) {

            String currentNumber = unaryInput;
            int lastOperator = Math.max(
                Math.max(currentNumber.lastIndexOf("+"),
                         currentNumber.lastIndexOf("-")),
                Math.max(currentNumber.lastIndexOf("*"),
                         currentNumber.lastIndexOf("/"))
            );

            String lastPart = currentNumber.substring(lastOperator + 1);

            if (lastPart.contains(".")) {
                return;
            }

            if (lastPart.isEmpty()) {
                unaryInput += "0";
            }

            unaryInput += ".";

        } else {
            unaryInput += value;
        }

        updateUnaryDisplay();
    }

    private void updateUnaryDisplay() {

        String shownInput = unaryInput.isEmpty() ? "..." : unaryInput;

        display.setText(pendingFunction + "(" + shownInput + ")");
    }

    private void toggleUnarySign() {

        if (unaryInput.isEmpty()) {
            unaryInput = "-";
        } else if (unaryInput.startsWith("-")) {
            unaryInput = unaryInput.substring(1);
        } else {
            unaryInput = "-" + unaryInput;
        }

        updateUnaryDisplay();
    }

    // Calculates a scientific function.
    private void calculateUnary() {

        if (unaryInput.isEmpty() || unaryInput.equals("-")) {
            showError("Please enter a number");
            return;
        }

        double inputValue =
                CalculatorOperations.evaluate(unaryInput);

        double result =
                CalculatorOperations.applyUnary(
                    pendingFunction,
                    inputValue
                );

        String calculation =
                pendingFunction + "(" + unaryInput + ") = "
                + formatResult(result);

        history.add(calculation);

        display.setText(formatResult(result));

        pendingFunction = null;
        unaryInput = "";
        expression.setLength(0);
        expression.append(formatResult(result));

        justEvaluated = true;

        statusLabel.setText("Calculation completed");
    }

    // Calculates a normal expression.
    private void calculateExpression() {

        if (expression.length() == 0) {
            return;
        }

        String originalExpression = expression.toString();

        double result =
                CalculatorOperations.evaluate(originalExpression);

        String calculation =
                originalExpression + " = " + formatResult(result);

        history.add(calculation);

        display.setText(formatResult(result));

        expression.setLength(0);
        expression.append(formatResult(result));

        justEvaluated = true;

        statusLabel.setText("Calculation completed");
    }

    private void updateExpressionDisplay() {

        if (expression.length() == 0) {
            display.setText("0");
        } else {
            display.setText(expression.toString());
        }
    }

    private void clearCalculator() {

        expression.setLength(0);
        pendingFunction = null;
        unaryInput = "";
        justEvaluated = false;

        display.setText("0");
        statusLabel.setText("Ready  |  Trigonometry: Degrees");
    }

    private void deleteLastCharacter() {

        if (pendingFunction != null) {

            if (!unaryInput.isEmpty()) {
                unaryInput =
                        unaryInput.substring(0, unaryInput.length() - 1);
            }

            updateUnaryDisplay();

        } else if (expression.length() > 0) {

            expression.deleteCharAt(expression.length() - 1);
            justEvaluated = false;

            updateExpressionDisplay();
        }
    }

    private void toggleExpressionSign() {

        if (expression.length() == 0) {
            expression.append("-");
        } else if (expression.charAt(0) == '-') {
            expression.deleteCharAt(0);
        } else {
            expression.insert(0, "-");
        }

        updateExpressionDisplay();
    }

    private boolean canAddDecimal() {

        String current = expression.toString();

        int lastOperator = Math.max(
            Math.max(current.lastIndexOf("+"), current.lastIndexOf("-")),
            Math.max(current.lastIndexOf("×"), current.lastIndexOf("÷"))
        );

        String lastPart = current.substring(lastOperator + 1);

        return !lastPart.contains(".");
    }

    private String formatResult(double result) {

        if (Math.abs(result) < 1e-12) {
            result = 0;
        }

        if (result == Math.rint(result)
                && Math.abs(result) < 1e15) {

            return String.format("%.0f", result);
        }

        return String.format("%.10g", result);
    }

    private void showError(String message) {

        display.setText("Error");

        if (message == null || message.isEmpty()) {
            message = "Please check your expression";
        }

        statusLabel.setText(message);

        pendingFunction = null;
        unaryInput = "";
        expression.setLength(0);
        justEvaluated = false;
    }

    // Displays calculation history in a separate popup.
    private void showHistory() {

        if (history.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "No calculations yet.",
                "Calculation History",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        JTextArea historyArea = new JTextArea();

        historyArea.setEditable(false);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        historyArea.setBackground(DISPLAY_COLOR);
        historyArea.setForeground(TEXT_COLOR);
        historyArea.setMargin(new Insets(12, 12, 12, 12));

        StringBuilder content = new StringBuilder();

        for (int i = history.size() - 1; i >= 0; i--) {
            content.append(history.get(i)).append("\n\n");
        }

        historyArea.setText(content.toString());

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            "Calculation History",
            JOptionPane.PLAIN_MESSAGE
        );
    }

// Keyboard support.
private void createKeyboardSupport() {

    JRootPane root = getRootPane();

    // Number keys
    for (int i = 0; i <= 9; i++) {
        String digit = String.valueOf(i);
        bindTypedKey(root, digit.charAt(0), digit);
    }

    // Mathematical operators and brackets
    bindTypedKey(root, '.', ".");
    bindTypedKey(root, '+', "+");
    bindTypedKey(root, '-', "−");
    bindTypedKey(root, '*', "×");
    bindTypedKey(root, '/', "÷");
    bindTypedKey(root, '(', "(");
    bindTypedKey(root, ')', ")");
    bindTypedKey(root, '%', "%");

    // Special keys
    bindPressedKey(root, "ENTER", "=");
    bindPressedKey(root, "BACK_SPACE", "DEL");
    bindPressedKey(root, "ESCAPE", "C");
}

// Registers ordinary typed characters.
private void bindTypedKey(
        JRootPane root,
        char key,
        String calculatorAction) {

    KeyStroke keyStroke =
            KeyStroke.getKeyStroke("typed " + key);

    String actionName = "typed_" + (int) key;

    root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(keyStroke, actionName);

    root.getActionMap().put(actionName, new AbstractAction() {

        @Override
        public void actionPerformed(ActionEvent e) {
            processInput(calculatorAction);
        }
    });
}

// Registers special keyboard keys.
private void bindPressedKey(
        JRootPane root,
        String key,
        String calculatorAction) {

    KeyStroke keyStroke =
            KeyStroke.getKeyStroke("pressed " + key);

    String actionName = "pressed_" + key;

    root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(keyStroke, actionName);

    root.getActionMap().put(actionName, new AbstractAction() {

        @Override
        public void actionPerformed(ActionEvent e) {
            processInput(calculatorAction);
        }
    });
}


}