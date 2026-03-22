package com.university.aid.service;

import com.university.aid.dao.AidProgramDAO;
import com.university.aid.dao.AwardDAO;
import com.university.aid.dao.StudentDAO;
import com.university.aid.model.AidProgram;
import com.university.aid.model.Award;
import com.university.aid.model.Student;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EligibilityService {

    private final AidProgramDAO programDAO = new AidProgramDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final AwardDAO awardDAO = new AwardDAO();

    public enum EligibilityResult {
        ELIGIBLE, INELIGIBLE_GPA, INELIGIBLE_INCOME, INELIGIBLE_MAJOR,
        BUDGET_DEPLETED, EXCEEDS_COA, ALREADY_APPLIED
    }

    public static class CheckResult {
        public final EligibilityResult result;
        public final String message;

        public CheckResult(EligibilityResult r, String m) {
            result = r;
            message = m;
        }
    }

    public List<AidProgram> autoScreenStudent(int studentId) {
        List<AidProgram> eligible = new ArrayList<>();
        Student s = studentDAO.getStudentById(studentId);
        if (s == null)
            return eligible;
        for (AidProgram p : programDAO.getAllPrograms()) {
            if (checkEligibility(s, p).result == EligibilityResult.ELIGIBLE)
                eligible.add(p);
        }
        return eligible;
    }

    public CheckResult checkEligibility(Student s, AidProgram p) {
        String year = LocalDate.now().getYear() + "-" + (LocalDate.now().getYear() + 1);

        if (awardDAO.hasAlreadyApplied(s.getStudentId(), p.getProgramId(), year))
            return new CheckResult(EligibilityResult.ALREADY_APPLIED,
                    "You have already applied for this program this academic year.");

        if (s.getGpa() < p.getMinGPA())
            return new CheckResult(EligibilityResult.INELIGIBLE_GPA,
                    String.format("Your GPA (%.2f) is below the required %.2f.", s.getGpa(), p.getMinGPA()));

        if (p.getIncomeThreshold() != null && p.getIncomeThreshold().compareTo(BigDecimal.ZERO) > 0
                && s.getFamilyIncome().compareTo(p.getIncomeThreshold()) > 0)
            return new CheckResult(EligibilityResult.INELIGIBLE_INCOME,
                    "Your family income exceeds the threshold for this program.");

        if (!"ALL".equalsIgnoreCase(p.getEligibleMajors())) {
            boolean match = false;
            for (String m : p.getEligibleMajors().split(","))
                if (m.trim().equalsIgnoreCase(s.getMajor())) {
                    match = true;
                    break;
                }
            if (!match)
                return new CheckResult(EligibilityResult.INELIGIBLE_MAJOR,
                        "Your major (" + s.getMajor() + ") is not eligible for this program.");
        }

        if (p.getRemainingBudget().compareTo(BigDecimal.ZERO) <= 0)
            return new CheckResult(EligibilityResult.BUDGET_DEPLETED,
                    "Budget Depleted: No funds remaining in this program.");

        BigDecimal alreadyAwarded = awardDAO.getTotalAwardedToStudent(s.getStudentId(), year);
        if (alreadyAwarded.compareTo(s.getCostOfAttendance()) >= 0)
            return new CheckResult(EligibilityResult.EXCEEDS_COA,
                    "You have already received aid equal to your Cost of Attendance.");

        return new CheckResult(EligibilityResult.ELIGIBLE,
                "You are eligible! Award amount: $" + p.getMaxAmount().min(p.getRemainingBudget()));
    }

    public int applyForAid(int studentId, int programId) {
        Student student = studentDAO.getStudentById(studentId);
        AidProgram program = programDAO.getProgramById(programId);
        if (student == null || program == null)
            return -1;

        CheckResult cr = checkEligibility(student, program);
        if (cr.result != EligibilityResult.ELIGIBLE)
            return -1;

        String year = LocalDate.now().getYear() + "-" + (LocalDate.now().getYear() + 1);
        BigDecimal alreadyAwarded = awardDAO.getTotalAwardedToStudent(studentId, year);
        BigDecimal maxAllowable = student.getCostOfAttendance().subtract(alreadyAwarded);
        BigDecimal finalAmount = program.getMaxAmount()
                .min(program.getRemainingBudget())
                .min(maxAllowable);

        if (!programDAO.deductBudget(programId, finalAmount))
            return -1;

        Award award = new Award();
        award.setStudentId(studentId);
        award.setProgramId(programId);
        award.setAwardAmount(finalAmount);
        award.setStatus(Award.STATUS_APPLIED);
        award.setAcademicYear(year);
        award.setApplicationDate(LocalDate.now());

        return awardDAO.insertAward(award);
    }

    public boolean advanceStatus(int awardId, String currentStatus) {
        String next = getNextStatus(currentStatus);
        if (next == null)
            return false;
        if (next.equals(Award.STATUS_APPLIED_TO_ACCOUNT))
            return awardDAO.updateAwardStatusWithDate(awardId, next, LocalDate.now());
        return awardDAO.updateAwardStatus(awardId, next);
    }

    private String getNextStatus(String current) {
        switch (current) {
            case Award.STATUS_APPLIED:
                return Award.STATUS_ELIGIBLE;
            case Award.STATUS_ELIGIBLE:
                return Award.STATUS_APPROVED;
            case Award.STATUS_APPROVED:
                return Award.STATUS_PENDING_DISBURSE;
            case Award.STATUS_PENDING_DISBURSE:
                return Award.STATUS_APPLIED_TO_ACCOUNT;
            default:
                return null;
        }
    }

    public boolean rejectAward(int awardId, int programId, BigDecimal amount) {
        programDAO.restoreBudget(programId, amount);
        return awardDAO.updateAwardStatus(awardId, Award.STATUS_REJECTED);
    }
}