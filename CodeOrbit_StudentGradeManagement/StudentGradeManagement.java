
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class StudentGradeManagement extends JFrame {

    private final Color NAVY = new Color(25, 38, 65);
    private final Color BLUE = new Color(55, 105, 190);
    private final Color TEAL = new Color(20, 160, 150);
    private final Color BG = new Color(244, 247, 252);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(45, 55, 75);
    private final Color MUTED = new Color(125, 135, 150);

    private ArrayList<Student> students = new ArrayList<>();

    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;

    private JLabel totalValue;
    private JLabel averageValue;
    private JLabel highestValue;
    private JLabel lowestValue;

    private final String FILE_NAME = "students.csv";

    public StudentGradeManagement() {

        setTitle("EduTrack | Student Management");
        setSize(1250, 760);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        loadStudents();

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        refreshTable();
        setVisible(true);
    }

    // SIDEBAR
    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 18, 20, 18));

        JLabel logo = new JLabel("  EduTrack");
        logo.setFont(new Font("SansSerif", Font.BOLD, 27));
        logo.setForeground(WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("  STUDENT MANAGEMENT");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 10));
        subtitle.setForeground(new Color(170, 185, 210));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);

        sidebar.add(Box.createVerticalStrut(55));

        JLabel menuTitle = new JLabel("  MAIN MENU");
        menuTitle.setForeground(new Color(150, 165, 190));
        menuTitle.setFont(new Font("SansSerif", Font.BOLD, 11));

        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(15));

        sidebar.add(sidebarButton("▦   Dashboard", true));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(sidebarButton("▤   Students", false));

        sidebar.add(Box.createVerticalGlue());

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(new Color(39, 54, 83));
        info.setBorder(new EmptyBorder(15, 12, 15, 12));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setMaximumSize(new Dimension(190, 100));

        JLabel version = new JLabel("EDUTRACK");
        version.setForeground(WHITE);
        version.setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel versionText = new JLabel("Student Grade System");
        versionText.setForeground(new Color(185, 195, 215));
        versionText.setFont(new Font("SansSerif", Font.PLAIN, 11));

        info.add(version);
        info.add(Box.createVerticalStrut(6));
        info.add(versionText);

        sidebar.add(info);

        return sidebar;
    }

    private JButton sidebarButton(String text, boolean selected) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(WHITE);
        button.setBackground(selected ? BLUE : NAVY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(13, 12, 13, 12));
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(190, 48));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            if (text.contains("Students")) {
                searchField.setText("");
                table.clearSelection();
            }
        });

        return button;
    }

    // MAIN DASHBOARD
    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(25, 28, 25, 28));

        main.add(createTopBar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(18, 18));
        center.setBackground(BG);

        center.add(createStatistics(), BorderLayout.NORTH);
        center.add(createStudentSection(), BorderLayout.CENTER);

        main.add(center, BorderLayout.CENTER);

        return main;
    }

    // TOP BAR
    private JPanel createTopBar() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setBackground(BG);

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("SansSerif", Font.BOLD, 27));
        heading.setForeground(NAVY);

        JLabel description = new JLabel(
                "Manage student records and academic performance");

        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(MUTED);

        titles.add(heading);
        titles.add(Box.createVerticalStrut(5));
        titles.add(description);

        JButton addButton = styledButton("+  Add Student", TEAL);

        addButton.addActionListener(e -> showStudentDialog(null));

        panel.add(titles, BorderLayout.WEST);
        panel.add(addButton, BorderLayout.EAST);

        return panel;
    }

    // STATISTIC CARDS
    private JPanel createStatistics() {

        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 15));
        panel.setBackground(BG);

        totalValue = new JLabel("0");
        averageValue = new JLabel("0.00");
        highestValue = new JLabel("0.00");
        lowestValue = new JLabel("0.00");

        panel.add(createCard("TOTAL STUDENTS", totalValue,
                new Color(55, 105, 190)));

        panel.add(createCard("CLASS AVERAGE", averageValue,
                new Color(20, 160, 150)));

        panel.add(createCard("HIGHEST AVERAGE", highestValue,
                new Color(225, 150, 50)));

        panel.add(createCard("LOWEST AVERAGE", lowestValue,
                new Color(160, 105, 190)));

        return panel;
    }

    private JPanel createCard(String title, JLabel value, Color accent) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(230, 235, 243), 1, true),
                new EmptyBorder(17, 16, 17, 16)));

        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(MUTED);

        value.setFont(new Font("SansSerif", Font.BOLD, 29));
        value.setForeground(accent);

        card.add(label);
        card.add(Box.createVerticalStrut(13));
        card.add(value);

        return card;
    }

    // STUDENT TABLE SECTION
    private JPanel createStudentSection() {

        JPanel section = new JPanel(new BorderLayout(15, 15));
        section.setBackground(WHITE);

        section.setBorder(new CompoundBorder(
                new LineBorder(new Color(230, 235, 243), 1, true),
                new EmptyBorder(20, 20, 20, 20)));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setBackground(WHITE);

        JLabel title = new JLabel("Student Records");
        title.setFont(new Font("SansSerif", Font.BOLD, 19));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel("View and manage student details");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(WHITE);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setBackground(WHITE);

        searchField = new JTextField(15);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(190, 36));
        searchField.setBorder(new CompoundBorder(
                new LineBorder(new Color(215, 222, 235), 1, true),
                new EmptyBorder(5, 10, 5, 10)));

        JButton clearSearch = styledButton("Clear", NAVY);

        searchPanel.add(searchField);
        searchPanel.add(clearSearch);

        heading.add(titlePanel, BorderLayout.WEST);
        heading.add(searchPanel, BorderLayout.EAST);

        String[] columns = {
                "Roll Number", "Student Name",
                "Subject 1", "Subject 2", "Subject 3",
                "Total", "Average", "Grade"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(38);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(220, 237, 250));
        table.setSelectionForeground(NAVY);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(238, 241, 246));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setBackground(new Color(235, 241, 249));
        header.setForeground(NAVY);
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean selected,
                    boolean focus, int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, selected, focus, row, column);

                if (!selected) {
                    c.setBackground(row % 2 == 0
                            ? WHITE : new Color(247, 249, 252));
                    c.setForeground(TEXT);
                }

                setBorder(new EmptyBorder(5, 9, 5, 9));

                return c;
            }
        });

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0));
        actions.setBackground(WHITE);

        JButton editButton = styledButton("Edit Selected", BLUE);
        JButton deleteButton = styledButton("Delete Selected",
                new Color(195, 70, 75));
        JButton refreshButton = styledButton("Refresh", NAVY);

        editButton.addActionListener(e -> editSelectedStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        refreshButton.addActionListener(e -> refreshTable());

        actions.add(refreshButton);
        actions.add(editButton);
        actions.add(deleteButton);

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            public void insertUpdate(DocumentEvent e) {
                filterTable();
            }

            public void removeUpdate(DocumentEvent e) {
                filterTable();
            }

            public void changedUpdate(DocumentEvent e) {
                filterTable();
            }
        });

        clearSearch.addActionListener(e -> searchField.setText(""));

        section.add(heading, BorderLayout.NORTH);
        section.add(scroll, BorderLayout.CENTER);
        section.add(actions, BorderLayout.SOUTH);

        return section;
    }

    // BUTTON DESIGN
    private JButton styledButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 16, 11, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ADD OR EDIT STUDENT DIALOG
    private void showStudentDialog(Student existing) {

        JDialog dialog = new JDialog(this,
                existing == null ? "Add New Student" : "Edit Student",
                true);

        dialog.setSize(450, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(WHITE);
        panel.setBorder(new EmptyBorder(25, 28, 25, 28));

        JLabel heading = new JLabel(
                existing == null ? "Add Student Details" : "Update Student Details");

        heading.setFont(new Font("SansSerif", Font.BOLD, 21));
        heading.setForeground(NAVY);

        JPanel form = new JPanel(new GridLayout(5, 2, 12, 17));
        form.setBackground(WHITE);

        JTextField roll = new JTextField();
        JTextField name = new JTextField();
        JTextField s1 = new JTextField();
        JTextField s2 = new JTextField();
        JTextField s3 = new JTextField();

        JTextField[] fields = {roll, name, s1, s2, s3};

        String[] labels = {
                "Roll Number", "Student Name",
                "Subject 1 Marks", "Subject 2 Marks",
                "Subject 3 Marks"
        };

        for (int i = 0; i < labels.length; i++) {
            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("SansSerif", Font.BOLD, 12));
            label.setForeground(TEXT);

            fields[i].setFont(new Font("SansSerif", Font.PLAIN, 13));
            fields[i].setBorder(new CompoundBorder(
                    new LineBorder(new Color(215, 222, 235), 1, true),
                    new EmptyBorder(7, 9, 7, 9)));

            form.add(label);
            form.add(fields[i]);
        }

        if (existing != null) {
            roll.setText(existing.getRollNumber());
            name.setText(existing.getName());
            s1.setText(String.valueOf(existing.getSubject1()));
            s2.setText(String.valueOf(existing.getSubject2()));
            s3.setText(String.valueOf(existing.getSubject3()));
            roll.setEditable(false);
        }

        JButton save = styledButton(
                existing == null ? "Save Student" : "Update Student", TEAL);

        JButton cancel = styledButton("Cancel", NAVY);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(WHITE);
        buttons.add(cancel);
        buttons.add(save);

        save.addActionListener(e -> {

            try {
                String rollNo = roll.getText().trim();
                String studentName = name.getText().trim();

                if (rollNo.isEmpty() || studentName.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Roll number and name are required.");
                }

                double m1 = Double.parseDouble(s1.getText().trim());
                double m2 = Double.parseDouble(s2.getText().trim());
                double m3 = Double.parseDouble(s3.getText().trim());

                if (!validMarks(m1, m2, m3)) {
                    throw new IllegalArgumentException(
                            "Marks must be between 0 and 100.");
                }

                if (existing == null) {

                    for (Student student : students) {
                        if (student.getRollNumber()
                                .equalsIgnoreCase(rollNo)) {
                            throw new IllegalArgumentException(
                                    "Roll number already exists.");
                        }
                    }

                    students.add(new Student(
                            rollNo, studentName, m1, m2, m3));

                } else {
                    existing.updateDetails(studentName, m1, m2, m3);
                }

                saveStudents();
                refreshTable();

                dialog.dispose();

                JOptionPane.showMessageDialog(this,
                        existing == null
                                ? "Student added successfully!"
                                : "Student updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Enter valid numeric marks.",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE);

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog,
                        ex.getMessage(),
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        cancel.addActionListener(e -> dialog.dispose());

        panel.add(heading, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // EDIT SELECTED STUDENT
    private void editSelectedStudent() {

        Student selected = getSelectedStudent();

        if (selected == null) {
            showMessage("Select a student to edit.");
            return;
        }

        showStudentDialog(selected);
    }

    // DELETE STUDENT
    private void deleteStudent() {

        Student selected = getSelectedStudent();

        if (selected == null) {
            showMessage("Select a student to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete student " + selected.getName() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            students.remove(selected);

            saveStudents();
            refreshTable();

            showMessage("Student deleted successfully!");
        }
    }

    private Student getSelectedStudent() {

        int row = table.getSelectedRow();

        if (row == -1) return null;

        int modelRow = table.convertRowIndexToModel(row);

        String roll = model.getValueAt(modelRow, 0).toString();

        for (Student s : students) {
            if (s.getRollNumber().equalsIgnoreCase(roll)) {
                return s;
            }
        }

        return null;
    }

    // SEARCH FILTER
    private void filterTable() {

        String search = searchField.getText().trim();

        if (search.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(search), 0, 1));
        }
    }

    // UPDATE TABLE
    private void refreshTable() {

        model.setRowCount(0);

        for (Student s : students) {

            model.addRow(new Object[] {
                    s.getRollNumber(),
                    s.getName(),
                    s.getSubject1(),
                    s.getSubject2(),
                    s.getSubject3(),
                    s.getTotal(),
                    String.format("%.2f", s.getAverage()),
                    s.getGrade()
            });
        }

        updateDashboard();
    }

    // DASHBOARD STATISTICS
    private void updateDashboard() {

        totalValue.setText(String.valueOf(students.size()));

        if (students.isEmpty()) {
            averageValue.setText("0.00");
            highestValue.setText("0.00");
            lowestValue.setText("0.00");
            return;
        }

        double total = 0;
        double highest = 0;
        double lowest = 100;

        for (Student s : students) {

            double average = s.getAverage();

            total += average;
            highest = Math.max(highest, average);
            lowest = Math.min(lowest, average);
        }

        averageValue.setText(String.format("%.2f",
                total / students.size()));

        highestValue.setText(String.format("%.2f", highest));
        lowestValue.setText(String.format("%.2f", lowest));
    }

    // VALIDATE MARKS
    private boolean validMarks(double a, double b, double c) {

        return a >= 0 && a <= 100
                && b >= 0 && b <= 100
                && c >= 0 && c <= 100;
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    // SAVE CSV
    private void saveStudents() {

        try (PrintWriter writer = new PrintWriter(
                new FileWriter(FILE_NAME))) {

            for (Student s : students) {

                writer.println(
                        csv(s.getRollNumber()) + ","
                        + csv(s.getName()) + ","
                        + s.getSubject1() + ","
                        + s.getSubject2() + ","
                        + s.getSubject3()
                );
            }

        } catch (IOException ex) {
            showMessage("Unable to save student records.");
        }
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // LOAD CSV
    private void loadStudents() {

        File file = new File(FILE_NAME);

        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                try {
                    List<String> data = parseCSV(line);

                    if (data.size() != 5) continue;

                    String roll = data.get(0);
                    String name = data.get(1);

                    double a = Double.parseDouble(data.get(2));
                    double b = Double.parseDouble(data.get(3));
                    double c = Double.parseDouble(data.get(4));

                    if (roll.isBlank() || name.isBlank()
                            || !validMarks(a, b, c)) continue;

                    boolean duplicate = false;

                    for (Student s : students) {
                        if (s.getRollNumber().equalsIgnoreCase(roll)) {
                            duplicate = true;
                            break;
                        }
                    }

                    if (!duplicate) {
                        students.add(new Student(roll, name, a, b, c));
                    }

                } catch (Exception ex) {
                    System.out.println("Skipping invalid CSV record.");
                }
            }

        } catch (IOException ex) {
            System.out.println("Unable to load student records.");
        }
    }

    // CSV PARSER
    private List<String> parseCSV(String line) {

        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {

            char ch = line.charAt(i);

            if (ch == '"') {

                if (quoted && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }

            } else if (ch == ',' && !quoted) {

                values.add(current.toString());
                current.setLength(0);

            } else {
                current.append(ch);
            }
        }

        values.add(current.toString());

        return values;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new StudentGradeManagement();
        });
    }
}
