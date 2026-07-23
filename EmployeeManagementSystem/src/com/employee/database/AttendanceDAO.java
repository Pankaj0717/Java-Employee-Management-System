package com.employee.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.employee.model.Attendance;

public class AttendanceDAO {
    
    // Mark attendance
    public boolean markAttendance(Attendance att) {
        String query = "INSERT INTO attendance (emp_id, attendance_date, status, check_in_time, check_out_time, remarks) " +
                      "VALUES (?, ?, ?, ?, ?, ?) " +
                      "ON DUPLICATE KEY UPDATE status=?, check_in_time=?, check_out_time=?, remarks=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, att.getEmpId());
            pst.setDate(2, att.getAttendanceDate());
            pst.setString(3, att.getStatus());
            pst.setTime(4, att.getCheckInTime());
            pst.setTime(5, att.getCheckOutTime());
            pst.setString(6, att.getRemarks());
            // For ON DUPLICATE KEY UPDATE
            pst.setString(7, att.getStatus());
            pst.setTime(8, att.getCheckInTime());
            pst.setTime(9, att.getCheckOutTime());
            pst.setString(10, att.getRemarks());
            
            return pst.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Get attendance by date
    public List<Attendance> getAttendanceByDate(Date date) {
        List<Attendance> attendances = new ArrayList<>();
        String query = "SELECT * FROM attendance WHERE attendance_date = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setDate(1, date);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                Attendance att = new Attendance();
                att.setAttendanceId(rs.getInt("attendance_id"));
                att.setEmpId(rs.getInt("emp_id"));
                att.setAttendanceDate(rs.getDate("attendance_date"));
                att.setStatus(rs.getString("status"));
                att.setCheckInTime(rs.getTime("check_in_time"));
                att.setCheckOutTime(rs.getTime("check_out_time"));
                att.setRemarks(rs.getString("remarks"));
                attendances.add(att);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return attendances;
    }
    
    // Get attendance by employee
    public List<Attendance> getAttendanceByEmployee(int empId) {
        List<Attendance> attendances = new ArrayList<>();
        String query = "SELECT * FROM attendance WHERE emp_id = ? ORDER BY attendance_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, empId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                Attendance att = new Attendance();
                att.setAttendanceId(rs.getInt("attendance_id"));
                att.setEmpId(rs.getInt("emp_id"));
                att.setAttendanceDate(rs.getDate("attendance_date"));
                att.setStatus(rs.getString("status"));
                att.setCheckInTime(rs.getTime("check_in_time"));
                att.setCheckOutTime(rs.getTime("check_out_time"));
                att.setRemarks(rs.getString("remarks"));
                attendances.add(att);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return attendances;
    }
    
    // Get attendance summary - returns a text summary grouped by status
    public String getAttendanceSummary(int empId, Date startDate, Date endDate) {
        StringBuilder summary = new StringBuilder();
        String query = "SELECT status, COUNT(*) as cnt FROM attendance WHERE emp_id = ? AND attendance_date BETWEEN ? AND ? GROUP BY status";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, empId);
            pst.setDate(2, startDate);
            pst.setDate(3, endDate);

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("cnt");
                summary.append(status).append(": ").append(count).append("\n");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return summary.toString();
    }
    public boolean deleteAttendance(int attendanceId) {
        String query = "DELETE FROM attendance WHERE attendance_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setInt(1, attendanceId);
            return pst.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}