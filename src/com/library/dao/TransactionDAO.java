package com.library.dao;

import com.library.model.Transaction;
import com.library.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    private final Connection connection;

    public TransactionDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean createTransaction(Transaction tx) throws SQLException {
        String sql = "INSERT INTO transactions (book_id, member_id, borrow_date, due_date, return_date, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, tx.getBookId());
            stmt.setInt(2, tx.getMemberId());
            stmt.setDate(3, Date.valueOf(tx.getBorrowDate()));
            stmt.setDate(4, Date.valueOf(tx.getDueDate()));
            stmt.setDate(5, tx.getReturnDate() != null ? Date.valueOf(tx.getReturnDate()) : null);
            stmt.setString(6, tx.getStatus());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        tx.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean markReturned(int transactionId, Date returnDate) throws SQLException {
        String sql = "UPDATE transactions SET return_date = ?, status = 'RETURNED' " +
                     "WHERE id = ? AND status IN ('BORROWED', 'OVERDUE')";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, returnDate);
            stmt.setInt(2, transactionId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Transaction> getAllTransactions() throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, b.title AS book_title, m.full_name AS member_name " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.id " +
                     "JOIN members m ON t.member_id = m.id " +
                     "ORDER BY t.id DESC";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Transaction> getOverdueTransactions() throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, b.title AS book_title, m.full_name AS member_name " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.id " +
                     "JOIN members m ON t.member_id = m.id " +
                     "WHERE t.return_date IS NULL AND t.due_date < CURRENT_DATE " +
                     "ORDER BY t.due_date ASC";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction tx = new Transaction();
        tx.setId(rs.getInt("id"));
        tx.setBookId(rs.getInt("book_id"));
        tx.setMemberId(rs.getInt("member_id"));
        tx.setBookTitle(rs.getString("book_title"));
        tx.setMemberName(rs.getString("member_name"));

        Date borrow = rs.getDate("borrow_date");
        if (borrow != null) tx.setBorrowDate(borrow.toLocalDate());

        Date due = rs.getDate("due_date");
        if (due != null) tx.setDueDate(due.toLocalDate());

        Date ret = rs.getDate("return_date");
        if (ret != null) tx.setReturnDate(ret.toLocalDate());

        tx.setStatus(rs.getString("status"));
        return tx;
    }
}