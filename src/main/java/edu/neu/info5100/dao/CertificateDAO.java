package edu.neu.info5100.dao;

import edu.neu.info5100.db.DBConnection;
import edu.neu.info5100.model.Certificate;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CertificateDAO {

    public void issue(int studentId, int courseId, int issuedBy) throws SQLException {
        String sql = "INSERT INTO certificates (student_id, course_id, issued_by, issue_date) "
                   + "VALUES (?,?,?,CURDATE())";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setInt(3, issuedBy);
            ps.executeUpdate();
        }
    }

    public boolean exists(int studentId, int courseId) throws SQLException {
        String sql = "SELECT 1 FROM certificates WHERE student_id = ? AND course_id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Certificate> listByStudent(int studentId) throws SQLException {
        List<Certificate> list = new ArrayList<>();
        String sql = "SELECT * FROM certificates WHERE student_id = ? ORDER BY id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Certificate(
                            rs.getInt("id"),
                            rs.getInt("student_id"),
                            rs.getInt("course_id"),
                            rs.getInt("issued_by"),
                            rs.getDate("issue_date").toLocalDate()));
                }
            }
        }
        return list;
    }
}

