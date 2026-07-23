package com.employee.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.util.List;
import com.employee.database.EmployeeDAO;
import com.employee.database.DatabaseConnection;
import com.employee.model.Employee;

public class MainFrame extends JFrame {
    
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private EmployeeDAO employeeDAO;
    private JTextField searchField;

    // Track whether we've already shown the DB error dialog
    private boolean dbErrorShown = false;
    
    public MainFrame() {
        employeeDAO = new EmployeeDAO();
        initializeUI();
        loadEmployeeData();
    }
    
    private void initializeUI() {
        setTitle("Employee Management System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        // Menu Bar - Add this FIRST before other panels
        JMenuBar menuBar = new JMenuBar();
        JMenu manageMenu = new JMenu("Manage");
        JMenuItem deptMenuItem = new JMenuItem("Departments");
        JMenuItem attMenuItem = new JMenuItem("Attendance");
        attMenuItem.addActionListener(e -> {
            new AttendanceFrame().setVisible(true);
        });
        manageMenu.add(attMenuItem);
        JMenuItem reportsMenuItem = new JMenuItem("Reports");
        reportsMenuItem.addActionListener(e -> {
            new ReportsFrame().setVisible(true);
        });
        // add reports menu item
        manageMenu.add(reportsMenuItem);

        deptMenuItem.addActionListener(e -> {
            new DepartmentFrame().setVisible(true);
        });

        manageMenu.add(deptMenuItem);
        menuBar.add(manageMenu);
        setJMenuBar(menuBar);
        
        // Top Panel - Search and Buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(new Color(52, 73, 94));
        
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setForeground(Color.WHITE);
        searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        
        searchBtn.addActionListener(e -> searchEmployee());
        refreshBtn.addActionListener(e -> loadEmployeeData());

        // Quick access buttons for Manage features
        JButton deptBtn = new JButton("Departments");
        JButton attendanceBtn = new JButton("Attendance");
        JButton reportsBtn = new JButton("Reports");

        deptBtn.addActionListener(e -> new DepartmentFrame().setVisible(true));
        attendanceBtn.addActionListener(e -> new AttendanceFrame().setVisible(true));
        reportsBtn.addActionListener(e -> new ReportsFrame().setVisible(true));

        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(refreshBtn);
        // add quick-access manage buttons
        topPanel.add(deptBtn);
        topPanel.add(attendanceBtn);
        topPanel.add(reportsBtn);
        
        // Center Panel - Table
        String[] columns = {"ID", "First Name", "Last Name", "Email", "Phone", 
                           "Dept ID", "Position", "Salary", "Join Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        employeeTable = new JTable(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        employeeTable.setRowHeight(25);
        employeeTable.getTableHeader().setBackground(new Color(41, 128, 185));
        employeeTable.getTableHeader().setForeground(Color.WHITE);
        employeeTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        
        // Bottom Panel - Action Buttons (DECLARE bottomPanel HERE, not later)
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        bottomPanel.setBackground(new Color(236, 240, 241));
        
        JButton addBtn = createStyledButton("Add Employee", new Color(39, 174, 96));
        JButton updateBtn = createStyledButton("Update Employee", new Color(41, 128, 185));
        JButton deleteBtn = createStyledButton("Delete Employee", new Color(231, 76, 60));
        JButton viewBtn = createStyledButton("View Details", new Color(142, 68, 173));
        
        // Export and Backup buttons
        JButton exportCsvBtn = createStyledButton("Export CSV", new Color(52, 152, 219));
        JButton exportTxtBtn = createStyledButton("Export Text", new Color(155, 89, 182));
        JButton backupBtn = createStyledButton("Backup Now", new Color(241, 196, 15));
        
        addBtn.addActionListener(e -> openAddDialog());
        updateBtn.addActionListener(e -> openUpdateDialog());
        deleteBtn.addActionListener(e -> deleteEmployee());
        viewBtn.addActionListener(e -> viewEmployeeDetails());
        exportCsvBtn.addActionListener(e -> exportToCSV());
        exportTxtBtn.addActionListener(e -> exportToText());
        backupBtn.addActionListener(e -> createBackup());
        
        bottomPanel.add(addBtn);
        bottomPanel.add(updateBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(viewBtn);
        bottomPanel.add(exportCsvBtn);
        bottomPanel.add(exportTxtBtn);
        bottomPanel.add(backupBtn);
        
        // Add panels to frame
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(150, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    
    private void loadEmployeeData() {
        tableModel.setRowCount(0); // Clear existing data
        List<Employee> employees = employeeDAO.getAllEmployees();

        // If DatabaseConnection recorded an error, show it once
        if (!dbErrorShown) {
            String dbErr = DatabaseConnection.getLastError();
            if (dbErr != null) {
                dbErrorShown = true;
                JOptionPane.showMessageDialog(this, dbErr, "Database Error", JOptionPane.ERROR_MESSAGE);
                // return early (table remains empty)
                return;
            }
        }
        
        for (Employee emp : employees) {
            Object[] row = {
                emp.getEmpId(),
                emp.getFirstName(),
                emp.getLastName(),
                emp.getEmail(),
                emp.getPhone(),
                emp.getDeptId(),
                emp.getPosition(),
                emp.getSalary(),
                emp.getDateOfJoining(),
                emp.getStatus()
            };
            tableModel.addRow(row);
        }
    }
    
    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save CSV File");
        fileChooser.setSelectedFile(new java.io.File("employees.csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            String filename = fileChooser.getSelectedFile().getAbsolutePath();
            List<Employee> employees = employeeDAO.getAllEmployees();
            
            boolean success = com.employee.filehandling.FileExporter.exportToCSV(employees, filename);
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "Exported " + employees.size() + " employees to CSV successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to export!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportToText() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Text File");
        fileChooser.setSelectedFile(new java.io.File("employees.txt"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            String filename = fileChooser.getSelectedFile().getAbsolutePath();
            List<Employee> employees = employeeDAO.getAllEmployees();
            
            boolean success = com.employee.filehandling.FileExporter.exportToText(employees, filename);
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "Exported successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void createBackup() {
        List<Employee> employees = employeeDAO.getAllEmployees();
        String filename = com.employee.filehandling.FileExporter.createBackup(employees);
        
        if (filename != null) {
            JOptionPane.showMessageDialog(this, 
                "Backup created: " + filename, 
                "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void searchEmployee() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter search term!", 
                                        "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        tableModel.setRowCount(0);
        List<Employee> employees = employeeDAO.searchEmployees(searchTerm);
        
        if (employees.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No employees found!", 
                                        "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
            for (Employee emp : employees) {
                Object[] row = {
                    emp.getEmpId(),
                    emp.getFirstName(),
                    emp.getLastName(),
                    emp.getEmail(),
                    emp.getPhone(),
                    emp.getDeptId(),
                    emp.getPosition(),
                    emp.getSalary(),
                    emp.getDateOfJoining(),
                    emp.getStatus()
                };
                tableModel.addRow(row);
            }
        }
    }
    
    private void openAddDialog() {
        new AddEmployeeDialog(this, employeeDAO).setVisible(true);
        loadEmployeeData(); // Refresh table
    }
    
    private void openUpdateDialog() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to update!", 
                                        "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int empId = (int) tableModel.getValueAt(selectedRow, 0);
        Employee emp = employeeDAO.getEmployeeById(empId);
        
        new UpdateEmployeeDialog(this, employeeDAO, emp).setVisible(true);
        loadEmployeeData(); // Refresh table
    }
    
    private void deleteEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete!", 
                                        "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int empId = (int) tableModel.getValueAt(selectedRow, 0);
        String empName = tableModel.getValueAt(selectedRow, 1) + " " + 
                        tableModel.getValueAt(selectedRow, 2);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete " + empName + "?", 
                    "Confirm Delete", 
                    JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = employeeDAO.deleteEmployee(empId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Employee deleted successfully!", 
                                            "Success", JOptionPane.INFORMATION_MESSAGE);
                loadEmployeeData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete employee!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void viewEmployeeDetails() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to view!", 
                                        "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        StringBuilder details = new StringBuilder();
        details.append("Employee ID: ").append(tableModel.getValueAt(selectedRow, 0)).append("\n");
        details.append("Name: ").append(tableModel.getValueAt(selectedRow, 1))
               .append(" ").append(tableModel.getValueAt(selectedRow, 2)).append("\n");
        details.append("Email: ").append(tableModel.getValueAt(selectedRow, 3)).append("\n");
        details.append("Phone: ").append(tableModel.getValueAt(selectedRow, 4)).append("\n");
        details.append("Department ID: ").append(tableModel.getValueAt(selectedRow, 5)).append("\n");
        details.append("Position: ").append(tableModel.getValueAt(selectedRow, 6)).append("\n");
        details.append("Salary: ₹").append(tableModel.getValueAt(selectedRow, 7)).append("\n");
        details.append("Join Date: ").append(tableModel.getValueAt(selectedRow, 8)).append("\n");
        details.append("Status: ").append(tableModel.getValueAt(selectedRow, 9));
        
        JOptionPane.showMessageDialog(this, details.toString(), 
                                    "Employee Details", JOptionPane.INFORMATION_MESSAGE);
    }
}