package com.employee.filehandling;

import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import com.employee.database.DatabaseConnection;
import com.employee.model.Employee;

public class ReportGenerator {
    
    // Generate Employee Report
    public static boolean generateEmployeeReport(String filename) {
        try (FileWriter fw = new FileWriter(filename);
             BufferedWriter bw = new BufferedWriter(fw);
             Connection conn = DatabaseConnection.getConnection()) {
            
            // Header
            bw.write("=".repeat(100));
            bw.newLine();
            bw.write("EMPLOYEE REPORT");
            bw.newLine();
            bw.write("Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            bw.newLine();
            bw.write("=".repeat(100));
            bw.newLine();
            bw.newLine();
            
            // Statistics
            String statsQuery = "SELECT COUNT(*) as total, " +
                               "SUM(CASE WHEN status='Active' THEN 1 ELSE 0 END) as active, " +
                               "AVG(salary) as avg_salary FROM employee";
            
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(statsQuery);
            
            if (rs.next()) {
                bw.write("Total Employees: " + rs.getInt("total"));
                bw.newLine();
                bw.write("Active Employees: " + rs.getInt("active"));
                bw.newLine();
                bw.write("Average Salary: ₹" + String.format("%.2f", rs.getDouble("avg_salary")));
                bw.newLine();
                bw.newLine();
            }
            
            // Department-wise breakdown
            bw.write("DEPARTMENT-WISE BREAKDOWN");
            bw.newLine();
            bw.write("-".repeat(100));
            bw.newLine();
            
            String deptQuery = "SELECT d.dept_name, COUNT(e.emp_id) as emp_count, AVG(e.salary) as avg_sal " +
                              "FROM department d LEFT JOIN employee e ON d.dept_id = e.dept_id " +
                              "GROUP BY d.dept_id, d.dept_name";
            
            ResultSet deptRs = st.executeQuery(deptQuery);
            
            while (deptRs.next()) {
                bw.write(String.format("%-30s | Employees: %-5d | Avg Salary: ₹%.2f", 
                         deptRs.getString("dept_name"),
                         deptRs.getInt("emp_count"),
                         deptRs.getDouble("avg_sal")));
                bw.newLine();
            }
            
            bw.newLine();
            bw.write("=".repeat(100));
            
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Generate Attendance Report
    public static boolean generateAttendanceReport(String filename, java.sql.Date startDate, java.sql.Date endDate) {
        try (FileWriter fw = new FileWriter(filename);
             BufferedWriter bw = new BufferedWriter(fw);
             Connection conn = DatabaseConnection.getConnection()) {
            
            bw.write("=".repeat(100));
            bw.newLine();
            bw.write("ATTENDANCE REPORT");
            bw.newLine();
            bw.write("Period: " + startDate + " to " + endDate);
            bw.newLine();
            bw.write("Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            bw.newLine();
            bw.write("=".repeat(100));
            bw.newLine();
            bw.newLine();
            
            String query = "SELECT e.emp_id, e.first_name, e.last_name, " +
                          "SUM(CASE WHEN a.status='Present' THEN 1 ELSE 0 END) as present_days, " +
                          "SUM(CASE WHEN a.status='Absent' THEN 1 ELSE 0 END) as absent_days, " +
                          "SUM(CASE WHEN a.status='Leave' THEN 1 ELSE 0 END) as leave_days, " +
                          "SUM(CASE WHEN a.status='Half Day' THEN 1 ELSE 0 END) as half_days " +
                          "FROM employee e " +
                          "LEFT JOIN attendance a ON e.emp_id = a.emp_id " +
                          "AND a.attendance_date BETWEEN ? AND ? " +
                          "GROUP BY e.emp_id, e.first_name, e.last_name " +
                          "ORDER BY e.emp_id";
            
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setDate(1, startDate);
            pst.setDate(2, endDate);
            
            ResultSet rs = pst.executeQuery();
            
            bw.write(String.format("%-5s | %-20s | %-10s | %-10s | %-10s | %-10s", 
                     "ID", "Name", "Present", "Absent", "Leave", "Half Day"));
            bw.newLine();
            bw.write("-".repeat(100));
            bw.newLine();
            
            while (rs.next()) {
                String name = rs.getString("first_name") + " " + rs.getString("last_name");
                bw.write(String.format("%-5d | %-20s | %-10d | %-10d | %-10d | %-10d",
                         rs.getInt("emp_id"),
                         name,
                         rs.getInt("present_days"),
                         rs.getInt("absent_days"),
                         rs.getInt("leave_days"),
                         rs.getInt("half_days")));
                bw.newLine();
            }
            
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Generate Salary Report
    public static boolean generateSalaryReport(String filename) {
        try (FileWriter fw = new FileWriter(filename);
             BufferedWriter bw = new BufferedWriter(fw);
             Connection conn = DatabaseConnection.getConnection()) {
            
            bw.write("=".repeat(100));
            bw.newLine();
            bw.write("SALARY REPORT");
            bw.newLine();
            bw.write("Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            bw.newLine();
            bw.write("=".repeat(100));
            bw.newLine();
            bw.newLine();
            
            String query = "SELECT e.emp_id, e.first_name, e.last_name, d.dept_name, " +
                          "e.position, e.salary " +
                          "FROM employee e " +
                          "JOIN department d ON e.dept_id = d.dept_id " +
                          "ORDER BY e.salary DESC";
            
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(query);
            
            bw.write(String.format("%-5s | %-20s | %-20s | %-20s | %-15s", 
                     "ID", "Name", "Department", "Position", "Salary"));
            bw.newLine();
            bw.write("-".repeat(100));
            bw.newLine();
            
            double totalSalary = 0;
            int count = 0;
            
            while (rs.next()) {
                String name = rs.getString("first_name") + " " + rs.getString("last_name");
                double salary = rs.getDouble("salary");
                totalSalary += salary;
                count++;
                
                bw.write(String.format("%-5d | %-20s | %-20s | %-20s | ₹%-14.2f",
                         rs.getInt("emp_id"),
                         name,
                         rs.getString("dept_name"),
                         rs.getString("position"),
                         salary));
                bw.newLine();
            }
            
            bw.newLine();
            bw.write("=".repeat(100));
            bw.newLine();
            bw.write("Total Employees: " + count);
            bw.newLine();
            bw.write("Total Salary Expense: ₹" + String.format("%.2f", totalSalary));
            bw.newLine();
            bw.write("Average Salary: ₹" + String.format("%.2f", totalSalary / count));
            
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}