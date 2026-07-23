package com.employee.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import com.employee.database.AttendanceDAO;
import com.employee.database.EmployeeDAO;
import com.employee.model.Attendance;
import com.employee.model.Employee;

public class AttendanceFrame extends JFrame {
    
    private JTable attendanceTable;
    private DefaultTableModel tableModel;
    private AttendanceDAO attendanceDAO;
    private EmployeeDAO employeeDAO;
    private JTextField dateField;
    
    public AttendanceFrame() {
        attendanceDAO = new AttendanceDAO();
        employeeDAO = new EmployeeDAO();
        initializeUI();
        loadTodayAttendance();
    }
    
    private void initializeUI() {
        setTitle("Attendance Management");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(52, 73, 94));
        JLabel titleLabel = new JLabel("Attendance Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Top Panel - Date Selection
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBackground(new Color(236, 240, 241));
        
        JLabel dateLabel = new JLabel("Date (YYYY-MM-DD):");
        dateField = new JTextField(java.time.LocalDate.now().toString(), 15);
        JButton loadBtn = new JButton("Load Attendance");
        JButton todayBtn = new JButton("Today");
        
        loadBtn.addActionListener(e -> loadAttendanceByDate());
        todayBtn.addActionListener(e -> {
            dateField.setText(java.time.LocalDate.now().toString());
            loadAttendanceByDate();
        });
        
        topPanel.add(dateLabel);
        topPanel.add(dateField);
        topPanel.add(loadBtn);
        topPanel.add(todayBtn);
        
        // Table
        String[] columns = {"Att. ID", "Emp ID", "Employee Name", "Date", 
                           "Status", "Check In", "Check Out", "Remarks"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        attendanceTable = new JTable(tableModel);
        attendanceTable.setRowHeight(25);
        attendanceTable.getTableHeader().setBackground(new Color(41, 128, 185));
        attendanceTable.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(new Color(236, 240, 241));
        
        JButton markBtn = createStyledButton("Mark Attendance", new Color(39, 174, 96));
        JButton viewEmpBtn = createStyledButton("View by Employee", new Color(41, 128, 185));
        JButton summaryBtn = createStyledButton("Attendance Summary", new Color(155, 89, 182));
        JButton deleteBtn = createStyledButton("Delete", new Color(231, 76, 60));
        JButton closeBtn = createStyledButton("Close", new Color(149, 165, 166));
        
        markBtn.addActionListener(e -> openMarkAttendanceDialog());
        viewEmpBtn.addActionListener(e -> viewEmployeeAttendance());
        summaryBtn.addActionListener(e -> showAttendanceSummary());
        deleteBtn.addActionListener(e -> deleteAttendance());
        closeBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(markBtn);
        buttonPanel.add(viewEmpBtn);
        buttonPanel.add(summaryBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(closeBtn);
        
        add(titlePanel, BorderLayout.NORTH);
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 35));
        return btn;
    }
    
    private void loadTodayAttendance() {
        dateField.setText(java.time.LocalDate.now().toString());
        loadAttendanceByDate();
    }
    
    private void loadAttendanceByDate() {
        try {
            tableModel.setRowCount(0);
            Date date = Date.valueOf(dateField.getText().trim());
            List<Attendance> attendances = attendanceDAO.getAttendanceByDate(date);
            
            for (Attendance att : attendances) {
                Employee emp = employeeDAO.getEmployeeById(att.getEmpId());
                String empName = emp != null ? emp.getFirstName() + " " + emp.getLastName() : "Unknown";
                
                Object[] row = {
                    att.getAttendanceId(),
                    att.getEmpId(),
                    empName,
                    att.getAttendanceDate(),
                    att.getStatus(),
                    att.getCheckInTime(),
                    att.getCheckOutTime(),
                    att.getRemarks()
                };
                tableModel.addRow(row);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD", 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openMarkAttendanceDialog() {
        JDialog dialog = new JDialog(this, "Mark Attendance", true);
        dialog.setSize(450, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JTextField empIdField = new JTextField();
        JTextField attDateField = new JTextField(java.time.LocalDate.now().toString());
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Present", "Absent", "Leave", "Half Day"});
        JTextField checkInField = new JTextField("09:00:00");
        JTextField checkOutField = new JTextField("18:00:00");
        JTextField remarksField = new JTextField();
        
        formPanel.add(new JLabel("Employee ID:"));
        formPanel.add(empIdField);
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        formPanel.add(attDateField);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusCombo);
        formPanel.add(new JLabel("Check In (HH:MM:SS):"));
        formPanel.add(checkInField);
        formPanel.add(new JLabel("Check Out (HH:MM:SS):"));
        formPanel.add(checkOutField);
        formPanel.add(new JLabel("Remarks:"));
        formPanel.add(remarksField);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.addActionListener(e -> {
            try {
                Attendance att = new Attendance();
                att.setEmpId(Integer.parseInt(empIdField.getText().trim()));
                att.setAttendanceDate(Date.valueOf(attDateField.getText().trim()));
                att.setStatus((String) statusCombo.getSelectedItem());
                
                String status = (String) statusCombo.getSelectedItem();
                if ("Present".equals(status) || "Half Day".equals(status)) {
                    att.setCheckInTime(Time.valueOf(checkInField.getText().trim()));
                    att.setCheckOutTime(Time.valueOf(checkOutField.getText().trim()));
                }
                
                att.setRemarks(remarksField.getText().trim());
                
                if (attendanceDAO.markAttendance(att)) {
                    JOptionPane.showMessageDialog(dialog, "Attendance marked successfully!");
                    loadAttendanceByDate();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to mark attendance!");
                }
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void viewEmployeeAttendance() {
        String empIdStr = JOptionPane.showInputDialog(this, "Enter Employee ID:");
        if (empIdStr != null && !empIdStr.trim().isEmpty()) {
            try {
                int empId = Integer.parseInt(empIdStr.trim());
                tableModel.setRowCount(0);
                
                List<Attendance> attendances = attendanceDAO.getAttendanceByEmployee(empId);
                Employee emp = employeeDAO.getEmployeeById(empId);
                String empName = emp != null ? emp.getFirstName() + " " + emp.getLastName() : "Unknown";
                
                for (Attendance att : attendances) {
                    Object[] row = {
                        att.getAttendanceId(),
                        att.getEmpId(),
                        empName,
                        att.getAttendanceDate(),
                        att.getStatus(),
                        att.getCheckInTime(),
                        att.getCheckOutTime(),
                        att.getRemarks()
                    };
                    tableModel.addRow(row);
                }
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid Employee ID!");
            }
        }
    }
    
    private void showAttendanceSummary() {
        String empIdStr = JOptionPane.showInputDialog(this, "Enter Employee ID:");
        if (empIdStr != null && !empIdStr.trim().isEmpty()) {
            try {
                int empId = Integer.parseInt(empIdStr.trim());
                
                // Get summary for current month
                java.time.LocalDate now = java.time.LocalDate.now();
                Date startDate = Date.valueOf(now.withDayOfMonth(1));
                Date endDate = Date.valueOf(now);
                
                String summary = attendanceDAO.getAttendanceSummary(empId, startDate, endDate);
                
                Employee emp = employeeDAO.getEmployeeById(empId);
                String empName = emp != null ? emp.getFirstName() + " " + emp.getLastName() : "Unknown";
                
                JOptionPane.showMessageDialog(this, 
                    "Employee: " + empName + "\n" +
                    "Period: " + startDate + " to " + endDate + "\n\n" + summary,
                    "Attendance Summary", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private void deleteAttendance() {
        int selectedRow = attendanceTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an attendance record!");
            return;
        }
        
        int attId = (int) tableModel.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this attendance record?", 
            "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (attendanceDAO.deleteAttendance(attId)) {
                JOptionPane.showMessageDialog(this, "Deleted successfully!");
                loadAttendanceByDate();
            }
        }
    }
}