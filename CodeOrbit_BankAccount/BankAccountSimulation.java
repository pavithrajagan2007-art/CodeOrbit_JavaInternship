
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class BankAccountSimulation extends JFrame {

    // Application colors
    private final Color BACKGROUND = new Color(15, 23, 42);
    private final Color CARD = new Color(30, 41, 59);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color TEXT = new Color(241, 245, 249);
    private final Color MUTED = new Color(148, 163, 184);
    private final Color GREEN = new Color(34, 197, 94);
    private final Color RED = new Color(239, 68, 68);

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    private String accountHolder;
    private String accountNumber;
    private double balance = 0.0;

    private JLabel balanceLabel;
    private JLabel nameLabel;
    private JLabel accountLabel;
    private JLabel statusLabel;

    private JTable transactionTable;
    private DefaultTableModel tableModel;

    private final ArrayList<String[]> transactions =
            new ArrayList<>();

    public BankAccountSimulation() {
        setTitle("NovaBank | Account Management");
        setSize(1050, 720);
        setMinimumSize(new Dimension(850, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);

        showAccountSetup();
    }

    // ---------------- ACCOUNT SETUP ----------------

    private void showAccountSetup() {

        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(BACKGROUND);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(new EmptyBorder(35, 40, 35, 40));
        card.setPreferredSize(new Dimension(430, 470));

        JLabel logo = new JLabel("N");
        logo.setFont(new Font("Arial", Font.BOLD, 30));
        logo.setForeground(Color.WHITE);
        logo.setBackground(BLUE);
        logo.setOpaque(true);
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setPreferredSize(new Dimension(55, 55));
        logo.setMaximumSize(new Dimension(55, 55));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Welcome to NovaBank");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Create your demo bank account");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField nameField = createTextField("Enter account holder name");
        JTextField numberField = createTextField("Enter account number");

        JLabel nameTitle = createLabel("ACCOUNT HOLDER NAME");
        JLabel numberTitle = createLabel("ACCOUNT NUMBER");

        JButton createButton = createButton("Create Account", BLUE);

        card.add(logo);
        card.add(Box.createVerticalStrut(20));
        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(35));
        card.add(nameTitle);
        card.add(Box.createVerticalStrut(8));
        card.add(nameField);
        card.add(Box.createVerticalStrut(20));
        card.add(numberTitle);
        card.add(Box.createVerticalStrut(8));
        card.add(numberField);
        card.add(Box.createVerticalStrut(30));
        card.add(createButton);

        createButton.addActionListener(e -> {

            String name = nameField.getText().trim();
            String number = numberField.getText().trim();

            if (name.isEmpty() || number.isEmpty()) {
                showMessage("Please fill in all the fields.");
                return;
            }

            if (!number.matches("[0-9]{8,16}")) {
                showMessage(
                    "Account number must contain 8 to 16 digits."
                );
                return;
            }

            accountHolder = name;
            accountNumber = number;

            transactions.clear();
            balance = 0.0;

            showDashboard();
        });

        main.add(card);
        setContentPane(main);
        revalidate();
        repaint();
    }

    // ---------------- MAIN DASHBOARD ----------------

    private void showDashboard() {

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(BACKGROUND);
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Top navigation
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel brand = new JPanel(new GridLayout(2, 1));
        brand.setOpaque(false);

        JLabel appName = new JLabel("NOVABANK");
        appName.setFont(new Font("Arial", Font.BOLD, 23));
        appName.setForeground(TEXT);

        JLabel tagline = new JLabel("SMART BANKING SIMULATION");
        tagline.setFont(new Font("Arial", Font.PLAIN, 10));
        tagline.setForeground(MUTED);

        brand.add(appName);
        brand.add(tagline);

        JButton logoutButton = createButton("Logout", new Color(71, 85, 105));
        logoutButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                balance = 0.0;
                transactions.clear();
                showAccountSetup();
            }
        });

        header.add(brand, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        // Account information
        JPanel accountInfo = new JPanel(new GridLayout(2, 1));
        accountInfo.setOpaque(false);

        nameLabel = new JLabel("Hello, " + accountHolder);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 21));
        nameLabel.setForeground(TEXT);

        accountLabel = new JLabel("Account Number: " + accountNumber);
        accountLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        accountLabel.setForeground(MUTED);

        accountInfo.add(nameLabel);
        accountInfo.add(accountLabel);

        // Balance card
        JPanel balanceCard = new JPanel(new BorderLayout(10, 10));
        balanceCard.setBackground(new Color(30, 64, 175));
        balanceCard.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel balanceInfo = new JPanel();
        balanceInfo.setLayout(new BoxLayout(balanceInfo, BoxLayout.Y_AXIS));
        balanceInfo.setOpaque(false);

        JLabel balanceTitle = new JLabel("AVAILABLE BALANCE");
        balanceTitle.setFont(new Font("Arial", Font.BOLD, 12));
        balanceTitle.setForeground(new Color(219, 234, 254));

        balanceLabel = new JLabel("₹ " + moneyFormat.format(balance));
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 36));
        balanceLabel.setForeground(Color.WHITE);

        JLabel accountType = new JLabel("SAVINGS ACCOUNT  •  ACTIVE");
        accountType.setFont(new Font("Arial", Font.PLAIN, 11));
        accountType.setForeground(new Color(191, 219, 254));

        balanceInfo.add(balanceTitle);
        balanceInfo.add(Box.createVerticalStrut(12));
        balanceInfo.add(balanceLabel);
        balanceInfo.add(Box.createVerticalStrut(10));
        balanceInfo.add(accountType);

        balanceCard.add(balanceInfo, BorderLayout.CENTER);

        // Transaction action buttons
        JPanel actions = new JPanel(new GridLayout(1, 3, 15, 0));
        actions.setOpaque(false);

        JButton depositButton = createButton("+  Deposit", GREEN);
        JButton withdrawButton = createButton("-  Withdraw", RED);
        JButton historyButton = createButton("View History", BLUE);

        depositButton.addActionListener(e -> performTransaction(true));
        withdrawButton.addActionListener(e -> performTransaction(false));
        historyButton.addActionListener(e -> showHistory());

        actions.add(depositButton);
        actions.add(withdrawButton);
        actions.add(historyButton);

        // Transaction history table
        JLabel historyTitle = new JLabel("RECENT TRANSACTIONS");
        historyTitle.setFont(new Font("Arial", Font.BOLD, 15));
        historyTitle.setForeground(TEXT);

        String[] columns = {
            "DATE & TIME", "TYPE", "AMOUNT", "STATUS"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(tableModel);
        transactionTable.setRowHeight(35);
        transactionTable.setFont(new Font("Arial", Font.PLAIN, 12));
        transactionTable.setBackground(CARD);
        transactionTable.setForeground(TEXT);
        transactionTable.setGridColor(new Color(51, 65, 85));
        transactionTable.setSelectionBackground(new Color(51, 65, 85));
        transactionTable.setSelectionForeground(Color.WHITE);
        transactionTable.getTableHeader().setBackground(
            new Color(51, 65, 85)
        );
        transactionTable.getTableHeader().setForeground(Color.WHITE);
        transactionTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(
            new Color(51, 65, 85)
        ));
        scrollPane.getViewport().setBackground(CARD);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 12));
        tablePanel.setBackground(CARD);
        tablePanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        tablePanel.add(historyTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        statusLabel = new JLabel("  Your account is ready.");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(MUTED);

        // Center layout
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        center.add(accountInfo);
        center.add(Box.createVerticalStrut(20));
        center.add(balanceCard);
        center.add(Box.createVerticalStrut(20));
        center.add(actions);
        center.add(Box.createVerticalStrut(20));
        center.add(tablePanel);
        center.add(Box.createVerticalStrut(10));
        center.add(statusLabel);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        setContentPane(main);

        refreshDashboard();
        revalidate();
        repaint();
    }

    // ---------------- DEPOSIT AND WITHDRAW ----------------

    private void performTransaction(boolean isDeposit) {

        String title = isDeposit ? "Deposit Money" : "Withdraw Money";

        String input = JOptionPane.showInputDialog(
            this,
            "Enter amount in ₹:",
            title,
            JOptionPane.PLAIN_MESSAGE
        );

        if (input == null) {
            return;
        }

        try {
            double amount = Double.parseDouble(input.trim());

            if (!Double.isFinite(amount) || amount <= 0) {
                showMessage("Please enter a valid positive amount.");
                return;
            }

            if (isDeposit) {
                balance += amount;
                addTransaction("Deposit", amount);
                statusLabel.setText("  Deposit completed successfully.");
                statusLabel.setForeground(GREEN);

                showMessage(
                    "₹ " + moneyFormat.format(amount)
                    + " deposited successfully!"
                );

            } else {

                if (amount > balance) {
                    showMessage("Insufficient balance!");
                    return;
                }

                balance -= amount;
                addTransaction("Withdrawal", amount);
                statusLabel.setText("  Withdrawal completed successfully.");
                statusLabel.setForeground(GREEN);

                showMessage(
                    "₹ " + moneyFormat.format(amount)
                    + " withdrawn successfully!"
                );
            }

            refreshDashboard();

        } catch (NumberFormatException ex) {
            showMessage("Invalid amount. Please enter numbers only.");
        }
    }

    // ---------------- TRANSACTION RECORD ----------------

    private void addTransaction(String type, double amount) {

        String date = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
        );

        String[] transaction = {
            date,
            type,
            "₹ " + moneyFormat.format(amount),
            "SUCCESS"
        };

        transactions.add(0, transaction);
    }

    // ---------------- UPDATE DASHBOARD ----------------

    private void refreshDashboard() {

        balanceLabel.setText("₹ " + moneyFormat.format(balance));

        tableModel.setRowCount(0);

        int count = Math.min(transactions.size(), 5);

        for (int i = 0; i < count; i++) {
            tableModel.addRow(transactions.get(i));
        }
    }

    // ---------------- FULL TRANSACTION HISTORY ----------------

    private void showHistory() {

        if (transactions.isEmpty()) {
            showMessage("No transactions available yet.");
            return;
        }

        String[] columns = {
            "DATE & TIME", "TYPE", "AMOUNT", "STATUS"
        };

        DefaultTableModel historyModel =
            new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

        for (String[] transaction : transactions) {
            historyModel.addRow(transaction);
        }

        JTable historyTable = new JTable(historyModel);
        historyTable.setRowHeight(30);
        historyTable.setFont(new Font("Arial", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setPreferredSize(new Dimension(650, 300));

        JOptionPane.showMessageDialog(
            this,
            scrollPane,
            "Complete Transaction History",
            JOptionPane.PLAIN_MESSAGE
        );
    }

    // ---------------- REUSABLE UI COMPONENTS ----------------

    private JTextField createTextField(String placeholder) {

        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(new Color(15, 23, 42));
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105)),
            new EmptyBorder(12, 12, 12, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        field.setToolTipText(placeholder);

        return field;
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 11));
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(13, 18, 13, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "NovaBank",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ---------------- MAIN METHOD ----------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception e) {
                System.out.println("Using default look and feel.");
            }

            BankAccountSimulation app =
                new BankAccountSimulation();

            app.setVisible(true);
        });
    }
}
