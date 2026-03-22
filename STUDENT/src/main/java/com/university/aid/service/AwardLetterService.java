package com.university.aid.service;

import com.university.aid.model.Award;
import com.university.aid.model.Student;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Generates a formal Award_Letter.txt for a student.
 */
public class AwardLetterService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MMMM dd, yyyy");

    public String generateLetter(Student student, Award award) {
        LocalDate fallDate   = LocalDate.of(LocalDate.now().getYear(), 9, 1);
        LocalDate springDate = LocalDate.of(LocalDate.now().getYear() + 1, 1, 15);

        return "==========================================================\n"
             + "           STATE UNIVERSITY - OFFICE OF FINANCIAL AID\n"
             + "                      OFFICIAL AWARD LETTER\n"
             + "==========================================================\n\n"
             + "Date: " + LocalDate.now().format(FMT) + "\n\n"
             + "Dear " + student.getFullName() + ",\n\n"
             + "We are pleased to inform you that you have been awarded financial\n"
             + "aid for the " + award.getAcademicYear() + " academic year.\n\n"
             + "----------------------------------------------------------\n"
             + "  AWARD DETAILS\n"
             + "----------------------------------------------------------\n"
             + "  Student ID    : " + student.getStudentId() + "\n"
             + "  Student Name  : " + student.getFullName() + "\n"
             + "  Program       : " + award.getProgramName() + "\n"
             + "  Award ID      : " + award.getAwardId() + "\n"
             + "  Academic Year : " + award.getAcademicYear() + "\n"
             + "  Total Award   : $" + award.getAwardAmount() + "\n\n"
             + "----------------------------------------------------------\n"
             + "  DISBURSEMENT SCHEDULE\n"
             + "----------------------------------------------------------\n"
             + "  Fall Semester  : $" + award.getFallDisbursement()
             + "  (Expected: " + fallDate.format(FMT) + ")\n"
             + "  Spring Semester: $" + award.getSpringDisbursement()
             + "  (Expected: " + springDate.format(FMT) + ")\n\n"
             + "----------------------------------------------------------\n"
             + "  STATUS: " + award.getStatus().toUpperCase() + "\n"
             + "----------------------------------------------------------\n\n"
             + "This award is contingent upon maintaining satisfactory academic\n"
             + "progress and continued enrollment. Please contact the Financial\n"
             + "Aid Office if you have any questions.\n\n"
             + "Sincerely,\n"
             + "Office of Financial Aid\n"
             + "State University\n"
             + "==========================================================\n";
    }

    public void saveLetterToFile(Student student, Award award) {
        String content  = generateLetter(student, award);
        String filename = "Award_Letter_" + student.getStudentId() + "_" + award.getAwardId() + ".txt";

        try (FileWriter fw = new FileWriter(filename);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(content);
            System.out.println("✅ Award letter saved: " + filename);
        } catch (IOException e) {
            System.err.println("❌ Error saving award letter: " + e.getMessage());
        }
    }
}
