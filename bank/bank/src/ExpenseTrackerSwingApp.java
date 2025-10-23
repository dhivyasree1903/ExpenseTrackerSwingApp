import java.awt.*;
import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;

/**
 * A complete Java Swing Expense Tracker application in a single file.
 * This class acts as the main JFrame (the View/UI).
 * It contains inner classes for:
 * - Transaction (the Model)
 * - ExpenseTracker (the Service/Logic)
 * - TransactionTableModel (the JTable adapter)
 */
public class ExpenseTrackerSwingApp extends JFrame {

    // --- Core Logic ---
    private final ExpenseTracker tracker;

    // --- UI Components ---
    private JTabbedPane tabbedPane;

    // --- "Add Transaction" Panel ---
    private JComboBox<String> typeComboBox;
    private JTextField amountField;
    private JTextField descriptionField;
    private JTextField categoryField;
    private JTextField dateField;
    private JButton addButton;

    // --- "View Transactions" Panel ---
    private JTable transactionTable;
    private TransactionTableModel tableModel;
    private JLabel totalIncomeLabel;
    private JLabel totalExpenseLabel;
    private JLabel netBalanceLabel;

    /**
     * Main entry point for the application.
     */
    public static void main(String[] args) {
        // Run the GUI creation on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new ExpenseTrackerSwingApp().setVisible(true);
        });
    }

    /**
     * Constructor for the main GUI.
     */
    public ExpenseTrackerSwingApp() {
        this.tracker = new ExpenseTracker();

        // --- Frame Setup ---
        setTitle("Expense Tracker");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // --- Main Tabbed Pane ---
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Add Transaction", createAddPanel());
        tabbedPane.addTab("View Transactions", createViewPanel());

        // Add listener to refresh data when "View" tab is selected
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) { // 1 is the index for "View Transactions"
                refreshData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);

        // Load initial data
        refreshData();
    }

    /**
     * Creates the "Add Transaction" panel with its form.
     */
    private JPanel createAddPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Padding
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Form Fields ---
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Type:"), gbc);
        typeComboBox = new JComboBox<>(new String[]{"Expense", "Income"});
        gbc.gridx = 1; panel.add(typeComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Amount: $"), gbc);
        amountField = new JTextField(20);
        gbc.gridx = 1; panel.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Description:"), gbc);
        descriptionField = new JTextField(20);
        gbc.gridx = 1; panel.add(descriptionField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Category:"), gbc);
        categoryField = new JTextField(20);
        gbc.gridx = 1; panel.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        dateField = new JTextField(20);
        dateField.setText(LocalDate.now().format(Transaction.DATE_FORMAT));
        gbc.gridx = 1; panel.add(dateField, gbc);

        // --- Add Button ---
        addButton = new JButton("Add Transaction");
        gbc.gridx = 1; gbc.gridy = 5;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(addButton, gbc);

        // --- Button Action Listener (Controller Logic) ---
        addButton.addActionListener(e -> addTransaction());

        return panel;
    }

    /**
     * Creates the "View Transactions" panel with the table and summary.
     */
    private JPanel createViewPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // --- Table ---
        tableModel = new TransactionTableModel(tracker.getAllTransactions());
        transactionTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(transactionTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // --- Summary Panel ---
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalIncomeLabel = new JLabel("Income: $0.00");
        totalExpenseLabel = new JLabel("Expense: $0.00");
        netBalanceLabel = new JLabel("Balance: $0.00");

        Font summaryFont = new Font("Arial", Font.BOLD, 14);
        totalIncomeLabel.setFont(summaryFont);
        totalExpenseLabel.setFont(summaryFont);
        netBalanceLabel.setFont(summaryFont);

        totalIncomeLabel.setForeground(new Color(0, 153, 51)); // Green
        totalExpenseLabel.setForeground(Color.RED);

        summaryPanel.add(totalIncomeLabel);
        summaryPanel.add(Box.createHorizontalStrut(20)); // Spacer
        summaryPanel.add(totalExpenseLabel);
        summaryPanel.add(Box.createHorizontalStrut(20)); // Spacer
        summaryPanel.add(netBalanceLabel);

        panel.add(summaryPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Handles the logic for adding a new transaction.
     */
    private void addTransaction() {
        try {
            // 1. Get data from fields
            String type = (String) typeComboBox.getSelectedItem();
            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            String description = descriptionField.getText().trim();
            String category = categoryField.getText().trim();
            LocalDate date = LocalDate.parse(dateField.getText().trim(), Transaction.DATE_FORMAT);

            // 2. Validate data
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be positive.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (description.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Description and Category cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 3. Create and add transaction
            Transaction t = new Transaction(amount, description, type, category, date);
            tracker.addTransaction(t);

            // 4. Show success and clear fields
            JOptionPane.showMessageDialog(this, "Transaction added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearAddForm();

            // 5. Refresh the view tab data
            refreshData();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid amount format. Please enter a number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "An error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Helper method to clear the add transaction form.
     */
    private void clearAddForm() {
        amountField.setText("");
        descriptionField.setText("");
        categoryField.setText("");
        dateField.setText(LocalDate.now().format(Transaction.DATE_FORMAT));
        typeComboBox.setSelectedIndex(0);
    }

    /**
     * Refreshes the data in the table and the summary labels.
     */
    private void refreshData() {
        // Refresh table
        tableModel.setTransactions(tracker.getAllTransactions());

        // Refresh summary
        BigDecimal totalIncome = tracker.calculateTotalByType("Income");
        BigDecimal totalExpense = tracker.calculateTotalByType("Expense");
        BigDecimal netBalance = tracker.calculateBalance();

        totalIncomeLabel.setText(String.format("Income: $%,.2f", totalIncome));
        totalExpenseLabel.setText(String.format("Expense: $%,.2f", totalExpense));
        netBalanceLabel.setText(String.format("Balance: $%,.2f", netBalance));

        // Set balance color
        if (netBalance.compareTo(BigDecimal.ZERO) < 0) {
            netBalanceLabel.setForeground(Color.RED);
        } else {
            netBalanceLabel.setForeground(new Color(0, 153, 51));
        }
    }


    // -----------------------------------------------------------------
    // --- INNER CLASS: Transaction (The Model) ---
    // -----------------------------------------------------------------
    /**
     * Model class representing a single financial transaction.
     */
    private static class Transaction {
        private BigDecimal amount;
        private String description;
        private String type;
        private String category;
        private LocalDate date;

        public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        private static final String FILE_DELIMITER = ",";

        // Constructor for new entries
        public Transaction(BigDecimal amount, String description, String type, String category, LocalDate date) {
            this.amount = amount.abs();
            this.description = description;
            this.type = type;
            this.category = category;
            this.date = date;
        }

        // Constructor for loading from file (String date)
        public Transaction(BigDecimal amount, String description, String type, String category, String dateString) {
            this(amount, description, type, category, LocalDate.parse(dateString, DATE_FORMAT));
        }

        // Getters
        public BigDecimal getAmount() { return amount; }
        public String getDescription() { return description; }
        public String getType() { return type; }
        public String getCategory() { return category; }
        public LocalDate getDate() { return date; }

        /**
         * Converts the transaction into a format suitable for saving to a file (CSV-like).
         */
        public String toFileString() {
            return amount + FILE_DELIMITER
                    + description.replace(FILE_DELIMITER, "") + FILE_DELIMITER
                    + type + FILE_DELIMITER
                    + category + FILE_DELIMITER
                    + date.format(DATE_FORMAT);
        }
    }


    // -----------------------------------------------------------------
    // --- INNER CLASS: ExpenseTracker (The Service/Logic) ---
    // -----------------------------------------------------------------
    /**
     * Manages the list of transactions and handles file persistence.
     */
    private static class ExpenseTracker {
        private List<Transaction> transactions;
        private static final String FILE_NAME = "transactions.csv";
        private static final String FILE_DELIMITTER_REGEX = ",";

        public ExpenseTracker() {
            this.transactions = new ArrayList<>();
            loadTransactions();
        }

        public void addTransaction(Transaction t) {
            this.transactions.add(t);
            // Sort by date (newest first)
            this.transactions.sort(Comparator.comparing(Transaction::getDate).reversed());
            saveTransactions();
        }

        public List<Transaction> getAllTransactions() {
            // Return a copy to prevent modification from outside
            return new ArrayList<>(transactions);
        }

        public BigDecimal calculateBalance() {
            BigDecimal balance = BigDecimal.ZERO;
            for (Transaction t : transactions) {
                if (t.getType().equalsIgnoreCase("Income")) {
                    balance = balance.add(t.getAmount());
                } else if (t.getType().equalsIgnoreCase("Expense")) {
                    balance = balance.subtract(t.getAmount());
                }
            }
            return balance;
        }

        public BigDecimal calculateTotalByType(String type) {
            return transactions.stream()
                    .filter(t -> t.getType().equalsIgnoreCase(type))
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        private void saveTransactions() {
            try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
                for (Transaction t : transactions) {
                    writer.println(t.toFileString());
                }
            } catch (IOException e) {
                System.err.println("Error saving data: " + e.getMessage());
                e.printStackTrace();
            }
        }

        private void loadTransactions() {
            File file = new File(FILE_NAME);
            if (!file.exists()) {
                return;
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(FILE_DELIMITTER_REGEX, 5);
                    if (parts.length == 5) {
                        try {
                            BigDecimal amount = new BigDecimal(parts[0].trim());
                            String description = parts[1].trim();
                            String type = parts[2].trim();
                            String category = parts[3].trim();
                            String dateString = parts[4].trim();
                            transactions.add(new Transaction(amount, description, type, category, dateString));
                        } catch (Exception e) {
                            System.err.println("Skipping malformed transaction line: " + line);
                        }
                    }
                }
                // Sort the loaded data
                this.transactions.sort(Comparator.comparing(Transaction::getDate).reversed());
            } catch (IOException e) {
                System.err.println("Error loading data: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }


    // -----------------------------------------------------------------
    // --- INNER CLASS: TransactionTableModel (The JTable Adapter) ---
    // -----------------------------------------------------------------
    /**
     * A custom TableModel to bridge the JTable and the List<Transaction>.
     */
    private static class TransactionTableModel extends AbstractTableModel {

        private List<Transaction> transactions;
        private final String[] columnNames = {"Date", "Type", "Category", "Description", "Amount"};

        public TransactionTableModel(List<Transaction> transactions) {
            this.transactions = transactions;
        }

        public void setTransactions(List<Transaction> transactions) {
            this.transactions = transactions;
            fireTableDataChanged(); // Notify the table that the data has changed
        }

        @Override
        public int getRowCount() {
            return transactions.size();
        }

        @Override
        public int getColumnCount() {
            return columnNames.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnNames[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Transaction t = transactions.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return t.getDate().format(Transaction.DATE_FORMAT);
                case 1:
                    return t.getType();
                case 2:
                    return t.getCategory();
                case 3:
                    return t.getDescription();
                case 4:
                    // Format amount with a sign
                    String sign = t.getType().equals("Income") ? "+" : "-";
                    return String.format("%s%,.2f", sign, t.getAmount());
                default:
                    return null;
            }
        }
    }
}