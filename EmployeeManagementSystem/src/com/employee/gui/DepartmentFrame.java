package com.employee.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import com.employee.database.DepartmentDAO;
import com.employee.model.Department;

public class DepartmentFrame extends JFrame {
    
    private JTable departmentTable;
    private DefaultTableModel tableModel;
    private DepartmentDAO departmentDAO;
    
    public DepartmentFrame() {
        departmentDAO = new DepartmentDAO();
        initializeUI();
        loadDepartmentData();
    }
    
    private void initializeUI() {
        setTitle("Department Management");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(52, 73, 94));
        JLabel titleLabel = new JLabel("Department Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Table
        String[] columns = {"Dept ID", "Department Name", "Department Head", "Employee Count"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        departmentTable = new JTable(tableModel);
        departmentTable.setRowHeight(25);
        departmentTable.getTableHeader().setBackground(new Color(41, 128, 185));
        departmentTable.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(departmentTable);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(new Color(236, 240, 241));
        
        JButton addBtn = createStyledButton("Add Department", new Color(39, 174, 96));
        JButton updateBtn = createStyledButton("Update", new Color(41, 128, 185));
        JButton deleteBtn = createStyledButton("Delete", new Color(231, 76, 60));
        JButton refreshBtn = createStyledButton("Refresh", new Color(52, 152, 219));
        JButton closeBtn = createStyledButton("Close", new Color(149, 165, 166));
        
        addBtn.addActionListener(e -> openAddDialog());
        updateBtn.addActionListener(e -> openUpdateDialog());
        deleteBtn.addActionListener(e -> deleteDepartment());
        refreshBtn.addActionListener(e -> loadDepartmentData());
        closeBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(closeBtn);
        
        add(titlePanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(140, 35));
        return btn;
    }
    
    private void loadDepartmentData() {
        tableModel.setRowCount(0);
        List<Department> departments = departmentDAO.getAllDepartments();
        
        for (Department dept : departments) {
            int empCount = departmentDAO.getEmployeeCount(dept.getDeptId());
            Object[] row = {
                dept.getDeptId(),
                dept.getDeptName(),
                dept.getDeptHead(),
                empCount
            };
            tableModel.addRow(row);
        }
    }
    
    private void openAddDialog() {
        JDialog dialog = new JDialog(this, "Add Department", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField nameField = new JTextField();
        JTextField headField = new JTextField();
        
        formPanel.add(new JLabel("Department Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Department Head:"));
        formPanel.add(headField);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Department name is required!");
                return;
            }
            
            Department dept = new Department();
            dept.setDeptName(nameField.getText().trim());
            dept.setDeptHead(headField.getText().trim());
            
            if (departmentDAO.addDepartment(dept)) {
                JOptionPane.showMessageDialog(dialog, "Department added successfully!");
                loadDepartmentData();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to add department!");
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void openUpdateDialog() {
        int selectedRow = departmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a department!");
            return;
        }
        
        int deptId = (int) tableModel.getValueAt(selectedRow, 0);
        String deptName = (String) tableModel.getValueAt(selectedRow, 1);
        String deptHead = (String) tableModel.getValueAt(selectedRow, 2);
        
        JDialog dialog = new JDialog(this, "Update Department", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField nameField = new JTextField(deptName);
        JTextField headField = new JTextField(deptHead);
        
        formPanel.add(new JLabel("Department Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Department Head:"));
        formPanel.add(headField);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        JButton updateBtn = new JButton("Update");
        JButton cancelBtn = new JButton("Cancel");
        
        updateBtn.addActionListener(e -> {
            Department dept = new Department(deptId, nameField.getText().trim(), 
                                            headField.getText().trim());
            
            if (departmentDAO.updateDepartment(dept)) {
                JOptionPane.showMessageDialog(dialog, "Department updated successfully!");
                loadDepartmentData();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to update!");
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(updateBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void deleteDepartment() {
        int selectedRow = departmentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a department!");
            return;
        }
        
        int deptId = (int) tableModel.getValueAt(selectedRow, 0);
        int empCount = (int) tableModel.getValueAt(selectedRow, 3);
        
        if (empCount > 0) {
            JOptionPane.showMessageDialog(this, 
                "Cannot delete! This department has " + empCount + " employees.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this department?", 
            "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (departmentDAO.deleteDepartment(deptId)) {
                JOptionPane.showMessageDialog(this, "Department deleted!");
                loadDepartmentData();
            }
        }
    }
}