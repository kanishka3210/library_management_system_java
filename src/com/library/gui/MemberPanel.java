package com.library.gui;

import com.library.model.Member;
import com.library.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MemberPanel extends JPanel {
    private final LibraryService libraryService;
    private final Runnable onDataChanged;
    private final DefaultTableModel tableModel;
    private final JTable membersTable;

    public MemberPanel(LibraryService libraryService, Runnable onDataChanged) {
        this.libraryService = libraryService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton registerButton = new JButton("Register Member");
        JButton refreshButton = new JButton("Refresh");
        toolbar.add(registerButton);
        toolbar.add(refreshButton);
        add(toolbar, BorderLayout.NORTH);

        String[] columns = {"ID", "Member Code", "Full Name", "Email", "Phone", "Status", "Joined Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        membersTable = new JTable(tableModel);
        add(new JScrollPane(membersTable), BorderLayout.CENTER);

        registerButton.addActionListener(e -> showRegisterMemberDialog());
        refreshButton.addActionListener(e -> refreshMembers());

        refreshMembers();
    }

    private void showRegisterMemberDialog() {
        JTextField codeField = new JTextField("M001");
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});

        JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));
        form.add(new JLabel("Member Code:"));
        form.add(codeField);
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Address:"));
        form.add(addressField);
        form.add(new JLabel("Status:"));
        form.add(statusBox);

        int result = JOptionPane.showConfirmDialog(this, form, "Register New Member",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Member member = new Member(
                        codeField.getText().trim(),
                        nameField.getText().trim(),
                        emailField.getText().trim(),
                        phoneField.getText().trim(),
                        addressField.getText().trim(),
                        (String) statusBox.getSelectedItem()
                );
                libraryService.registerMember(member);
                JOptionPane.showMessageDialog(this, "Member registered successfully!");
                refreshMembers();
                if (onDataChanged != null) onDataChanged.run();
            } catch (IllegalArgumentException | SQLException ex) {
                JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshMembers() {
        try {
            List<Member> members = libraryService.getAllMembers();
            tableModel.setRowCount(0);
            for (Member m : members) {
                tableModel.addRow(new Object[]{
                        m.getId(), m.getMemberCode(), m.getFullName(),
                        m.getEmail(), m.getPhone(), m.getStatus(), m.getJoinedDate()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load members: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}