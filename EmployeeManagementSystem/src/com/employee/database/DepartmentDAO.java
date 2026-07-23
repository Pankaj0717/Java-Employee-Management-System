package com.employee.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.employee.model.Department;

public class DepartmentDAO {
    
    // Add new department
    public boolean addDepartment(Department dept) {
        String query = "INSERT INTO department (dept_name, dept_head) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setString(1, dept.getDeptName());
            pst.setString(2, dept.getDeptHead());
            
            return pst.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get all departments
    public List<Department> getAllDepartments() {
        List<Department> departments = new ArrayList<>();
        String query = "SELECT * FROM department";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            
            while (rs.next()) {
                Department dept = new Department();
                dept.setDeptId(rs.getInt("dept_id"));
                dept.setDeptName(rs.getString("dept_name"));
                dept.setDeptHead(rs.getString("dept_head"));
                departments.add(dept);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return departments;
    }
    
    // Update department
    public boolean updateDepartment(Department dept) {
        String query = "UPDATE department SET dept_name=?, dept_head=? WHERE dept_id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setString(1, dept.getDeptName());
            pst.setString(2, dept.getDeptHead());
            pst.setInt(3, dept.getDeptId());
            
            return pst.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete department
    public boolean deleteDepartment(int deptId) {
        String query = "DELETE FROM department WHERE dept_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, deptId);
            return pst.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get employee count by department
    public int getEmployeeCount(int deptId) {
        String query = "SELECT COUNT(*) as count FROM employee WHERE dept_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, deptId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
}