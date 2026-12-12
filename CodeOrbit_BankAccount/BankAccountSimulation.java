
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.security.spec.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class BankAccountSimulation extends JFrame {

    // ---------- APPLICATION SETTINGS ----------

    private static final String DATA_FILE = "bank_data.dat";

    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD = new Color(30, 41, 59);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color GREEN = new Color(22, 163, 74);
    private static final Color RED = new Color(220, 38, 38);
    private static final Color WHITE = new Color(241, 245, 249);
    private static final Color MUTED = new Color(148, 163, 184);

    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private Store store;
    private Account currentAccount;

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JLabel balanceLabel;
    private JLabel welcomeLabel;
    private JLabel accountLabel;
    private JLabel accountTypeLabel;
    private JLabel statusLabel;

    private DefaultTableModel tableModel;

    // ---------- MAIN CONSTRUCTOR ----------

    public BankAccountSimulation() {

        store = loadData();

        setTitle("NovaBank | Personal Banking");
        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BG);

        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createRegisterPanel(), "REGISTER");

        setContentPane(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    // ---------- LOGIN SCREEN ----------

    private JPanel createLoginPanel() {

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(BG);

        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(430, 480));

        JLabel logo = createTitle("NOVA BANK", 29, BLUE);
        JLabel subtitle = createText(
            "PERSONAL BANKING MANAGEMENT SYSTEM", 11, MUTED
        );

        JTextField accountField = createField();
        JPasswordField pinField = createPasswordField();

        JButton loginButton = createButton("Login to Account", BLUE);
        JButton registerButton = createButton(
            "Create New Account", new Color(71, 85, 105)
        );

        card.add(logo);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(35));

        card.add(createLabel("ACCOUNT NUMBER"));
        card.add(Box.createVerticalStrut(8));
        card.add(accountField);

        card.add(Box.createVerticalStrut(20));
        card.add(createLabel("ACCOUNT PIN"));
        card.add(Box.createVerticalStrut(8));
        card.add(pinField);

        card.add(Box.createVerticalStrut(28));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(12));
        card.add(registerButton);

        loginButton.addActionListener(e -> {

            String number = accountField.getText().trim();
            char[] pin = pinField.getPassword();

            Account account = store.accounts.get(number);

            if (account == null || !verifyPin(pin, account)) {
                Arrays.fill(pin, '\0');
                showMessage("Invalid account number or PIN.");
                return;
            }

            Arrays.fill(pin, '\0');

            currentAccount = account;
            showDashboard();
        });

        registerButton.addActionListener(e -> {
            cardLayout.show(mainPanel, "REGISTER");
        });

        background.add(card);
        return background;
    }

    // ---------- REGISTRATION SCREEN ----------

    private JPanel createRegisterPanel() {

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(BG);

        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(450, 570));

        JLabel title = createTitle("Create Your Account", 25, WHITE);
        JLabel subtitle = createText(
            "Join NovaBank and manage your money easily", 12, MUTED
        );

        JTextField nameField = createField();
        JTextField emailField = createField();
        JPasswordField pinField = createPasswordField();
        JPasswordField confirmField = createPasswordField();

        JButton registerButton = createButton(
            "Register Account", BLUE
        );

        JButton backButton = createButton(
            "Back to Login", new Color(71, 85, 105)
        );

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(25));

        card.add(createLabel("FULL NAME"));
        card.add(Box.createVerticalStrut(6));
        card.add(nameField);

        card.add(Box.createVerticalStrut(13));
        card.add(createLabel("EMAIL ADDRESS"));
        card.add(Box.createVerticalStrut(6));
        card.add(emailField);

        card.add(Box.createVerticalStrut(13));
        card.add(createLabel("CREATE 4 TO 6 DIGIT PIN"));
        card.add(Box.createVerticalStrut(6));
        card.add(pinField);

        card.add(Box.createVerticalStrut(13));
        card.add(createLabel("CONFIRM PIN"));
        card.add(Box.createVerticalStrut(6));
        card.add(confirmField);

        card.add(Box.createVerticalStrut(23));
        card.add(registerButton);
        card.add(Box.createVerticalStrut(10));
        card.add(backButton);

        registerButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            char[] pin = pinField.getPassword();
            char[] confirm = confirmField.getPassword();

            if (name.isEmpty() || email.isEmpty()) {
                showMessage("Please fill in all the fields.");
                Arrays.fill(pin, '\0');
                Arrays.fill(confirm, '\0');
                return;
            }

            if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
            )) {
                showMessage("Enter a valid email address.");
                Arrays.fill(pin, '\0');
                Arrays.fill(confirm, '\0');
                return;
            }

            if (!new String(pin).matches("[0-9]{4,6}")) {
                showMessage("PIN must contain 4 to 6 digits.");
                Arrays.fill(pin, '\0');
                Arrays.fill(confirm, '\0');
                return;
            }

            if (!Arrays.equals(pin, confirm)) {
                showMessage("PINs do not match.");
                Arrays.fill(pin, '\0');
                Arrays.fill(confirm, '\0');
                return;
            }

            String accountNumber = generateAccountNumber();

            try {
                Account account = new Account(
                    accountNumber,
                    name,
                    email,
                    pin
                );

                store.accounts.put(accountNumber, account);
                saveData();

                JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully!\n\n"
                    + "Your Account Number: " + accountNumber
                    + "\nPlease remember this number to log in.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
                );

                cardLayout.show(mainPanel, "LOGIN");

                nameField.setText("");
                emailField.setText("");
                pinField.setText("");
                confirmField.setText("");

            } catch (Exception ex) {
                showMessage("Unable to create account: " + ex.getMessage());
            } finally {
                Arrays.fill(pin, '\0');
                Arrays.fill(confirm, '\0');
            }
        });

        backButton.addActionListener(e -> {
            cardLayout.show(mainPanel, "LOGIN");
        });

        background.add(card);
        return background;
    }

    // ---------- DASHBOARD ----------

    private void showDashboard() {

        JPanel dashboard = new JPanel(new BorderLayout(20, 20));
        dashboard.setBackground(BG);
        dashboard.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel brand = new JPanel(new GridLayout(2, 1));
        brand.setOpaque(false);

        brand.add(createTitle("NOVABANK", 24, WHITE));
        brand.add(createText("YOUR MONEY. YOUR CONTROL.", 10, MUTED));

        JButton logoutButton = createButton(
            "Logout", new Color(71, 85, 105)
        );

        logoutButton.addActionListener(e -> logout());

        header.add(brand, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        // Customer information
        JPanel customerInfo = new JPanel(new GridLayout(2, 1));
        customerInfo.setOpaque(false);

        welcomeLabel = createTitle(
            "Welcome, " + currentAccount.name, 21, WHITE
        );

        accountLabel = createText(
            "Account Number: " + currentAccount.number, 13, MUTED
        );

        customerInfo.add(welcomeLabel);
        customerInfo.add(accountLabel);

        // Balance card
        JPanel balanceCard = new JPanel(new BorderLayout());
        balanceCard.setBackground(new Color(30, 64, 175));
        balanceCard.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel balanceInfo = new JPanel();
        balanceInfo.setOpaque(false);
        balanceInfo.setLayout(new BoxLayout(balanceInfo, BoxLayout.Y_AXIS));

        balanceInfo.add(createText(
            "AVAILABLE ACCOUNT BALANCE", 12, WHITE
        ));

        balanceLabel = createTitle("₹ 0.00", 36, WHITE);

        balanceInfo.add(Box.createVerticalStrut(12));
        balanceInfo.add(balanceLabel);

        accountTypeLabel = createText(
            "SAVINGS ACCOUNT  |  ACTIVE", 11, WHITE
        );

        balanceInfo.add(Box.createVerticalStrut(10));
        balanceInfo.add(accountTypeLabel);

        balanceCard.add(balanceInfo, BorderLayout.WEST);

        // Action buttons
        JPanel actions = new JPanel(new GridLayout(2, 3, 12, 12));
        actions.setOpaque(false);

        JButton depositButton = createButton("+ Deposit", GREEN);
        JButton withdrawButton = createButton("- Withdraw", RED);
        JButton transferButton = createButton("Transfer Money", BLUE);
        JButton historyButton = createButton("Transaction History",
            new Color(79, 70, 229));
        JButton pinButton = createButton("Change PIN",
            new Color(71, 85, 105));
        JButton statementButton = createButton("Export Statement",
            new Color(8, 145, 178));

        depositButton.addActionListener(e -> deposit());
        withdrawButton.addActionListener(e -> withdraw());
        transferButton.addActionListener(e -> transfer());
        historyButton.addActionListener(e -> showHistory());
        pinButton.addActionListener(e -> changePin());
        statementButton.addActionListener(e -> exportStatement());

        actions.add(depositButton);
        actions.add(withdrawButton);
        actions.add(transferButton);
        actions.add(historyButton);
        actions.add(pinButton);
        actions.add(statementButton);

        // Recent transactions
        JPanel transactionPanel = new JPanel(new BorderLayout(0, 12));
        transactionPanel.setBackground(CARD);
        transactionPanel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel transactionTitle = createTitle(
            "RECENT TRANSACTIONS", 15, WHITE
        );

        String[] columns = {
            "DATE & TIME", "TYPE", "AMOUNT", "DETAILS"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(CARD);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        transactionPanel.add(transactionTitle, BorderLayout.NORTH);
        transactionPanel.add(scrollPane, BorderLayout.CENTER);

        statusLabel = createText(
            "Your account is active and ready.", 12, MUTED
        );

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        center.add(customerInfo);
        center.add(Box.createVerticalStrut(18));
        center.add(balanceCard);
        center.add(Box.createVerticalStrut(18));
        center.add(actions);
        center.add(Box.createVerticalStrut(18));
        center.add(transactionPanel);
        center.add(Box.createVerticalStrut(10));
        center.add(statusLabel);

        dashboard.add(header, BorderLayout.NORTH);
        dashboard.add(center, BorderLayout.CENTER);

        mainPanel.add(dashboard, "DASHBOARD");
        cardLayout.show(mainPanel, "DASHBOARD");

        refreshDashboard();
    }

    // ---------- DEPOSIT ----------

    private void deposit() {

        String input = JOptionPane.showInputDialog(
            this, "Enter deposit amount (₹):", "Deposit",
            JOptionPane.PLAIN_MESSAGE
        );

        if (input == null) return;

        try {
            double amount = parseAmount(input);

            if (amount <= 0) {
                showMessage("Amount must be greater than zero.");
                return;
            }

            if (amount > 10000000.0 - currentAccount.balance) {
                showMessage("Amount exceeds the supported account limit.");
                return;
            }

            currentAccount.balance += amount;

            addTransaction(
                "DEPOSIT", amount,
                "Cash deposit"
            );

            saveData();
            refreshDashboard();

            showMessage("Deposit successful!\nAmount: ₹"
                + formatMoney(amount));

        } catch (NumberFormatException ex) {
            showMessage("Enter a valid amount.");
        }
    }

    // ---------- WITHDRAW ----------

    private void withdraw() {

        String input = JOptionPane.showInputDialog(
            this, "Enter withdrawal amount (₹):", "Withdraw",
            JOptionPane.PLAIN_MESSAGE
        );

        if (input == null) return;

        try {
            double amount = parseAmount(input);

            if (amount <= 0) {
                showMessage("Amount must be greater than zero.");
                return;
            }

            if (amount > currentAccount.balance) {
                showMessage("Insufficient balance!");
                return;
            }

            currentAccount.balance -= amount;

            addTransaction(
                "WITHDRAWAL", amount,
                "Cash withdrawal"
            );

            saveData();
            refreshDashboard();

            showMessage("Withdrawal successful!\nAmount: ₹"
                + formatMoney(amount));

        } catch (NumberFormatException ex) {
            showMessage("Enter a valid amount.");
        }
    }

    // ---------- ACCOUNT TO ACCOUNT TRANSFER ----------

    private void transfer() {

        JTextField numberField = createField();
        JTextField amountField = createField();

        JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));

        panel.add(new JLabel("Receiver Account Number:"));
        panel.add(numberField);
        panel.add(new JLabel("Transfer Amount (₹):"));
        panel.add(amountField);

        int choice = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Transfer Money",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choice != JOptionPane.OK_OPTION) return;

        String receiverNumber = numberField.getText().trim();

        if (receiverNumber.equals(currentAccount.number)) {
            showMessage("You cannot transfer money to your own account.");
            return;
        }

        Account receiver = store.accounts.get(receiverNumber);

        if (receiver == null) {
            showMessage("Receiver account does not exist.");
            return;
        }

        try {
            double amount = parseAmount(amountField.getText());

            if (amount <= 0) {
                showMessage("Enter a positive transfer amount.");
                return;
            }

            if (amount > currentAccount.balance) {
                showMessage("Insufficient balance!");
                return;
            }

            if (amount > 10000000.0 - receiver.balance) {
                showMessage("Receiver account limit exceeded.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Transfer ₹" + formatMoney(amount)
                + " to " + receiver.name + "?\n"
                + "Account: " + receiver.number,
                "Confirm Transfer",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) return;

            currentAccount.balance -= amount;
            receiver.balance += amount;

            addTransaction(
                "TRANSFER SENT",
                amount,
                "To " + receiver.name + " (" + receiver.number + ")"
            );

            addTransactionFor(
                receiver,
                "TRANSFER RECEIVED",
                amount,
                "From " + currentAccount.name
                + " (" + currentAccount.number + ")"
            );

            saveData();
            refreshDashboard();

            showMessage("Transfer completed successfully!");

        } catch (NumberFormatException ex) {
            showMessage("Enter a valid transfer amount.");
        }
    }

    // ---------- TRANSACTION MANAGEMENT ----------

    private void addTransaction(
        String type, double amount, String details
    ) {
        addTransactionFor(currentAccount, type, amount, details);
    }

    private void addTransactionFor(
        Account account, String type,
        double amount, String details
    ) {
        Transaction transaction = new Transaction(
            LocalDateTime.now().format(DATE_FORMAT),
            type,
            amount,
            details
        );

        account.transactions.add(transaction);
    }

    // ---------- REFRESH DASHBOARD ----------

    private void refreshDashboard() {

        if (currentAccount == null || balanceLabel == null) return;

        balanceLabel.setText(
            "₹ " + formatMoney(currentAccount.balance)
        );

        welcomeLabel.setText("Welcome, " + currentAccount.name);

        accountLabel.setText(
            "Account Number: " + currentAccount.number
        );

        tableModel.setRowCount(0);

        int count = Math.min(5, currentAccount.transactions.size());

        for (int i = currentAccount.transactions.size() - 1;
             i >= currentAccount.transactions.size() - count;
             i--) {

            Transaction t = currentAccount.transactions.get(i);

            tableModel.addRow(new Object[] {
                t.date, t.type,
                "₹ " + formatMoney(t.amount),
                t.details
            });
        }
    }

    // ---------- COMPLETE TRANSACTION HISTORY ----------

    private void showHistory() {

        if (currentAccount.transactions.isEmpty()) {
            showMessage("No transactions available.");
            return;
        }

        String[] columns = {
            "DATE & TIME", "TYPE", "AMOUNT", "DETAILS"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = currentAccount.transactions.size() - 1;
             i >= 0; i--) {

            Transaction t = currentAccount.transactions.get(i);

            model.addRow(new Object[] {
                t.date, t.type,
                "₹ " + formatMoney(t.amount),
                t.details
            });
        }

        JTable table = new JTable(model);
        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(800, 350));

        JOptionPane.showMessageDialog(
            this, scroll, "Transaction History",
            JOptionPane.PLAIN_MESSAGE
        );
    }

    // ---------- CHANGE PIN ----------

    private void changePin() {

        JPasswordField oldField = createPasswordField();
        JPasswordField newField = createPasswordField();
        JPasswordField confirmField = createPasswordField();

        JPanel panel = new JPanel(new GridLayout(6, 1, 5, 5));

        panel.add(new JLabel("Current PIN:"));
        panel.add(oldField);
        panel.add(new JLabel("New PIN (4–6 digits):"));
        panel.add(newField);
        panel.add(new JLabel("Confirm New PIN:"));
        panel.add(confirmField);

        int choice = JOptionPane.showConfirmDialog(
            this, panel, "Change Account PIN",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (choice != JOptionPane.OK_OPTION) return;

        char[] oldPin = oldField.getPassword();
        char[] newPin = newField.getPassword();
        char[] confirmPin = confirmField.getPassword();

        try {
            if (!verifyPin(oldPin, currentAccount)) {
                showMessage("Current PIN is incorrect.");
                return;
            }

            if (!new String(newPin).matches("[0-9]{4,6}")) {
                showMessage("New PIN must contain 4 to 6 digits.");
                return;
            }

            if (!Arrays.equals(newPin, confirmPin)) {
                showMessage("New PINs do not match.");
                return;
            }

            setPin(currentAccount, newPin);
            saveData();

            showMessage("Your PIN has been changed successfully.");

        } catch (Exception ex) {
            showMessage("Unable to change PIN.");
        } finally {
            Arrays.fill(oldPin, '\0');
            Arrays.fill(newPin, '\0');
            Arrays.fill(confirmPin, '\0');
        }
    }

    // ---------- EXPORT ACCOUNT STATEMENT ----------

    private void exportStatement() {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Account Statement");

        chooser.setSelectedFile(
            new File("NovaBank_Statement_" + currentAccount.number + ".txt")
        );

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try (PrintWriter writer = new PrintWriter(
            new FileWriter(file))) {

            writer.println("              NOVABANK");
            writer.println("          ACCOUNT STATEMENT");
            writer.println("------------------------------------------");
            writer.println("Account Holder : " + currentAccount.name);
            writer.println("Account Number : " + currentAccount.number);
            writer.println("Email          : " + currentAccount.email);
            writer.println("Balance        : ₹" + formatMoney(
                currentAccount.balance
            ));
            writer.println("------------------------------------------");
            writer.println("TRANSACTION DETAILS");
            writer.println();

            writer.printf(
                "%-22s %-20s %-12s %s%n",
                "DATE", "TYPE", "AMOUNT", "DETAILS"
            );

            for (Transaction t : currentAccount.transactions) {
                writer.printf(
                    "%-22s %-20s %-12s %s%n",
                    t.date,
                    t.type,
                    "₹" + formatMoney(t.amount),
                    t.details
                );
            }

            writer.println();
            writer.println("------------------------------------------");
            writer.println("Generated by NovaBank Simulation");

            showMessage("Statement saved successfully.");

        } catch (IOException ex) {
            showMessage("Unable to save statement: " + ex.getMessage());
        }
    }

    // ---------- LOGOUT ----------

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            currentAccount = null;
            balanceLabel = null;
            tableModel = null;

            cardLayout.show(mainPanel, "LOGIN");
        }
    }

    // ---------- ACCOUNT NUMBER GENERATION ----------

    private String generateAccountNumber() {

        SecureRandom random = new SecureRandom();

        String number;

        do {
            number = String.valueOf(
                1000000000L + random.nextInt(900000000)
            );
        } while (store.accounts.containsKey(number));

        return number;
    }

    // ---------- PIN HASHING ----------

    private byte[] hashPin(char[] pin, byte[] salt)
        throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
            pin, salt, 120000, 256
        );

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } finally {
            spec.clearPassword();
        }
    }

    private void setPin(Account account, char[] pin)
        throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        account.salt = salt;
        account.pinHash = hashPin(pin, salt);
    }

    private boolean verifyPin(char[] pin, Account account) {

        try {
            byte[] enteredHash = hashPin(pin, account.salt);

            return MessageDigest.isEqual(
                enteredHash, account.pinHash
            );

        } catch (Exception ex) {
            return false;
        }
    }

    // ---------- FILE STORAGE ----------

    private Store loadData() {

        File file = new File(DATA_FILE);

        if (!file.exists()) {
            return new Store();
        }

        try (ObjectInputStream input =
            new ObjectInputStream(new FileInputStream(file))) {

            Object data = input.readObject();

            if (data instanceof Store) {
                return (Store) data;
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                null,
                "Could not load saved data. A new data store will be used.\n"
                + ex.getMessage(),
                "Storage Warning",
                JOptionPane.WARNING_MESSAGE
            );
        }

        return new Store();
    }

    
private void saveData() {

    File file = new File(DATA_FILE);
    File temporary = new File(DATA_FILE + ".tmp");

    try {
        // Write the latest account information
        try (ObjectOutputStream output =
                new ObjectOutputStream(
                    new FileOutputStream(temporary))) {

            output.writeObject(store);
            output.flush();
        }

        // Replace the old file after closing the output stream
        Files.move(
            temporary.toPath(),
            file.toPath(),
            StandardCopyOption.REPLACE_EXISTING
        );

    } catch (IOException ex) {

        // Keep the temporary file for recovery
        showMessage(
            "Could not save account data.\n"
            + "Please check file permissions and close other "
            + "applications using the data file.\n"
            + ex.getMessage()
        );
    }
}


    // ---------- HELPER METHODS ----------

    private double parseAmount(String input) {
        double amount = Double.parseDouble(input.trim());

        if (!Double.isFinite(amount)) {
            throw new NumberFormatException();
        }

        return amount;
    }

    private String formatMoney(double amount) {
        return String.format(Locale.US, "%,.2f", amount);
    }

    private JPanel createCard() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setBorder(new EmptyBorder(30, 35, 30, 35));
        return panel;
    }

    private JLabel createTitle(
        String text, int size, Color color
    ) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, size));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private JLabel createText(
        String text, int size, Color color
    ) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, size));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel createLabel(String text) {
        return createText(text, 11, MUTED);
    }

    private JTextField createField() {
        JTextField field = new JTextField();

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(WHITE);
        field.setBackground(BG);
        field.setCaretColor(WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105)),
            new EmptyBorder(10, 12, 10, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        return field;
    }

    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(WHITE);
        field.setBackground(BG);
        field.setCaretColor(WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105)),
            new EmptyBorder(10, 12, 10, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        return field;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(13, 15, 13, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(color.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void styleTable(JTable table) {

        table.setRowHeight(32);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setBackground(CARD);
        table.setForeground(WHITE);
        table.setGridColor(new Color(51, 65, 85));
        table.setSelectionBackground(new Color(51, 65, 85));
        table.setSelectionForeground(Color.WHITE);

        table.getTableHeader().setBackground(
            new Color(51, 65, 85)
        );

        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );
    }

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "NovaBank",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ---------- DATA CLASSES ----------

    private static class Store implements Serializable {

        private static final long serialVersionUID = 1L;

        HashMap<String, Account> accounts = new HashMap<>();
    }

    private static class Account implements Serializable {

        private static final long serialVersionUID = 1L;

        String number;
        String name;
        String email;

        double balance = 0.0;

        byte[] salt;
        byte[] pinHash;

        ArrayList<Transaction> transactions = new ArrayList<>();

        Account(
            String number,
            String name,
            String email,
            char[] pin
        ) throws Exception {

            this.number = number;
            this.name = name;
            this.email = email;

            byte[] generatedSalt = new byte[16];
            new SecureRandom().nextBytes(generatedSalt);

            this.salt = generatedSalt;

            PBEKeySpec spec = new PBEKeySpec(
                pin, salt, 120000, 256
            );

            try {
                SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                        "PBKDF2WithHmacSHA256"
                    );

                this.pinHash = factory.generateSecret(spec).getEncoded();

            } finally {
                spec.clearPassword();
            }
        }
    }

    private static class Transaction implements Serializable {

        private static final long serialVersionUID = 1L;

        String date;
        String type;
        double amount;
        String details;

        Transaction(
            String date,
            String type,
            double amount,
            String details
        ) {
            this.date = date;
            this.type = type;
            this.amount = amount;
            this.details = details;
        }
    }

    // ---------- MAIN METHOD ----------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception ex) {
                System.out.println("Using default interface theme.");
            }

            BankAccountSimulation app =
                new BankAccountSimulation();

            app.setVisible(true);
        });
    }
}
