package com.university.aid.dao;

import com.university.aid.util.DatabaseManager;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DocumentDAO {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    public static class StudentDocument {
        public int docId;
        public int studentId;
        public String studentName;
        public String docType; // e.g. "Income Proof", "ID Memo"
        public String fileName;
        public String fileType; // "pdf" or "image"
        public byte[] fileData;
        public Timestamp uploadedAt;

        public StudentDocument() {
        }
    }

    /** Upload a document for a student */
    public boolean uploadDocument(int studentId, String docType,
            String fileName, String fileType, byte[] data) {
        String sql = "INSERT INTO Student_Documents " +
                "(student_id, doc_type, file_name, file_type, file_data, uploaded_at) " +
                "VALUES (?,?,?,?,?,NOW())";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, docType);
            ps.setString(3, fileName);
            ps.setString(4, fileType);
            ps.setBytes(5, data);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Upload error: " + e.getMessage());
        }
        return false;
    }

    /** Get all documents for a specific student */
    public List<StudentDocument> getDocumentsByStudent(int studentId) {
        List<StudentDocument> list = new ArrayList<>();
        String sql = "SELECT doc_id, student_id, doc_type, file_name, file_type, uploaded_at " +
                "FROM Student_Documents WHERE student_id = ? ORDER BY uploaded_at DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudentDocument d = new StudentDocument();
                    d.docId = rs.getInt("doc_id");
                    d.studentId = rs.getInt("student_id");
                    d.docType = rs.getString("doc_type");
                    d.fileName = rs.getString("file_name");
                    d.fileType = rs.getString("file_type");
                    d.uploadedAt = rs.getTimestamp("uploaded_at");
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            System.err.println("Fetch docs error: " + e.getMessage());
        }
        return list;
    }

    /** Get all documents — for admin view */
    public List<StudentDocument> getAllDocuments() {
        List<StudentDocument> list = new ArrayList<>();
        String sql = "SELECT d.*, CONCAT(s.first_name,' ',s.last_name) AS student_name " +
                "FROM Student_Documents d " +
                "JOIN Students s ON d.student_id = s.student_id " +
                "ORDER BY d.uploaded_at DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StudentDocument d = new StudentDocument();
                d.docId = rs.getInt("doc_id");
                d.studentId = rs.getInt("student_id");
                d.studentName = rs.getString("student_name");
                d.docType = rs.getString("doc_type");
                d.fileName = rs.getString("file_name");
                d.fileType = rs.getString("file_type");
                d.uploadedAt = rs.getTimestamp("uploaded_at");
                list.add(d);
            }
        } catch (SQLException e) {
            System.err.println("Fetch all docs error: " + e.getMessage());
        }
        return list;
    }

    /** Download file bytes by doc_id */
    public byte[] downloadDocument(int docId) {
        String sql = "SELECT file_data FROM Student_Documents WHERE doc_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, docId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getBytes("file_data");
            }
        } catch (SQLException e) {
            System.err.println("Download error: " + e.getMessage());
        }
        return null;
    }

    /** Save file bytes to a temp file and return its path for opening */
    public File saveToTemp(int docId, String fileName) {
        byte[] data = downloadDocument(docId);
        if (data == null)
            return null;
        try {
            String ext = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.')) : ".bin";
            File tmp = File.createTempFile("finaid_doc_", ext);
            tmp.deleteOnExit();
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(data);
            }
            return tmp;
        } catch (IOException e) {
            System.err.println("Save temp error: " + e.getMessage());
        }
        return null;
    }
}