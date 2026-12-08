package com.library.gui;

import com.library.model.Book;
import com.library.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class BookPanel extends JPanel {
    private final LibraryService libraryService;
    private final Runnable onDataChanged;
    private final DefaultTableModel tableModel;
    private final JTable booksTable;
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> searchCriterion = new JComboBox<>(
            new String[]{"Title", "Author", "ISBN", "Genre"});

    public BookPanel(LibraryService libraryService, Runnable onDataChanged) {
        this.libraryService = libraryService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top toolbar + search
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Book");
        JButton deleteButton = new JButton("Delete Selected");
        JButton refreshButton = new JButton("Refresh");
        actionPanel.add(addButton);
        actionPanel.add(deleteButton);
        actionPanel.add(refreshButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchCriterion);
        JButton searchButton = new JButton("Search");
        searchPanel.add(searchButton);

        topPanel.add(actionPanel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "ISBN", "Title", "Author", "Genre", "Year", "Quantity", "Available"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        booksTable = new JTable(tableModel);
        add(new JScrollPane(booksTable), BorderLayout.CENTER);

        // Listeners
        addButton.addActionListener(e -> showAddBookDialog());
        deleteButton.addActionListener(e -> deleteSelectedBook());
        refreshButton.addActionListener(e -> refreshBooks());
        searchButton.addActionListener(e -> searchBooks());

        refreshBooks();
    }

    private void showAddBookDialog() {
        JTextField isbnField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField genreField = new JTextField();
        JTextField yearField = new JTextField("2025");
        JTextField qtyField = new JTextField("1");

        JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));
        form.add(new JLabel("ISBN (10 or 13 digits):"));
        form.add(isbnField);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Author:"));
        form.add(authorField);
        form.add(new JLabel("Genre:"));
        form.add(genreField);
        form.add(new JLabel("Publication Year:"));
        form.add(yearField);
        form.add(new JLabel("Quantity:"));
        form.add(qtyField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add New Book",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int year = Integer.parseInt(yearField.getText().trim());
                int qty = Integer.parseInt(qtyField.getText().trim());

                Book book = new Book(
                        isbnField.getText().trim(),
                        titleField.getText().trim(),
                        authorField.getText().trim(),
                        genreField.getText().trim(),
                        year,
                        qty
                );
                libraryService.addBook(book);
                JOptionPane.showMessageDialog(this, "Book added successfully (ID: " + book.getId() + ").");
                refreshBooks();
                if (onDataChanged != null) onDataChanged.run();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Year and Quantity must be valid numbers.",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException | SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not add book: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedBook() {
        int row = booksTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a book row to delete.",
                    "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int bookId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete book ID " + bookId + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                libraryService.deleteBook(bookId);
                refreshBooks();
                if (onDataChanged != null) onDataChanged.run();
            } catch (IllegalStateException | SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Delete Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchBooks() {
        String criterion = (String) searchCriterion.getSelectedItem();
        String keyword = searchField.getText();
        try {
            populateTable(libraryService.searchBooks(criterion, keyword));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search failed: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshBooks() {
        try {
            populateTable(libraryService.getAllBooks());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load books: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateTable(List<Book> books) {
        tableModel.setRowCount(0);
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                    b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                    b.getGenre(), b.getPublicationYear(), b.getQuantity(), b.getAvailable()
            });
        }
    }
}