package com.employee.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.employee.model.Employee;

public class EmployeeDAO {
    
    // CREATE - Add new employee
    public boolean addEmployee(Employee emp) {
        String query = "INSERT INTO employee (first_name, last_name, email, phone, dept_id, position, salary, date_of_joining, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("addEmployee: no database connection");
                return false;
            }
            try (PreparedStatement pst = conn.prepareStatement(query)) {
                pst.setString(1, emp.getFirstName());
                pst.setString(2, emp.getLastName());
                pst.setString(3, emp.getEmail());
                pst.setString(4, emp.getPhone());
                pst.setInt(5, emp.getDeptId());
                pst.setString(6, emp.getPosition());
                pst.setDouble(7, emp.getSalary());
                pst.setDate(8, emp.getDateOfJoining());
                pst.setString(9, emp.getStatus());
                int result = pst.executeUpdate();
                return result > 0;
            }
        } catch (SQLException e) {
            String msg = "Add employee failed: " + e.getMessage();
            DatabaseConnection.setLastError(msg);
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }
    
    // READ - Get all employees
    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String query = "SELECT * FROM employee";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("getAllEmployees: no database connection");
                return employees; // return empty list when no connection
            }
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(query)) {
                while (rs.next()) {
                    Employee emp = new Employee();
                    emp.setEmpId(rs.getInt("emp_id"));
                    emp.setFirstName(rs.getString("first_name"));
                    emp.setLastName(rs.getString("last_name"));
                    emp.setEmail(rs.getString("email"));
                    emp.setPhone(rs.getString("phone"));
                    emp.setDeptId(rs.getInt("dept_id"));
                    emp.setPosition(rs.getString("position"));
                    emp.setSalary(rs.getDouble("salary"));
                    emp.setDateOfJoining(rs.getDate("date_of_joining"));
                    emp.setStatus(rs.getString("status"));
                    employees.add(emp);
                }
            }
        } catch (SQLException e) {
            String msg = "Load employees failed: " + e.getMessage();
            DatabaseConnection.setLastError(msg);
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
        return employees;
    }
    
    // READ - Get employee by ID
    public Employee getEmployeeById(int empId) {
        String query = "SELECT * FROM employee WHERE emp_id = ?";
        Employee emp = null;
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("getEmployeeById: no database connection");
                return null;
            }
            try (PreparedStatement pst = conn.prepareStatement(query)) {
                pst.setInt(1, empId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        emp = new Employee();
                        emp.setEmpId(rs.getInt("emp_id"));
                        emp.setFirstName(rs.getString("first_name"));
                        emp.setLastName(rs.getString("last_name"));
                        emp.setEmail(rs.getString("email"));
                        emp.setPhone(rs.getString("phone"));
                        emp.setDeptId(rs.getInt("dept_id"));
                        emp.setPosition(rs.getString("position"));
                        emp.setSalary(rs.getDouble("salary"));
                        emp.setDateOfJoining(rs.getDate("date_of_joining"));
                        emp.setStatus(rs.getString("status"));
                    }
                }
            }
        } catch (SQLException e) {
            String msg = "Get employee failed: " + e.getMessage();
            DatabaseConnection.setLastError(msg);
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
        return emp;
    }
    
    // UPDATE - Update employee
    public boolean updateEmployee(Employee emp) {
        String query = "UPDATE employee SET first_name=?, last_name=?, email=?, phone=?, dept_id=?, position=?, salary=?, date_of_joining=?, status=? WHERE emp_id=?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("updateEmployee: no database connection");
                return false;
            }
            try (PreparedStatement pst = conn.prepareStatement(query)) {
                pst.setString(1, emp.getFirstName());
                pst.setString(2, emp.getLastName());
                pst.setString(3, emp.getEmail());
                pst.setString(4, emp.getPhone());
                pst.setInt(5, emp.getDeptId());
                pst.setString(6, emp.getPosition());
                pst.setDouble(7, emp.getSalary());
                pst.setDate(8, emp.getDateOfJoining());
                pst.setString(9, emp.getStatus());
                pst.setInt(10, emp.getEmpId());
                int result = pst.executeUpdate();
                return result > 0;
            }
        } catch (SQLException e) {
            String msg = "Update employee failed: " + e.getMessage();
            DatabaseConnection.setLastError(msg);
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }
    
    // DELETE - Delete employee
    public boolean deleteEmployee(int empId) {
        String query = "DELETE FROM employee WHERE emp_id = ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("deleteEmployee: no database connection");
                return false;
            }
            try (PreparedStatement pst = conn.prepareStatement(query)) {
                pst.setInt(1, empId);
                int result = pst.executeUpdate();
                return result > 0;
            }
        } catch (SQLException e) {
            String msg = "Delete employee failed: " + e.getMessage();
            DatabaseConnection.setLastError(msg);
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }
    
    // Search employees by name
    public List<Employee> searchEmployees(String searchTerm) {
        List<Employee> employees = new ArrayList<>();
        String query = "SELECT * FROM employee WHERE first_name LIKE ? OR last_name LIKE ?";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("searchEmployees: no database connection");
                return employees;
            }
            try (PreparedStatement pst = conn.prepareStatement(query)) {
                String search = "%" + searchTerm + "%";
                pst.setString(1, search);
                pst.setString(2, search);
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        Employee emp = new Employee();
                        emp.setEmpId(rs.getInt("emp_id"));
                        emp.setFirstName(rs.getString("first_name"));
                        emp.setLastName(rs.getString("last_name"));
                        emp.setEmail(rs.getString("email"));
                        emp.setPhone(rs.getString("phone"));
                        emp.setDeptId(rs.getInt("dept_id"));
                        emp.setPosition(rs.getString("position"));
                        emp.setSalary(rs.getDouble("salary"));
                        emp.setDateOfJoining(rs.getDate("date_of_joining"));
                        emp.setStatus(rs.getString("status"));
                        employees.add(emp);
                    }
                }
            }
        } catch (SQLException e) {
            String msg = "Search employees failed: " + e.getMessage();
            DatabaseConnection.setLastError(msg);
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
        return employees;
    }
}