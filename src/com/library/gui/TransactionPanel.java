package com.library.gui;

import com.library.model.Transaction;
import com.library.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class TransactionPanel extends JPanel {
    private final LibraryService libraryService;
    private final Runnable onDataChanged;
    private final DefaultTableModel tableModel;
    private final JTable txTable;

    public TransactionPanel(LibraryService libraryService, Runnable onDataChanged) {
        this.libraryService = libraryService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton borrowButton = new JButton("Borrow Book");
        JButton returnButton = new JButton("Return Selected");
        JButton refreshButton = new JButton("Refresh");
        toolbar.add(borrowButton);
        toolbar.add(returnButton);
        toolbar.add(refreshButton);
        add(toolbar, BorderLayout.NORTH);

        String[] columns = {"Tx ID", "Book ID", "Book Title", "Member ID", "Member Name",
                "Borrow Date", "Due Date", "Return Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        txTable = new JTable(tableModel);
        add(new JScrollPane(txTable), BorderLayout.CENTER);

        borrowButton.addActionListener(e -> showBorrowDialog());
        returnButton.addActionListener(e -> returnSelectedTransaction());
        refreshButton.addActionListener(e -> refreshTransactions());

        refreshTransactions();
    }

    private void showBorrowDialog() {
        JTextField bookIdField = new JTextField();
        JTextField memberIdField = new JTextField();
        JTextField daysField = new JTextField("14");

        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Book ID:"));
        form.add(bookIdField);
        form.add(new JLabel("Member ID:"));
        form.add(memberIdField);
        form.add(new JLabel("Loan Days:"));
        form.add(daysField);

        int result = JOptionPane.showConfirmDialog(this, form, "Borrow Book",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int bookId = Integer.parseInt(bookIdField.getText().trim());
                int memberId = Integer.parseInt(memberIdField.getText().trim());
                int days = Integer.parseInt(daysField.getText().trim());

                Transaction tx = libraryService.borrowBook(bookId, memberId, days);
                JOptionPane.showMessageDialog(this, "Book borrowed! Due date: " + tx.getDueDate());
                refreshTransactions();
                if (onDataChanged != null) onDataChanged.run();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "IDs and loan days must be valid numbers.",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException | IllegalStateException | SQLException ex) {
                JOptionPane.showMessageDialog(this, "Borrow failed: " + ex.getMessage(),
                        "Transaction Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void returnSelectedTransaction() {
        int row = txTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a transaction row to return.",
                    "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int txId = (int) tableModel.getValueAt(row, 0);
        int bookId = (int) tableModel.getValueAt(row, 1);

        try {
            libraryService.returnBook(txId, bookId);
            JOptionPane.showMessageDialog(this, "Book returned successfully!");
            refreshTransactions();
            if (onDataChanged != null) onDataChanged.run();
        } catch (IllegalStateException | SQLException ex) {
            JOptionPane.showMessageDialog(this, "Return failed: " + ex.getMessage(),
                    "Transaction Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshTransactions() {
        try {
            List<Transaction> list = libraryService.getAllTransactions();
            tableModel.setRowCount(0);
            for (Transaction t : list) {
                tableModel.addRow(new Object[]{
                        t.getId(), t.getBookId(), t.getBookTitle(),
                        t.getMemberId(), t.getMemberName(),
                        t.getBorrowDate(), t.getDueDate(), t.getReturnDate(), t.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load transactions: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}