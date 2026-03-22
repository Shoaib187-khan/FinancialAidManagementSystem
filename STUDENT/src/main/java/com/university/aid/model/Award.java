package com.university.aid.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Award {
    // Status constants
    public static final String STATUS_APPLIED            = "Applied";
    public static final String STATUS_ELIGIBLE           = "Eligible";
    public static final String STATUS_APPROVED           = "Approved";
    public static final String STATUS_PENDING_DISBURSE   = "Pending Disbursement";
    public static final String STATUS_DISBURSED_FALL     = "Disbursed - Fall";
    public static final String STATUS_DISBURSED_SPRING   = "Disbursed - Spring";
    public static final String STATUS_APPLIED_TO_ACCOUNT = "Applied to Account";
    public static final String STATUS_REJECTED           = "Rejected";

    private int awardId;
    private int studentId;
    private int programId;
    private String studentName;   // for display
    private String programName;   // for display
    private BigDecimal awardAmount;
    private BigDecimal fallDisbursement;
    private BigDecimal springDisbursement;
    private String status;
    private String academicYear;  // e.g. "2024-2025"
    private LocalDate applicationDate;
    private LocalDate disbursementDate;
    private String notes;

    public Award() {}

    public Award(int awardId, int studentId, int programId,
                 BigDecimal awardAmount, String status, String academicYear,
                 LocalDate applicationDate) {
        this.awardId = awardId;
        this.studentId = studentId;
        this.programId = programId;
        this.awardAmount = awardAmount;
        this.status = status;
        this.academicYear = academicYear;
        this.applicationDate = applicationDate;
        splitSemesterDisbursement();
    }

    /** Splits the total award evenly between Fall and Spring. */
    public void splitSemesterDisbursement() {
        if (awardAmount != null) {
            fallDisbursement   = awardAmount.divide(new java.math.BigDecimal("2"), 2, java.math.RoundingMode.HALF_UP);
            springDisbursement = awardAmount.subtract(fallDisbursement);
        }
    }

    // Getters & Setters
    public int getAwardId() { return awardId; }
    public void setAwardId(int awardId) { this.awardId = awardId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getProgramId() { return programId; }
    public void setProgramId(int programId) { this.programId = programId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }

    public BigDecimal getAwardAmount() { return awardAmount; }
    public void setAwardAmount(BigDecimal awardAmount) {
        this.awardAmount = awardAmount;
        splitSemesterDisbursement();
    }

    public BigDecimal getFallDisbursement() { return fallDisbursement; }
    public void setFallDisbursement(BigDecimal fallDisbursement) { this.fallDisbursement = fallDisbursement; }

    public BigDecimal getSpringDisbursement() { return springDisbursement; }
    public void setSpringDisbursement(BigDecimal springDisbursement) { this.springDisbursement = springDisbursement; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }

    public LocalDate getDisbursementDate() { return disbursementDate; }
    public void setDisbursementDate(LocalDate disbursementDate) { this.disbursementDate = disbursementDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
