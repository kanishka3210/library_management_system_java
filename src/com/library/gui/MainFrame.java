package com.library.gui;

import com.library.service.LibraryService;
import com.library.service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final LibraryService libraryService = new LibraryService();
    private final ReportService reportService = new ReportService();
    private final Map<String, JLabel> statLabels = new LinkedHashMap<>();

    private BookPanel bookPanel;
    private MemberPanel memberPanel;
    private TransactionPanel transactionPanel;

    public MainFrame(String role) {
        setTitle("Library Management System (" + role + ")");
        setSize(1050, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Runnable refreshAll = this::refreshDashboardAndTabs;

        bookPanel = new BookPanel(libraryService, refreshAll);
        memberPanel = new MemberPanel(libraryService, refreshAll);
        transactionPanel = new TransactionPanel(libraryService, refreshAll);
        ReportPanel reportPanel = new ReportPanel(reportService, libraryService);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", createDashboardPanel());
        tabs.addTab("Books", bookPanel);
        tabs.addTab("Members", memberPanel);
        tabs.addTab("Transactions", transactionPanel);
        tabs.addTab("Reports", reportPanel);

        add(tabs);
        refreshStats();
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel header = new JLabel("Library Overview", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 12, 12));
        String[] keys = {
                "Total Books", "Available Books", "Total Members",
                "Active Borrowings", "Overdue Books", "Today's Returns"
        };

        for (String key : keys) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            card.setBackground(Color.WHITE);

            JLabel title = new JLabel(key, SwingConstants.CENTER);
            title.setFont(new Font("SansSerif", Font.PLAIN, 14));

            JLabel value = new JLabel("0", SwingConstants.CENTER);
            value.setFont(new Font("SansSerif", Font.BOLD, 26));
            statLabels.put(key, value);

            card.add(title, BorderLayout.NORTH);
            card.add(value, BorderLayout.CENTER);
            grid.add(card);
        }

        panel.add(grid, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh Dashboard");
        refreshBtn.addActionListener(e -> refreshDashboardAndTabs());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(refreshBtn);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshDashboardAndTabs() {
        refreshStats();
        if (bookPanel != null) bookPanel.refreshBooks();
        if (memberPanel != null) memberPanel.refreshMembers();
        if (transactionPanel != null) transactionPanel.refreshTransactions();
    }

    public void refreshStats() {
        try {
            Map<String, Integer> stats = reportService.getDashboardCounts();
            for (Map.Entry<String, Integer> entry : stats.entrySet()) {
                JLabel lbl = statLabels.get(entry.getKey());
                if (lbl != null) {
                    lbl.setText(String.valueOf(entry.getValue()));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load dashboard stats: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}