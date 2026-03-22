package com.university.aid.dao;

import com.university.aid.model.Student;
import com.university.aid.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    public Student login(String username, String password) {
        String sql = "SELECT * FROM Students WHERE username = ? AND password = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
        }
        return null;
    }

    public Student getStudentById(int id) {
        String sql = "SELECT * FROM Students WHERE student_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("Fetch error: " + e.getMessage());
        }
        return null;
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM Students ORDER BY last_name";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("Fetch all error: " + e.getMessage());
        }
        return list;
    }

    public boolean registerStudent(Student s) {
        String sql = "INSERT INTO Students (first_name, last_name, email, major, gpa, " +
                "family_income, cost_of_attendance, enrollment_year, username, password) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getMajor());
            ps.setDouble(5, s.getGpa());
            ps.setBigDecimal(6, s.getFamilyIncome());
            ps.setBigDecimal(7, s.getCostOfAttendance());
            ps.setInt(8, s.getEnrollmentYear());
            ps.setString(9, s.getUsername());
            ps.setString(10, s.getPassword());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Register error: " + e.getMessage());
        }
        return false;
    }

    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM Students WHERE username = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return false;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("student_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("major"),
                rs.getDouble("gpa"),
                rs.getBigDecimal("family_income"),
                rs.getBigDecimal("cost_of_attendance"),
                rs.getInt("enrollment_year"),
                rs.getString("username"),
                rs.getString("password"));
    }
}