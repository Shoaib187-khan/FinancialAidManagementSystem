package com.university.aid.dao;

import com.university.aid.model.AidProgram;
import com.university.aid.util.DatabaseManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AidProgramDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    public List<AidProgram> getAllPrograms() {
        List<AidProgram> list = new ArrayList<>();
        String sql = "SELECT * FROM Aid_Programs WHERE is_active = TRUE ORDER BY program_name";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching programs: " + e.getMessage());
        }
        return list;
    }

    public List<AidProgram> getAllProgramsIncludingInactive() {
        List<AidProgram> list = new ArrayList<>();
        String sql = "SELECT * FROM Aid_Programs ORDER BY program_name";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all programs: " + e.getMessage());
        }
        return list;
    }

    public AidProgram getProgramById(int programId) {
        String sql = "SELECT * FROM Aid_Programs WHERE program_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, programId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching program " + programId + ": " + e.getMessage());
        }
        return null;
    }

    public boolean insertProgram(AidProgram p) {
        String sql = "INSERT INTO Aid_Programs (program_name, program_type, max_amount, "
                   + "total_budget, remaining_budget, min_gpa, income_threshold, eligible_majors, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, p.getProgramName());
            ps.setString(2, p.getProgramType());
            ps.setBigDecimal(3, p.getMaxAmount());
            ps.setBigDecimal(4, p.getTotalBudget());
            ps.setBigDecimal(5, p.getRemainingBudget());
            ps.setDouble(6, p.getMinGPA());
            ps.setBigDecimal(7, p.getIncomeThreshold());
            ps.setString(8, p.getEligibleMajors());
            ps.setBoolean(9, p.isActive());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error inserting program: " + e.getMessage());
        }
        return false;
    }

    public boolean updateProgram(AidProgram p) {
        String sql = "UPDATE Aid_Programs SET program_name=?, program_type=?, max_amount=?, "
                   + "total_budget=?, remaining_budget=?, min_gpa=?, income_threshold=?, "
                   + "eligible_majors=?, is_active=? WHERE program_id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, p.getProgramName());
            ps.setString(2, p.getProgramType());
            ps.setBigDecimal(3, p.getMaxAmount());
            ps.setBigDecimal(4, p.getTotalBudget());
            ps.setBigDecimal(5, p.getRemainingBudget());
            ps.setDouble(6, p.getMinGPA());
            ps.setBigDecimal(7, p.getIncomeThreshold());
            ps.setString(8, p.getEligibleMajors());
            ps.setBoolean(9, p.isActive());
            ps.setInt(10, p.getProgramId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating program: " + e.getMessage());
        }
        return false;
    }

    /** Deducts awardAmount from remaining_budget; returns false if insufficient funds. */
    public boolean deductBudget(int programId, BigDecimal awardAmount) {
        String checkSql  = "SELECT remaining_budget FROM Aid_Programs WHERE program_id = ?";
        String updateSql = "UPDATE Aid_Programs SET remaining_budget = remaining_budget - ? "
                         + "WHERE program_id = ? AND remaining_budget >= ?";
        try {
            // Check first
            BigDecimal remaining = BigDecimal.ZERO;
            try (PreparedStatement ps = getConn().prepareStatement(checkSql)) {
                ps.setInt(1, programId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) remaining = rs.getBigDecimal("remaining_budget");
            }
            if (remaining.compareTo(awardAmount) < 0) return false; // Budget Depleted

            try (PreparedStatement ps = getConn().prepareStatement(updateSql)) {
                ps.setBigDecimal(1, awardAmount);
                ps.setInt(2, programId);
                ps.setBigDecimal(3, awardAmount);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error deducting budget: " + e.getMessage());
        }
        return false;
    }

    /** Restores budget when an award is cancelled. */
    public boolean restoreBudget(int programId, BigDecimal awardAmount) {
        String sql = "UPDATE Aid_Programs SET remaining_budget = remaining_budget + ? "
                   + "WHERE program_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setBigDecimal(1, awardAmount);
            ps.setInt(2, programId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error restoring budget: " + e.getMessage());
        }
        return false;
    }

    private AidProgram mapRow(ResultSet rs) throws SQLException {
        return new AidProgram(
            rs.getInt("program_id"),
            rs.getString("program_name"),
            rs.getString("program_type"),
            rs.getBigDecimal("max_amount"),
            rs.getBigDecimal("total_budget"),
            rs.getBigDecimal("remaining_budget"),
            rs.getDouble("min_gpa"),
            rs.getBigDecimal("income_threshold"),
            rs.getString("eligible_majors"),
            rs.getBoolean("is_active")
        );
    }
}
