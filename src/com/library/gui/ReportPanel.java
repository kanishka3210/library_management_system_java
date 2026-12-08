package com.library.gui;

import com.library.model.Transaction;
import com.library.service.LibraryService;
import com.library.service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ReportPanel extends JPanel {
    private final ReportService reportService;
    private final LibraryService libraryService;
    private final JTextArea reportArea = new JTextArea();

    public ReportPanel(ReportService reportService, LibraryService libraryService) {
        this.reportService = reportService;
        this.libraryService = libraryService;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton popularBtn = new JButton("Popular Books Report");
        JButton overdueBtn = new JButton("Overdue Items Report");
        JButton clearBtn = new JButton("Clear");
        controls.add(popularBtn);
        controls.add(overdueBtn);
        controls.add(clearBtn);
        add(controls, BorderLayout.NORTH);

        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(reportArea), BorderLayout.CENTER);

        popularBtn.addActionListener(e -> generatePopularBooksReport());
        overdueBtn.addActionListener(e -> generateOverdueReport());
        clearBtn.addActionListener(e -> reportArea.setText(""));
    }

    private void generatePopularBooksReport() {
        try {
            List<String> popular = reportService.getPopularBooks(10);
            StringBuilder sb = new StringBuilder("=== MOST POPULAR BOOKS ===\n\n");
            if (popular.isEmpty()) {
                sb.append("No borrowing records found yet.\n");
            } else {
                for (String entry : popular) {
                    sb.append(entry).append("\n");
                }
            }
            reportArea.setText(sb.toString());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Report error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateOverdueReport() {
        try {
            List<Transaction> overdue = libraryService.getOverdueTransactions();
            StringBuilder sb = new StringBuilder("=== OVERDUE ITEMS REPORT ===\n\n");
            if (overdue.isEmpty()) {
                sb.append("No overdue books right now.\n");
            } else {
                for (Transaction t : overdue) {
                    sb.append(String.format("Tx #%d | Book: %s | Member: %s | Due: %s%n",
                            t.getId(), t.getBookTitle(), t.getMemberName(), t.getDueDate()));
                }
            }
            reportArea.setText(sb.toString());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Report error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}