package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.MemberDAO;
import com.library.dao.TransactionDAO;
import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Transaction;
import com.library.util.DatabaseConnection;
import com.library.util.ValidationUtils;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LibraryService {
    private static final int DEFAULT_LOAN_DAYS = 14;

    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    private final TransactionDAO transactionDAO;
    private final Connection connection;

    public LibraryService() {
        this.bookDAO = new BookDAO();
        this.memberDAO = new MemberDAO();
        this.transactionDAO = new TransactionDAO();
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public void addBook(Book book) throws SQLException {
        if (ValidationUtils.isBlank(book.getIsbn()) || !ValidationUtils.isValidIsbn(book.getIsbn())) {
            throw new IllegalArgumentException("ISBN must be 10 or 13 digits.");
        }
        if (ValidationUtils.isBlank(book.getTitle()) || ValidationUtils.isBlank(book.getAuthor())) {
            throw new IllegalArgumentException("Book title and author are required.");
        }
        if (!ValidationUtils.isValidYear(book.getPublicationYear())) {
            throw new IllegalArgumentException("Invalid publication year.");
        }
        if (book.getQuantity() < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        if (book.getAvailable() > book.getQuantity()) {
            book.setAvailable(book.getQuantity());
        }
        bookDAO.addBook(book);
    }

    public List<Book> getAllBooks() throws SQLException {
        return bookDAO.getAllBooks();
    }

    public List<Book> searchBooks(String criterion, String keyword) throws SQLException {
        if (ValidationUtils.isBlank(keyword)) {
            return bookDAO.getAllBooks();
        }
        return bookDAO.searchBooks(criterion, keyword.trim());
    }

    public void deleteBook(int bookId) throws SQLException {
        if (!bookDAO.deleteBook(bookId)) {
            throw new IllegalStateException("Could not delete book. It may be referenced by existing transactions.");
        }
    }

    public void registerMember(Member member) throws SQLException {
        if (ValidationUtils.isBlank(member.getMemberCode()) || ValidationUtils.isBlank(member.getFullName())) {
            throw new IllegalArgumentException("Member code and full name are required.");
        }
        if (!ValidationUtils.isValidEmail(member.getEmail())) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (!ValidationUtils.isValidPhone(member.getPhone())) {
            throw new IllegalArgumentException("Please enter a valid phone number.");
        }
        if (ValidationUtils.isBlank(member.getStatus())) {
            member.setStatus("ACTIVE");
        }
        if (member.getJoinedDate() == null) {
            member.setJoinedDate(LocalDate.now());
        }
        memberDAO.addMember(member);
    }

    public List<Member> getAllMembers() throws SQLException {
        return memberDAO.getAllMembers();
    }

    public Transaction borrowBook(int bookId, int memberId, int loanDays) throws SQLException {
        int days = loanDays > 0 ? loanDays : DEFAULT_LOAN_DAYS;
        boolean previousAutoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);

            Book book = bookDAO.findById(bookId);
            if (book == null) {
                throw new IllegalArgumentException("Book not found.");
            }
            if (book.getAvailable() <= 0) {
                throw new IllegalStateException("No copies available for borrowing.");
            }

            Member member = memberDAO.findById(memberId);
            if (member == null) {
                throw new IllegalArgumentException("Member not found.");
            }
            if (!"ACTIVE".equalsIgnoreCase(member.getStatus())) {
                throw new IllegalStateException("Member account is not ACTIVE.");
            }

            boolean updated = bookDAO.updateAvailability(bookId, -1);
            if (!updated) {
                throw new IllegalStateException("Failed to decrement available book count.");
            }

            LocalDate today = LocalDate.now();
            Transaction tx = new Transaction(bookId, memberId, today, today.plusDays(days), "BORROWED");
            transactionDAO.createTransaction(tx);

            connection.commit();
            return tx;
        } catch (Exception e) {
            connection.rollback();
            if (e instanceof SQLException) throw (SQLException) e;
            if (e instanceof RuntimeException) throw (RuntimeException) e;
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    public void returnBook(int transactionId, int bookId) throws SQLException {
        boolean previousAutoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);

            boolean marked = transactionDAO.markReturned(transactionId, Date.valueOf(LocalDate.now()));
            if (!marked) {
                throw new IllegalStateException("Transaction already returned or not found.");
            }

            boolean restored = bookDAO.updateAvailability(bookId, 1);
            if (!restored) {
                throw new IllegalStateException("Failed to restore book availability.");
            }

            connection.commit();
        } catch (Exception e) {
            connection.rollback();
            if (e instanceof SQLException) throw (SQLException) e;
            if (e instanceof RuntimeException) throw (RuntimeException) e;
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    public List<Transaction> getAllTransactions() throws SQLException {
        return transactionDAO.getAllTransactions();
    }

    public List<Transaction> getOverdueTransactions() throws SQLException {
        return transactionDAO.getOverdueTransactions();
    }
}