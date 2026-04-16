package com.competition.db;

import com.competition.model.Notification; // <-- V35.0 新增
import com.competition.model.Team;
import com.competition.model.User;

import java.sql.*;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * V35.0 升级: 团队数据访问对象 (DAO) (通知版)
 * <p>
 * 升级:
 * 1. (V35.0) 添加 notificationDAO 成员
 * 2. (V35.0) 修改 updateMemberStatus, kickMember, leaveTeam 签名并添加通知逻辑
 * 3. (V35.0) dissolveTeam 不变 (通知由 Controller 处理)
 */
public class TeamDAO {

    // V35.0 新增: 引入 NotificationDAO
    private NotificationDAO notificationDAO;

    // V35.0 新增: 构造函数初始化
    public TeamDAO() {
        this.notificationDAO = new NotificationDAO();
    }

    /**
     * (V7.0 - V35.0 未修改)
     */
    public boolean createTeam(Team team) {
        // ... (代码不变) ...
        String insertTeamSql = "INSERT INTO teams (team_name, competition_id, leader_id, description, is_full) VALUES (?, ?, ?, ?, ?)"; String insertMemberSql = "INSERT INTO team_members (team_id, user_id, status) VALUES (?, ?, ?)"; Connection conn = null; PreparedStatement pstmtTeam = null; PreparedStatement pstmtMember = null; ResultSet generatedKeys = null; try { conn = DatabaseConnector.getConnection(); conn.setAutoCommit(false); pstmtTeam = conn.prepareStatement(insertTeamSql, PreparedStatement.RETURN_GENERATED_KEYS); pstmtTeam.setString(1, team.getTeamName()); pstmtTeam.setInt(2, team.getCompetitionId()); pstmtTeam.setInt(3, team.getLeaderId()); pstmtTeam.setString(4, team.getDescription()); pstmtTeam.setBoolean(5, team.isFull()); int affectedRows = pstmtTeam.executeUpdate(); if (affectedRows == 0) throw new SQLException("创建团队失败，没有行被插入。"); int newTeamId = -1; generatedKeys = pstmtTeam.getGeneratedKeys(); if (generatedKeys.next()) newTeamId = generatedKeys.getInt(1); else throw new SQLException("创建团队失败，无法获取新 team_id。"); pstmtMember = conn.prepareStatement(insertMemberSql); pstmtMember.setInt(1, newTeamId); pstmtMember.setInt(2, team.getLeaderId()); pstmtMember.setString(3, "已加入"); pstmtMember.executeUpdate(); conn.commit(); return true; } catch (SQLException e) { e.printStackTrace(); if (conn != null) { try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); } } System.out.println("创建团队失败！"); return false; } finally { try { if (generatedKeys != null) generatedKeys.close(); if (pstmtMember != null) pstmtMember.close(); if (pstmtTeam != null) pstmtTeam.close(); if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); } }
    }

    /**
     * (V23.0 - V35.0 未修改)
     */
    public List<Team> getTeamsByUserId(int userId) { /* ... (代码不变) ... */
        List<Team> teamList = new ArrayList<>(); String sql = "SELECT t.*, c.title as competitionName, u.username as leaderName FROM teams t JOIN team_members tm ON t.team_id = tm.team_id JOIN competitions c ON t.competition_id = c.competition_id JOIN users u ON t.leader_id = u.user_id WHERE tm.user_id = ? AND tm.status = '已加入'"; try (Connection conn = DatabaseConnector.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) { pstmt.setInt(1, userId); try (ResultSet rs = pstmt.executeQuery()) { while (rs.next()) { Team team = mapResultSetToTeam(rs); teamList.add(team); } } } catch (SQLException e) { e.printStackTrace(); } return teamList;
    }

    /**
     * (V23.0 - V35.0 未修改)
     */
    public List<Team> getAvailableTeams(int userId) { /* ... (代码不变) ... */
        List<Team> teamList = new ArrayList<>(); String sql = "SELECT t.*, c.title as competitionName, u.username as leaderName FROM teams t JOIN competitions c ON t.competition_id = c.competition_id JOIN users u ON t.leader_id = u.user_id WHERE t.is_full = 0 AND NOT EXISTS ( SELECT 1 FROM team_members tm WHERE tm.team_id = t.team_id AND tm.user_id = ?)"; try (Connection conn = DatabaseConnector.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) { pstmt.setInt(1, userId); try (ResultSet rs = pstmt.executeQuery()) { while (rs.next()) { Team team = mapResultSetToTeam(rs); teamList.add(team); } } } catch (SQLException e) { e.printStackTrace(); } return teamList;
    }

    /**
     * (V8.0 - V35.0 未修改)
     */
    public boolean applyToTeam(int teamId, int userId) { /* ... (代码不变) ... */
        String sql = "INSERT INTO team_members (team_id, user_id, status) VALUES (?, ?, ?)"; try (Connection conn = DatabaseConnector.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) { pstmt.setInt(1, teamId); pstmt.setInt(2, userId); pstmt.setString(3, "申请中"); int affectedRows = pstmt.executeUpdate(); return affectedRows > 0; } catch (SQLException e) { e.printStackTrace(); System.out.println("申请失败！可能已经申请过该团队。"); return false; }
    }

    /**
     * (V23.0 - V35.0 未修改)
     */
    private Team mapResultSetToTeam(ResultSet rs) throws SQLException { /* ... (代码不变) ... */
        Team team = new Team(); team.setTeamId(rs.getInt("team_id")); team.setTeamName(rs.getString("team_name")); team.setCompetitionId(rs.getInt("competition_id")); team.setLeaderId(rs.getInt("leader_id")); team.setDescription(rs.getString("description")); team.setFull(rs.getBoolean("is_full")); team.setCompetitionName(rs.getString("competitionName")); team.setLeaderName(rs.getString("leaderName")); team.setSubmissionPath(rs.getString("submission_path")); return team;
    }

    /**
     * (V9.0 - V35.0 未修改)
     */
    public List<User> getPendingApplicants(int teamId) { /* ... (代码不变) ... */
        List<User> applicants = new ArrayList<>(); String sql = "SELECT u.* FROM users u JOIN team_members tm ON u.user_id = tm.user_id WHERE tm.team_id = ? AND tm.status = '申请中'"; try (Connection conn = DatabaseConnector.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) { pstmt.setInt(1, teamId); try (ResultSet rs = pstmt.executeQuery()) { while (rs.next()) { User user = mapResultSetToUser(rs); applicants.add(user); } } } catch (SQLException e) { e.printStackTrace(); } return applicants;
    }

    // ↓↓↓↓↓↓ 替换掉 V9.0 的 updateMemberStatus 方法 ↓↓↓↓↓↓
    /**
     * V35.0 升级: 更新团队成员的状态 (批准或拒绝) (并发送通知)
     * @param teamId    团队 ID
     * @param userId    要更新状态的用户 ID (申请者)
     * @param newStatus 新状态 ("已加入" 或 "已拒绝")
     * @param teamName  【新增】团队名称 (用于通知)
     * @return 是否成功
     */
    public boolean updateMemberStatus(int teamId, int userId, String newStatus, String teamName) { // <-- V35.0 修改签名
        String sql;
        if ("已加入".equals(newStatus)) {
            sql = "UPDATE team_members SET status = ? WHERE team_id = ? AND user_id = ?";
        } else if ("已拒绝".equals(newStatus)) {
            // 拒绝申请直接删除记录
            sql = "DELETE FROM team_members WHERE team_id = ? AND user_id = ? AND status = '申请中'";
        } else {
            return false; // 不支持的状态
        }

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if ("已加入".equals(newStatus)) {
                pstmt.setString(1, newStatus);
                pstmt.setInt(2, teamId);
                pstmt.setInt(3, userId);
            } else { // 拒绝
                pstmt.setInt(1, teamId);
                pstmt.setInt(2, userId);
            }
            int affectedRows = pstmt.executeUpdate();

            // --- V35.0 新增: 发送通知 ---
            if (affectedRows > 0) {
                Notification notification = new Notification();
                notification.setUserId(userId); // 通知给申请者
                notification.setNotificationType("TEAM_STATUS");
                notification.setRelatedId(teamId);
                String message;
                if ("已加入".equals(newStatus)) {
                    message = "恭喜！您加入团队 [" + teamName + "] 的申请已被批准。";
                } else { // 拒绝
                    message = "很遗憾，您加入团队 [" + teamName + "] 的申请已被拒绝。";
                }
                notification.setMessage(message);
                notification.setRead(false);

                if (!notificationDAO.addNotification(notification)) {
                    System.err.println("警告: 更新团队成员状态成功，但添加通知失败！ Team ID: " + teamId + ", User ID: " + userId);
                }
            }
            // --- V35.0 新增结束 ---

            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // ↑↑↑↑↑↑ 替换掉 V9.0 的 updateMemberStatus 方法 ↑↑↑↑↑↑

    /**
     * (V22.1 - V35.0 未修改)
     */
    public List<Map.Entry<User, String>> getTeamMembersWithStatus(int teamId) { /* ... (代码不变) ... */
        List<Map.Entry<User, String>> members = new ArrayList<>(); String sql = "SELECT u.*, tm.status FROM users u JOIN team_members tm ON u.user_id = tm.user_id WHERE tm.team_id = ?"; try (Connection conn = DatabaseConnector.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) { pstmt.setInt(1, teamId); try (ResultSet rs = pstmt.executeQuery()) { while (rs.next()) { User user = mapResultSetToUser(rs); String status = rs.getString("status"); members.add(new AbstractMap.SimpleEntry<>(user, status)); } } } catch (SQLException e) { e.printStackTrace(); System.err.println("查询团队成员列表时出错！ Team ID: " + teamId); } return members;
    }

    // ↓↓↓↓↓↓ 替换掉 V22.0 的 leaveTeam 方法 ↓↓↓↓↓↓
    /**
     * V35.0 升级: 用户退出团队 (并通知队长)
     * @param teamId     团队 ID
     * @param userId     退出团队的用户 ID
     * @param leaderId   【新增】队长的 ID (接收通知)
     * @param teamName   【新增】团队名称 (用于通知)
     * @param memberName 【新增】退出成员的用户名 (用于通知)
     * @return 是否成功
     */
    public boolean leaveTeam(int teamId, int userId, int leaderId, String teamName, String memberName) { // <-- V35.0 修改签名
        String sql = "DELETE FROM team_members WHERE team_id = ? AND user_id = ? AND status = '已加入'";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, teamId);
            pstmt.setInt(2, userId);
            int affectedRows = pstmt.executeUpdate();

            // --- V35.0 新增: 通知队长 ---
            if (affectedRows > 0 && userId != leaderId) { // 自己退出不需要通知自己
                Notification notification = new Notification();
                notification.setUserId(leaderId); // 通知给队长
                notification.setNotificationType("TEAM_MEMBER_LEFT");
                notification.setRelatedId(teamId);
                notification.setMessage("成员 [" + memberName + "] 已退出您的团队 [" + teamName + "]。");
                notification.setRead(false);

                if (!notificationDAO.addNotification(notification)) {
                    System.err.println("警告: 用户退出团队成功，但添加通知失败！ Team ID: " + teamId + ", User ID: " + userId);
                }
            }
            // --- V35.0 新增结束 ---

            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("用户退出团队时数据库出错！ Team ID: " + teamId + ", User ID: " + userId);
            return false;
        }
    }
    // ↑↑↑↑↑↑ 替换掉 V22.0 的 leaveTeam 方法 ↑↑↑↑↑↑

    // ↓↓↓↓↓↓ 替换掉 V22.1 的 kickMember 方法 ↓↓↓↓↓↓
    /**
     * V35.0 升级: 队长踢出成员 (并通知被踢成员)
     * @param teamId   团队 ID
     * @param userId   被踢出的用户 ID
     * @param teamName 【新增】团队名称 (用于通知)
     * @return 是否成功
     */
    public boolean kickMember(int teamId, int userId, String teamName) { // <-- V35.0 修改签名
        String sql = "DELETE FROM team_members WHERE team_id = ? AND user_id = ? AND status = '已加入'";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, teamId);
            pstmt.setInt(2, userId);
            int affectedRows = pstmt.executeUpdate();

            // --- V35.0 新增: 通知被踢成员 ---
            if (affectedRows > 0) {
                Notification notification = new Notification();
                notification.setUserId(userId); // 通知给被踢者
                notification.setNotificationType("TEAM_KICKED");
                notification.setRelatedId(teamId);
                notification.setMessage("您已被移出团队 [" + teamName + "]。");
                notification.setRead(false);

                if (!notificationDAO.addNotification(notification)) {
                    System.err.println("警告: 踢出成员成功，但添加通知失败！ Team ID: " + teamId + ", User ID: " + userId);
                }
            }
            // --- V35.0 新增结束 ---

            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("队长踢出成员时数据库出错！ Team ID: " + teamId + ", User ID: " + userId);
            return false;
        }
    }
    // ↑↑↑↑↑↑ 替换掉 V22.1 的 kickMember 方法 ↑↑↑↑↑↑

    /**
     * (V22.1 - V35.0 未修改)
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException { /* ... (代码不变) ... */
        User user = new User(); user.setUserId(rs.getInt("user_id")); user.setUsername(rs.getString("username")); user.setPassword(rs.getString("password")); user.setMajor(rs.getString("major")); user.setGrade(rs.getString("grade")); user.setStudentId(rs.getString("student_id")); user.setPreferences(rs.getString("preferences")); user.setHistory(rs.getString("history")); user.setRole(rs.getString("role")); // V31.0a added role
        return user;
    }


    /**
     * V22.2 新增: 解散团队 (事务处理)
     * (V35.0 未修改 - 通知由 Controller 处理)
     */
    public boolean dissolveTeam(int teamId) { /* ... (代码不变) ... */
        String deleteMembersSql = "DELETE FROM team_members WHERE team_id = ?"; String deleteTeamSql = "DELETE FROM teams WHERE team_id = ?"; Connection conn = null; PreparedStatement pstmtMembers = null; PreparedStatement pstmtTeam = null; try { conn = DatabaseConnector.getConnection(); conn.setAutoCommit(false); pstmtMembers = conn.prepareStatement(deleteMembersSql); pstmtMembers.setInt(1, teamId); pstmtMembers.executeUpdate(); pstmtTeam = conn.prepareStatement(deleteTeamSql); pstmtTeam.setInt(1, teamId); int teamAffectedRows = pstmtTeam.executeUpdate(); conn.commit(); return teamAffectedRows > 0; } catch (SQLException e) { e.printStackTrace(); if (conn != null) { try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); } } System.err.println("解散团队时数据库出错！ Team ID: " + teamId); return false; } finally { try { if (pstmtMembers != null) pstmtMembers.close(); if (pstmtTeam != null) pstmtTeam.close(); if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); } }
    }

    /**
     * (V23.0 - V35.0 未修改)
     */
    public boolean updateTeamSubmissionPath(int teamId, String filePath) { /* ... (代码不变) ... */
        String sql = "UPDATE teams SET submission_path = ? WHERE team_id = ?"; try (Connection conn = DatabaseConnector.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) { if (filePath == null || filePath.trim().isEmpty()) { pstmt.setNull(1, Types.VARCHAR); } else { pstmt.setString(1, filePath.trim()); } pstmt.setInt(2, teamId); pstmt.executeUpdate(); return true; } catch (SQLException e) { e.printStackTrace(); System.err.println("更新团队作品路径时数据库出错！ Team ID: " + teamId); return false; }
    }
}