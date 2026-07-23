package com.employee.gui;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import com.employee.database.EmployeeDAO;
import com.employee.database.DatabaseConnection;
import com.employee.model.Employee;

public class AddEmployeeDialog extends JDialog {
    
    private JTextField firstNameField, lastNameField, emailField, phoneField;
    private JTextField positionField, salaryField, deptIdField;
    private JTextField dateField; // Format: YYYY-MM-DD
    private JComboBox<String> statusCombo;
    private EmployeeDAO employeeDAO;
    
    public AddEmployeeDialog(JFrame parent, EmployeeDAO dao) {
        super(parent, "Add New Employee", true);
        this.employeeDAO = dao;
        initializeUI();
    }
    
    private void initializeUI() {
        setSize(450, 550);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));
        
        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(52, 73, 94));
        JLabel titleLabel = new JLabel("Add New Employee");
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
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        
        saveBtn.setBackground(new Color(39, 174, 96));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setPreferredSize(new Dimension(100, 35));
        
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setPreferredSize(new Dimension(100, 35));
        
        saveBtn.addActionListener(e -> saveEmployee());
        cancelBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        
        // Add panels to dialog
        add(titlePanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void saveEmployee() {
        try {
            // Validate inputs
            if (firstNameField.getText().trim().isEmpty() || 
                lastNameField.getText().trim().isEmpty() ||
                emailField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "First Name, Last Name, and Email are required!", 
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Create employee object
            Employee emp = new Employee();
            emp.setFirstName(firstNameField.getText().trim());
            emp.setLastName(lastNameField.getText().trim());
            emp.setEmail(emailField.getText().trim());
            emp.setPhone(phoneField.getText().trim());
            emp.setDeptId(Integer.parseInt(deptIdField.getText().trim()));
            emp.setPosition(positionField.getText().trim());
            emp.setSalary(Double.parseDouble(salaryField.getText().trim()));
            emp.setDateOfJoining(Date.valueOf(dateField.getText().trim()));
            emp.setStatus((String) statusCombo.getSelectedItem());
            
            // Save to database
            boolean success = employeeDAO.addEmployee(emp);
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "Employee added successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                String dbErr = DatabaseConnection.getLastError();
                if (dbErr != null) {
                    JOptionPane.showMessageDialog(this, dbErr, "Database Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to add employee!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter valid numbers for Department ID and Salary!", 
                "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, 
                "Please enter date in correct format (YYYY-MM-DD)!", 
                "Date Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}