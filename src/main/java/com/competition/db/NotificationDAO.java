package com.competition.db;

import com.competition.model.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

/**
 * (V35.0 新增)
 * 通知数据访问对象 (DAO)
 */
public class NotificationDAO {

    /**
     * V35.0 新增: 添加一条新通知
     * @param notification 要添加的通知对象 (不含 ID, createdAt 会自动生成)
     * @return 是否添加成功
     */
    public boolean addNotification(Notification notification) {
        String sql = "INSERT INTO notifications (user_id, message, notification_type, related_id, is_read, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, notification.getUserId());
            pstmt.setString(2, notification.getMessage());
            pstmt.setString(3, notification.getNotificationType());

            // 处理可能为 null 的 relatedId
            if (notification.getRelatedId() != null) {
                pstmt.setInt(4, notification.getRelatedId());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }

            pstmt.setBoolean(5, notification.isRead()); // 通常是 false
            pstmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now())); // 使用当前时间

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * V35.0 新增: 根据用户 ID 获取【未读】通知列表 (按时间倒序)
     * @param userId 用户 ID
     * @return 未读通知列表
     */
    public List<Notification> getUnreadNotificationsByUserId(int userId) {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? AND is_read = FALSE ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notifications;
    }

    /**
     * V35.0 新增: 根据用户 ID 获取【所有】通知列表 (按时间倒序)
     * @param userId 用户 ID
     * @return 所有通知列表
     */
    public List<Notification> getAllNotificationsByUserId(int userId) {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return notifications;
    }


    /**
     * V35.0 新增: 将指定 ID 的通知标记为已读
     * @param notificationId 通知 ID
     * @return 是否成功
     */
    public boolean markNotificationAsRead(int notificationId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE notification_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, notificationId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * V35.0 新增: 将指定用户的所有【未读】通知标记为已读
     * @param userId 用户 ID
     * @return 更新的记录数 (可能为 0)
     */
    public int markAllNotificationsAsRead(int userId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ? AND is_read = FALSE";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate(); // 返回影响的行数
        } catch (SQLException e) {
            e.printStackTrace();
            return -1; // 表示出错
        }
    }

    /**
     * V35.0 新增: 计算指定用户的【未读】通知数量
     * @param userId 用户 ID
     * @return 未读通知数量, 如果出错返回 -1
     */
    public int countUnreadNotifications(int userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // 表示出错或未找到
    }


    /**
     * V35.0 新增: 辅助方法 - 将 ResultSet 映射到 Notification 对象
     */
    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setNotificationId(rs.getInt("notification_id"));
        notification.setUserId(rs.getInt("user_id"));
        notification.setMessage(rs.getString("message"));
        notification.setNotificationType(rs.getString("notification_type"));
        // getObject 用于处理可能为 NULL 的 Integer
        notification.setRelatedId((Integer) rs.getObject("related_id"));
        notification.setRead(rs.getBoolean("is_read"));
        notification.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return notification;
    }
}