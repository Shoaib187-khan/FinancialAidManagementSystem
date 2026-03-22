package com.university.aid.model;

import java.math.BigDecimal;

public class AidProgram {
    private int programId;
    private String programName;
    private String programType;   // SCHOLARSHIP, GRANT, LOAN
    private BigDecimal maxAmount;
    private BigDecimal totalBudget;
    private BigDecimal remainingBudget;
    private double minGPA;
    private BigDecimal incomeThreshold;
    private String eligibleMajors;  // comma-separated or "ALL"
    private boolean isActive;

    public AidProgram() {}

    public AidProgram(int programId, String programName, String programType,
                      BigDecimal maxAmount, BigDecimal totalBudget,
                      BigDecimal remainingBudget, double minGPA,
                      BigDecimal incomeThreshold, String eligibleMajors, boolean isActive) {
        this.programId = programId;
        this.programName = programName;
        this.programType = programType;
        this.maxAmount = maxAmount;
        this.totalBudget = totalBudget;
        this.remainingBudget = remainingBudget;
        this.minGPA = minGPA;
        this.incomeThreshold = incomeThreshold;
        this.eligibleMajors = eligibleMajors;
        this.isActive = isActive;
    }

    // Getters & Setters
    public int getProgramId() { return programId; }
    public void setProgramId(int programId) { this.programId = programId; }

    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }

    public String getProgramType() { return programType; }
    public void setProgramType(String programType) { this.programType = programType; }

    public BigDecimal getMaxAmount() { return maxAmount; }
    public void setMaxAmount(BigDecimal maxAmount) { this.maxAmount = maxAmount; }

    public BigDecimal getTotalBudget() { return totalBudget; }
    public void setTotalBudget(BigDecimal totalBudget) { this.totalBudget = totalBudget; }

    public BigDecimal getRemainingBudget() { return remainingBudget; }
    public void setRemainingBudget(BigDecimal remainingBudget) { this.remainingBudget = remainingBudget; }

    public double getMinGPA() { return minGPA; }
    public void setMinGPA(double minGPA) { this.minGPA = minGPA; }

    public BigDecimal getIncomeThreshold() { return incomeThreshold; }
    public void setIncomeThreshold(BigDecimal incomeThreshold) { this.incomeThreshold = incomeThreshold; }

    public String getEligibleMajors() { return eligibleMajors; }
    public void setEligibleMajors(String eligibleMajors) { this.eligibleMajors = eligibleMajors; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    @Override
    public String toString() { return programName + " (" + programType + ")"; }
}
