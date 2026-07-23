package com.employee.filehandling;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import com.employee.database.DatabaseConnection;
import com.employee.model.Employee;

public class FileExporter {
    
    // Export employees to CSV
    public static boolean exportToCSV(List<Employee> employees, String filename) {
        try (FileWriter fw = new FileWriter(filename);
             BufferedWriter bw = new BufferedWriter(fw)) {
            
            // Write header
            bw.write("Employee ID,First Name,Last Name,Email,Phone,Department ID,Position,Salary,Join Date,Status");
            bw.newLine();
            
            // Write data
            for (Employee emp : employees) {
                bw.write(emp.getEmpId() + ",");
                bw.write(emp.getFirstName() + ",");
                bw.write(emp.getLastName() + ",");
                bw.write(emp.getEmail() + ",");
                bw.write(emp.getPhone() + ",");
                bw.write(emp.getDeptId() + ",");
                bw.write(emp.getPosition() + ",");
                bw.write(emp.getSalary() + ",");
                bw.write(emp.getDateOfJoining() + ",");
                bw.write(emp.getStatus());
                bw.newLine();
            }
            
            // Log the export
            logExport(filename, employees.size(), "CSV");
            
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Export to text file with formatted output
    public static boolean exportToText(List<Employee> employees, String filename) {
        try (FileWriter fw = new FileWriter(filename);
             BufferedWriter bw = new BufferedWriter(fw)) {
            
            bw.write("=".repeat(80));
            bw.newLine();
            bw.write("EMPLOYEE REPORT");
            bw.newLine();
            bw.write("Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            bw.newLine();
            bw.write("Total Employees: " + employees.size());
            bw.newLine();
            bw.write("=".repeat(80));
            bw.newLine();
            bw.newLine();
            
            for (Employee emp : employees) {
                bw.write("Employee ID: " + emp.getEmpId());
                bw.newLine();
                bw.write("Name: " + emp.getFirstName() + " " + emp.getLastName());
                bw.newLine();
                bw.write("Email: " + emp.getEmail());
                bw.newLine();
                bw.write("Phone: " + emp.getPhone());
                bw.newLine();
                bw.write("Department ID: " + emp.getDeptId());
                bw.newLine();
                bw.write("Position: " + emp.getPosition());
                bw.newLine();
                bw.write("Salary: ₹" + emp.getSalary());
                bw.newLine();
                bw.write("Join Date: " + emp.getDateOfJoining());
                bw.newLine();
                bw.write("Status: " + emp.getStatus());
                bw.newLine();
                bw.write("-".repeat(80));
                bw.newLine();
            }
            
            logExport(filename, employees.size(), "TEXT");
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Import employees from CSV
    public static int importFromCSV(String filename) {
        int count = 0;
        try (FileReader fr = new FileReader(filename);
             BufferedReader br = new BufferedReader(fr)) {
            
            String line = br.readLine(); // Skip header
            
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 9) {
                    // Parse and save employee
                    // You can add EmployeeDAO save logic here
                    count++;
                }
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
        return count;
    }
    
    // Log export to database
    private static void logExport(String filename, int count, String type) {
        String query = "INSERT INTO export_log (file_name, record_count, export_type) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setString(1, filename);
            pst.setInt(2, count);
            pst.setString(3, type);
            pst.executeUpdate();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Create backup file with timestamp
    public static String createBackup(List<Employee> employees) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filename = "backup_" + timestamp + ".csv";
        
        if (exportToCSV(employees, filename)) {
            return filename;
        }
        return null;
    }
}