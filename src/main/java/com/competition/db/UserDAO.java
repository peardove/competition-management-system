package com.competition.db;

import com.competition.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 用户数据访问对象 (DAO) - V5.0 个人中心版
 * <p>
 * 升级: 新增 updateUser 和 updatePassword 方法
 */
public class UserDAO {

    // ↓↓↓↓↓↓ 替换掉旧的 login 方法 ↓↓↓↓↓↓
    /**
     * 用户登录 (V31.0b 升级)
     * 现在会查询并返回用户的 role
     */
    public User login(String username, String password) {
        // V31.0b: SELECT 子句添加 role
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setMajor(rs.getString("major"));
                    user.setGrade(rs.getString("grade"));
                    user.setStudentId(rs.getString("student_id"));
                    user.setPreferences(rs.getString("preferences"));
                    user.setHistory(rs.getString("history"));
                    user.setRole(rs.getString("role")); // <-- V31.0b 新增: 获取 role
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("数据库查询出错！");
        }
        return null;
    }
    // ↑↑↑↑↑↑ 替换掉旧的 login 方法 ↑↑↑↑↑↑

    /**
     * V4.0 智能版用户注册 (此方法不变)
     */
    public String registerUser(User user) {
        String sql = "INSERT INTO users (username, password, student_id, major, grade, preferences) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getStudentId());
            pstmt.setString(4, user.getMajor());
            pstmt.setString(5, user.getGrade());
            pstmt.setString(6, user.getPreferences());

            int affectedRows = pstmt.executeUpdate();

            return (affectedRows > 0) ? "SUCCESS" : "注册失败，未知错误。";

        } catch (SQLException e) {
            e.printStackTrace();
            String errorMsg = e.getMessage().toLowerCase();
            if (errorMsg.contains("users.username_unique")) {
                return "注册失败：用户名已存在！";
            } else if (errorMsg.contains("users.student_id_unique")) {
                return "注册失败：该学号已被注册！";
            } else if (errorMsg.contains("duplicate entry")) {
                if (errorMsg.contains(user.getUsername())) {
                    return "注册失败：用户名已存在！";
                } else if (errorMsg.contains(user.getStudentId())) {
                    return "注册失败：该学号已被注册！";
                }
            }
            return "注册失败：数据库错误！";
        }
    }

    // --- V14.0 新增方法 (开始) ---

    /**
     * V14.0 新增: 更新用户个人信息
     * (注意: 不更新用户名和密码)
     * @param user 包含最新信息的 User 对象
     * @return true 如果更新成功, 否则 false
     */
    public boolean updateUser(User user) {
        // 严格遵守《项目设计规范.docx》中的字段名
        String sql = "UPDATE users SET student_id = ?, major = ?, grade = ?, preferences = ?, history = ? " +
                "WHERE user_id = ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getStudentId());
            pstmt.setString(2, user.getMajor());
            pstmt.setString(3, user.getGrade());
            pstmt.setString(4, user.getPreferences());
            pstmt.setString(5, user.getHistory());
            pstmt.setInt(6, user.getUserId()); // 关键: 必须有 WHERE

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("更新用户信息时数据库出错！");
            return false;
        }
    }

    /**
     * V14.0 新增: 更新用户密码
     * @param userId 用户的 ID
     * @param newPassword 加密后的新密码
     * @return true 如果更新成功, 否则 false
     */
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPassword);
            pstmt.setInt(2, userId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("更新用户密码时数据库出错！");
            return false;
        }
    }
    // --- V14.0 新增方法 (结束) ---
}