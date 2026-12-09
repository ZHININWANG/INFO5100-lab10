package edu.neu.info5100.dao;

import edu.neu.info5100.db.DBConnection;
import edu.neu.info5100.model.RequestStatus;
import edu.neu.info5100.model.WorkRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkRequestDAO {

    public void create(String requestType, int senderId, int receiverId,
                       int courseId, String message) throws SQLException {
        create(requestType, senderId, receiverId, courseId, 0, message);
    }

    /** studentId is the student this request chain is about (0 = none). */
    public void create(String requestType, int senderId, int receiverId,
                       int courseId, int studentId, String message) throws SQLException {
        String sql = "INSERT INTO work_requests "
                   + "(request_type, sender_id, receiver_id, course_id, student_id, status, message) "
                   + "VALUES (?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, requestType);
            ps.setInt(2, senderId);
            ps.setInt(3, receiverId);
            ps.setInt(4, courseId);
            if (studentId > 0) ps.setInt(5, studentId); else ps.setNull(5, Types.INTEGER);
            ps.setString(6, RequestStatus.PENDING.name());
            ps.setString(7, message);
            ps.executeUpdate();
        }
    }

    public List<WorkRequest> listBySender(int senderId) throws SQLException {
        return query("SELECT * FROM work_requests WHERE sender_id = ? ORDER BY id DESC",
                senderId);
    }

    public List<WorkRequest> listByReceiver(int receiverId) throws SQLException {
        return query("SELECT * FROM work_requests WHERE receiver_id = ? ORDER BY id DESC",
                receiverId);
    }

    public WorkRequest findById(int id) throws SQLException {
        List<WorkRequest> list = query("SELECT * FROM work_requests WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public void updateStatus(int id, RequestStatus status) throws SQLException {
        String sql = "UPDATE work_requests SET status = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    private List<WorkRequest> query(String sql, int param) throws SQLException {
        List<WorkRequest> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private WorkRequest map(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        WorkRequest r = new WorkRequest(
                rs.getInt("id"),
                rs.getString("request_type"),
                rs.getInt("sender_id"),
                rs.getInt("receiver_id"),
                rs.getInt("course_id"),
                RequestStatus.valueOf(rs.getString("status")),
                rs.getString("message"),
                ts == null ? null : ts.toLocalDateTime());
        r.setStudentId(rs.getInt("student_id"));
        return r;
    }
}
