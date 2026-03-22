package com.university.aid.dao;

import com.university.aid.model.Award;
import com.university.aid.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AwardDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private static final String JOIN_SQL = "SELECT a.*, CONCAT(s.first_name,' ',s.last_name) AS student_name, p.program_name "
            +
            "FROM Award_Ledger a " +
            "JOIN Students s ON a.student_id = s.student_id " +
            "JOIN Aid_Programs p ON a.program_id = p.program_id ";

    public List<Award> getAllAwards() {
        List<Award> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(JOIN_SQL + "ORDER BY a.application_date DESC");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return list;
    }

    public List<Award> getAwardsByStudent(int studentId) {
        List<Award> list = new ArrayList<>();
        String sql = JOIN_SQL + "WHERE a.student_id = ? ORDER BY a.application_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return list;
    }

    public List<Award> getAwardsByStatus(String status) {
        List<Award> list = new ArrayList<>();
        String sql = JOIN_SQL + "WHERE a.status = ? ORDER BY a.application_date ASC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return list;
    }

    public boolean hasAlreadyApplied(int studentId, int programId, String academicYear) {
        String sql = "SELECT COUNT(*) FROM Award_Ledger " +
                "WHERE student_id=? AND program_id=? AND academic_year=? AND status != ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, programId);
            ps.setString(3, academicYear);
            ps.setString(4, Award.STATUS_REJECTED);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return false;
    }

    public int insertAward(Award a) {
        String sql = "INSERT INTO Award_Ledger (student_id, program_id, award_amount, " +
                "fall_disbursement, spring_disbursement, status, academic_year, " +
                "application_date, notes) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getStudentId());
            ps.setInt(2, a.getProgramId());
            ps.setBigDecimal(3, a.getAwardAmount());
            ps.setBigDecimal(4, a.getFallDisbursement());
            ps.setBigDecimal(5, a.getSpringDisbursement());
            ps.setString(6, a.getStatus());
            ps.setString(7, a.getAcademicYear());
            ps.setDate(8, Date.valueOf(
                    a.getApplicationDate() != null ? a.getApplicationDate() : LocalDate.now()));
            ps.setString(9, a.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next())
                    return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return -1;
    }

    public boolean updateAwardStatus(int awardId, String newStatus) {
        String sql = "UPDATE Award_Ledger SET status = ? WHERE award_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, awardId);
            insertHistory(awardId, newStatus);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return false;
    }

    public boolean updateAwardStatusWithDate(int awardId, String newStatus, LocalDate date) {
        String sql = "UPDATE Award_Ledger SET status = ?, disbursement_date = ? WHERE award_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setDate(2, Date.valueOf(date));
            ps.setInt(3, awardId);
            insertHistory(awardId, newStatus);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return false;
    }

    private void insertHistory(int awardId, String action) {
        String sql = "INSERT INTO Disbursement_History (award_id, action_taken, action_date) " +
                "VALUES (?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, awardId);
            ps.setString(2, action);
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    public BigDecimal getTotalAwardedToStudent(int studentId, String academicYear) {
        String sql = "SELECT COALESCE(SUM(award_amount),0) FROM Award_Ledger " +
                "WHERE student_id=? AND academic_year=? AND status != 'Rejected'";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, academicYear);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getBigDecimal(1);
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    private Award mapRow(ResultSet rs) throws SQLException {
        Award a = new Award();
        a.setAwardId(rs.getInt("award_id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setProgramId(rs.getInt("program_id"));
        a.setStudentName(rs.getString("student_name"));
        a.setProgramName(rs.getString("program_name"));
        a.setAwardAmount(rs.getBigDecimal("award_amount"));
        a.setFallDisbursement(rs.getBigDecimal("fall_disbursement"));
        a.setSpringDisbursement(rs.getBigDecimal("spring_disbursement"));
        a.setStatus(rs.getString("status"));
        a.setAcademicYear(rs.getString("academic_year"));
        Date appDate = rs.getDate("application_date");
        if (appDate != null)
            a.setApplicationDate(appDate.toLocalDate());
        Date disbDate = rs.getDate("disbursement_date");
        if (disbDate != null)
            a.setDisbursementDate(disbDate.toLocalDate());
        a.setNotes(rs.getString("notes"));
        return a;
    }
}