package com.employee.gui;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import com.employee.database.EmployeeDAO;
import com.employee.database.DatabaseConnection;
import com.employee.model.Employee;

public class UpdateEmployeeDialog extends JDialog {
    
    private JTextField firstNameField, lastNameField, emailField, phoneField;
    private JTextField positionField, salaryField, deptIdField;
    private JTextField dateField;
    private JComboBox<String> statusCombo;
    private EmployeeDAO employeeDAO;
    private Employee employee;
    
    public UpdateEmployeeDialog(JFrame parent, EmployeeDAO dao, Employee emp) {
        super(parent, "Update Employee", true);
        this.employeeDAO = dao;
        this.employee = emp;
        initializeUI();
        loadEmployeeData();
    }
    
    private void initializeUI() {
        setSize(450, 550);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));
        
        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(41, 128, 185));
        JLabel titleLabel = new JLabel("Update Employee #" + employee.getEmpId());
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(10, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        firstNameField = new JTextField();
        lastNameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        deptIdField = new JTextField();
        positionField = new JTextField();
        salaryField = new JTextField();
        dateField = new JTextField();
        statusCombo = new JComboBox<>(new String[]{"Active", "Inactive"});
        
        formPanel.add(new JLabel("First Name:"));
        formPanel.add(firstNameField);
        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(lastNameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Department ID:"));
        formPanel.add(deptIdField);
        formPanel.add(new JLabel("Position:"));
        formPanel.add(positionField);
        formPanel.add(new JLabel("Salary:"));
        formPanel.add(salaryField);
        formPanel.add(new JLabel("Join Date (YYYY-MM-DD):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusCombo);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        JButton updateBtn = new JButton("Update");
        JButton cancelBtn = new JButton("Cancel");
        
        updateBtn.setBackground(new Color(39, 174, 96));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setPreferredSize(new Dimension(100, 35));
        
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setPreferredSize(new Dimension(100, 35));
        
        updateBtn.addActionListener(e -> updateEmployee());
        cancelBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(updateBtn);
        buttonPanel.add(cancelBtn);
        
        add(titlePanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void loadEmployeeData() {
        firstNameField.setText(employee.getFirstName());
        lastNameField.setText(employee.getLastName());
        emailField.setText(employee.getEmail());
        phoneField.setText(employee.getPhone());
        deptIdField.setText(String.valueOf(employee.getDeptId()));
        positionField.setText(employee.getPosition());
        salaryField.setText(String.valueOf(employee.getSalary()));
        dateField.setText(employee.getDateOfJoining().toString());
        statusCombo.setSelectedItem(employee.getStatus());
    }
    
    private void updateEmployee() {
        try {
            employee.setFirstName(firstNameField.getText().trim());
            employee.setLastName(lastNameField.getText().trim());
            employee.setEmail(emailField.getText().trim());
            employee.setPhone(phoneField.getText().trim());
            employee.setDeptId(Integer.parseInt(deptIdField.getText().trim()));
            employee.setPosition(positionField.getText().trim());
            employee.setSalary(Double.parseDouble(salaryField.getText().trim()));
            employee.setDateOfJoining(Date.valueOf(dateField.getText().trim()));
            employee.setStatus((String) statusCombo.getSelectedItem());
            
            boolean success = employeeDAO.updateEmployee(employee);
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "Employee updated successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                String errorMessage = "Failed to update employee!";
                String dbError = DatabaseConnection.getLastError();
                if (dbError != null) {
                    errorMessage += "\nDB Error: " + dbError;
                }
                JOptionPane.showMessageDialog(this, 
                    errorMessage, 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}