package com.library.service;

import com.library.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportService {
    private final Connection connection;

    public ReportService() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public Map<String, Integer> getDashboardCounts() throws SQLException {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("Total Books", queryInt("SELECT COALESCE(SUM(quantity), 0) FROM books"));
        stats.put("Available Books", queryInt("SELECT COALESCE(SUM(available), 0) FROM books"));
        stats.put("Total Members", queryInt("SELECT COUNT(*) FROM members"));
        stats.put("Active Borrowings", queryInt("SELECT COUNT(*) FROM transactions WHERE return_date IS NULL"));
        stats.put("Overdue Books", queryInt("SELECT COUNT(*) FROM transactions WHERE return_date IS NULL AND due_date < CURRENT_DATE"));
        stats.put("Today's Returns", queryInt("SELECT COUNT(*) FROM transactions WHERE return_date = CURRENT_DATE"));
        return stats;
    }

    public List<String> getPopularBooks(int limit) throws SQLException {
        List<String> results = new ArrayList<>();
        String sql = "SELECT b.title, COUNT(t.id) AS borrow_count " +
                     "FROM transactions t JOIN books b ON t.book_id = b.id " +
                     "GROUP BY b.id, b.title ORDER BY borrow_count DESC LIMIT ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                int rank = 1;
                while (rs.next()) {
                    results.add(rank++ + ". " + rs.getString("title") + " — " + rs.getInt("borrow_count") + " borrowings");
                }
            }
        }
        return results;
    }

    private int queryInt(String sql) throws SQLException {
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}