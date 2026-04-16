package com.competition.db;

import com.competition.model.Competition;
import com.competition.model.Notification; // <-- V35.0 新增
import com.competition.model.Registration;
import com.competition.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报名数据访问对象 (DAO) - V35.0 (通知版)
 * <p>
 * 升级:
 * 1. (V35.0) 添加 notificationDAO 成员
 * 2. (V35.0) 修改 updateRegistrationStatus 签名并添加通知逻辑
 */
public class RegistrationDAO {

    // V35.0 新增: 引入 NotificationDAO
    private NotificationDAO notificationDAO;

    // V35.0 新增: 构造函数初始化 notificationDAO
    public RegistrationDAO() {
        this.notificationDAO = new NotificationDAO();
    }

    /**
     * (V16.0 - V35.0 未修改)
     */
    public boolean registerForCompetition(int userId, int competitionId, String materialsPath) {
        // ... (代码不变) ...
        String sql = "INSERT INTO registrations (user_id, competition_id, status, materials_path) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, competitionId);
            pstmt.setString(3, "审核中");
            pstmt.setString(4, materialsPath);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("报名失败！可能已经报名过该竞赛。");
            return false;
        }
    }

    /**
     * (V34.2 - V35.0 未修改)
     */
    public List<Map<String, Object>> getRegistrationsDetailsByUserId(int userId) {
        // ... (代码不变) ...
        List<Map<String, Object>> registrationDetailsList = new ArrayList<>();
        String sql = "SELECT c.*, r.registration_id, r.status AS registration_status, r.award AS registration_award " +
                "FROM competitions c " +
                "JOIN registrations r ON c.competition_id = r.competition_id " +
                "WHERE r.user_id = ? " +
                "ORDER BY r.submitted_at DESC";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Competition competition = new Competition();
                    competition.setCompetitionId(rs.getInt("competition_id"));
                    competition.setTitle(rs.getString("title"));
                    competition.setDescription(rs.getString("description"));
                    competition.setOrganizer(rs.getString("organizer"));
                    competition.setCategory(rs.getString("category"));
                    competition.setLevel(rs.getString("level"));
                    Timestamp deadlineTs = rs.getTimestamp("deadline");
                    if (deadlineTs != null) {
                        competition.setDeadline(deadlineTs.toLocalDateTime());
                    }
                    String status = rs.getString("registration_status");
                    String award = rs.getString("registration_award");
                    Map<String, Object> details = new HashMap<>();
                    details.put("competition", competition);
                    details.put("registration_status", status);
                    details.put("registration_award", award);
                    details.put("registration_id", rs.getInt("registration_id"));
                    registrationDetailsList.add(details);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("数据库查询用户报名详情时出错！");
        }
        return registrationDetailsList;
    }


    /**
     * (V33.0 - V35.0 未修改)
     */
    public List<Map<String, Object>> getAllRegistrationsWithDetails(Integer competitionIdFilter, String userSearchTerm) {
        // ... (代码不变) ...
        List<Map<String, Object>> registrationDetailsList = new ArrayList<>();
        String sql = "SELECT reg.*, u.username, u.student_id, u.major, c.title AS competition_title " +
                "FROM registrations reg " +
                "JOIN users u ON reg.user_id = u.user_id " +
                "JOIN competitions c ON reg.competition_id = c.competition_id ";
        List<Object> params = new ArrayList<>();
        List<String> whereClauses = new ArrayList<>();
        if (competitionIdFilter != null) { whereClauses.add("reg.competition_id = ?"); params.add(competitionIdFilter); }
        if (userSearchTerm != null && !userSearchTerm.trim().isEmpty()) { whereClauses.add("(u.username LIKE ? OR u.student_id LIKE ?)"); String likeTerm = "%" + userSearchTerm.trim() + "%"; params.add(likeTerm); params.add(likeTerm); }
        if (!whereClauses.isEmpty()) { sql += "WHERE " + String.join(" AND ", whereClauses) + " "; }
        sql += "ORDER BY reg.submitted_at DESC";
        try (Connection conn = DatabaseConnector.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int paramIndex = 1; for (Object param : params) { pstmt.setObject(paramIndex++, param); }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Registration registration = new Registration();
                registration.setRegistrationId(rs.getInt("registration_id"));
                registration.setUserId(rs.getInt("user_id"));
                registration.setCompetitionId(rs.getInt("competition_id"));
                registration.setStatus(rs.getString("status"));
                registration.setMaterialsPath(rs.getString("materials_path"));
                registration.setSubmittedAt(rs.getTimestamp("submitted_at").toLocalDateTime());
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setStudentId(rs.getString("student_id"));
                user.setMajor(rs.getString("major"));
                Competition competition = new Competition();
                competition.setCompetitionId(rs.getInt("competition_id"));
                competition.setTitle(rs.getString("competition_title"));
                Map<String, Object> details = new HashMap<>();
                details.put("registration", registration); details.put("user", user); details.put("competition", competition);
                registrationDetailsList.add(details);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return registrationDetailsList;
    }


    // ↓↓↓↓↓↓ 替换掉 V31.0c 的 updateRegistrationStatus 方法 ↓↓↓↓↓↓
    /**
     * V35.0 升级: (Admin) 更新报名状态 (并发送通知)
     * @param registrationId 要更新的报名记录 ID
     * @param newStatus      新的状态 ("已通过" 或 "未通过")
     * @param userId         【新增】接收通知的用户 ID (即申请者 ID)
     * @param competitionTitle 【新增】竞赛标题 (用于通知消息)
     * @return 是否成功
     */
    public boolean updateRegistrationStatus(int registrationId, String newStatus, int userId, String competitionTitle) { // <-- V35.0 修改签名
        String sql = "UPDATE registrations SET status = ? WHERE registration_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, registrationId);
            int rowsAffected = pstmt.executeUpdate();

            // --- V35.0 新增: 发送通知 ---
            if (rowsAffected > 0) {
                Notification notification = new Notification();
                notification.setUserId(userId); // 通知给申请者
                notification.setNotificationType("REGISTRATION_STATUS");
                notification.setRelatedId(registrationId);
                String message;
                if ("已通过".equals(newStatus)) {
                    message = "恭喜！您报名参加的竞赛 [" + competitionTitle + "] 已通过审核。";
                } else if ("未通过".equals(newStatus)) {
                    message = "很遗憾，您报名参加的竞赛 [" + competitionTitle + "] 未能通过审核。";
                } else {
                    message = "您的竞赛 [" + competitionTitle + "] 报名状态已更新为: " + newStatus; // 其他状态?
                }
                notification.setMessage(message);
                notification.setRead(false); // 初始为未读

                // 调用 NotificationDAO 添加通知 (如果失败，只打印错误，不影响主流程)
                if (!notificationDAO.addNotification(notification)) {
                    System.err.println("警告: 更新报名状态成功，但添加通知失败！ Registration ID: " + registrationId);
                }
            }
            // --- V35.0 新增结束 ---

            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // ↑↑↑↑↑↑ 替换掉 V31.0c 的 updateRegistrationStatus 方法 ↑↑↑↑↑↑


    /**
     * (V34.0 - V35.0 未修改)
     */
    public boolean updateRegistrationAward(int registrationId, String award) {
        // ... (代码不变) ...
        String sql = "UPDATE registrations SET award = ? WHERE registration_id = ?";
        try (Connection conn = DatabaseConnector.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (award == null || award.trim().isEmpty()) { pstmt.setNull(1, Types.VARCHAR); }
            else { pstmt.setString(1, award.trim()); }
            pstmt.setInt(2, registrationId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}