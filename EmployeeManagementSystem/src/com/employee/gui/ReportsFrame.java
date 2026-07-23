package com.employee.gui;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import com.employee.filehandling.ReportGenerator;

public class ReportsFrame extends JFrame {
    
    public ReportsFrame() {
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Reports Generation");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(52, 73, 94));
        JLabel titleLabel = new JLabel("Generate Reports");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Center Panel with options
        JPanel centerPanel = new JPanel(new GridLayout(5, 1, 10, 20));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        
        JButton empReportBtn = createReportButton("Employee Report", 
            "Generate comprehensive employee statistics and department breakdown");
        JButton attReportBtn = createReportButton("Attendance Report", 
            "Generate attendance summary for a date range");
        JButton salReportBtn = createReportButton("Salary Report", 
            "Generate salary breakdown by department and position");
        
        empReportBtn.addActionListener(e -> generateEmployeeReport());
        attReportBtn.addActionListener(e -> generateAttendanceReport());
        salReportBtn.addActionListener(e -> generateSalaryReport());
        
        centerPanel.add(empReportBtn);
        centerPanel.add(attReportBtn);
        centerPanel.add(salReportBtn);
        
        // Close button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton closeBtn = new JButton("Close");
        closeBtn.setPreferredSize(new Dimension(120, 40));
        closeBtn.addActionListener(e -> dispose());
        bottomPanel.add(closeBtn);
        
        add(titlePanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JButton createReportButton(String title, String description) {
        JButton btn = new JButton("<html><b>" + title + "</b><br><small>" + description + "</small></html>");
        btn.setPreferredSize(new Dimension(450, 60));
        btn.setFont(new Font("Arial", Font.PLAIN, 12));
        btn.setBackground(new Color(41, 128, 185));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }
    
    private void generateEmployeeReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("Employee_Report.txt"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            String filename = fileChooser.getSelectedFile().getAbsolutePath();
            
            if (ReportGenerator.generateEmployeeReport(filename)) {
                JOptionPane.showMessageDialog(this, 
                    "Employee report generated successfully!\nSaved as: " + filename,
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to generate report!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void generateAttendanceReport() {
        JPanel datePanel = new JPanel(new GridLayout(2, 2, 10, 10));
        datePanel.add(new JLabel("Start Date (YYYY-MM-DD):"));
        JTextField startField = new JTextField(java.time.LocalDate.now().withDayOfMonth(1).toString());
        datePanel.add(startField);
        datePanel.add(new JLabel("End Date (YYYY-MM-DD):"));
        JTextField endField = new JTextField(java.time.LocalDate.now().toString());
        datePanel.add(endField);
        
        int result = JOptionPane.showConfirmDialog(this, datePanel, 
            "Select Date Range", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                Date startDate = Date.valueOf(startField.getText().trim());
                Date endDate = Date.valueOf(endField.getText().trim());
                
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setSelectedFile(new java.io.File("Attendance_Report.txt"));
                
                int saveResult = fileChooser.showSaveDialog(this);
                if (saveResult == JFileChooser.APPROVE_OPTION) {
                    String filename = fileChooser.getSelectedFile().getAbsolutePath();
                    
                    if (ReportGenerator.generateAttendanceReport(filename, startDate, endDate)) {
                        JOptionPane.showMessageDialog(this, 
                            "Attendance report generated successfully!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Invalid date format! Use YYYY-MM-DD",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void generateSalaryReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("Salary_Report.txt"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            String filename = fileChooser.getSelectedFile().getAbsolutePath();
            
            if (ReportGenerator.generateSalaryReport(filename)) {
                JOptionPane.showMessageDialog(this, 
                    "Salary report generated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}