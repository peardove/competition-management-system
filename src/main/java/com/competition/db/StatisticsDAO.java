package com.competition.db;

import com.competition.model.Competition;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计数据访问对象 (DAO) - V4.3 (个人统计版)
 * <p>
 * 升级:
 * 1. (V43.0) 新增 getPersonalStats(int userId) 方法
 */
public class StatisticsDAO {

    /**
     * 获取基础统计数据
     */
    public Map<String, Integer> getBasicStats() {
        Map<String, Integer> stats = new HashMap<>();
        String[] queries = {
                "SELECT COUNT(*) FROM users",
                "SELECT COUNT(*) FROM competitions",
                "SELECT COUNT(*) FROM teams",
                "SELECT COUNT(*) FROM resources"
        };
        String[] keys = {
                "totalUsers",
                "totalCompetitions",
                "totalTeams",
                "totalResources"
        };

        try (Connection conn = DatabaseConnector.getConnection()) {
            for (int i = 0; i < queries.length; i++) {
                try (PreparedStatement pstmt = conn.prepareStatement(queries[i]);
                     ResultSet rs = pstmt.executeQuery()) {

                    if (rs.next()) {
                        stats.put(keys[i], rs.getInt(1));
                    } else {
                        stats.put(keys[i], 0);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("查询统计数据时出错！");
            for (String key : keys) {
                stats.putIfAbsent(key, 0);
            }
        }
        return stats;
    }

    /**
     * V41.0 升级: 统计竞赛热度（按报名人数）
     * (用于填充 V19.0 的柱状图)
     * (V41.0) 新增 LIMIT 15 来防止 UI 过度拥挤
     * @return 一个有序的 Map (LinkedHashMap)，Key=竞赛标题, Value=报名人数
     */
    public Map<String, Integer> getCompetitionPopularity() {
        Map<String, Integer> popularityMap = new LinkedHashMap<>();

        String sql = "SELECT c.title, COUNT(r.registration_id) AS count " +
                "FROM competitions c " +
                "LEFT JOIN registrations r ON c.competition_id = r.competition_id " +
                "GROUP BY c.title " +
                "ORDER BY count DESC " +
                "LIMIT 15";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String title = rs.getString("title");
                int count = rs.getInt("count");
                popularityMap.put(title, count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查询竞赛热度统计(V41.0)时出错！");
        }
        return popularityMap;
    }

    /**
     * V39.0 新增: 获取最热门的竞赛列表 (返回 Competition 对象)
     * (用于 V39.0 "热门竞赛" 推荐板块)
     *
     * @param limit 要获取的竞赛数量 (例如 5)
     * @return 按报名人数排序的 Competition 对象列表
     */
    public List<Competition> getPopularCompetitions(int limit) {
        List<Competition> popularList = new ArrayList<>();
        String sql = "SELECT c.*, COUNT(r.registration_id) AS count " +
                "FROM competitions c " +
                "LEFT JOIN registrations r ON c.competition_id = r.competition_id " +
                "GROUP BY c.competition_id, c.title, c.description, c.organizer, c.category, c.level, c.deadline " +
                "ORDER BY count DESC " +
                "LIMIT ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    popularList.add(mapRowToCompetition(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查询热门竞赛(V39.0)时数据库出错！");
        }
        return popularList;
    }

    /**
     * V39.0 新增: 辅助方法 (从 CompetitionDAO 复制)
     * 将 ResultSet 的当前行映射到 Competition 对象
     *
     * @param rs ResultSet (已调用 rs.next())
     * @return 映射好的 Competition 对象
     * @throws SQLException
     */
    private Competition mapRowToCompetition(ResultSet rs) throws SQLException {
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
        return competition;
    }

    /**
     * V40.0 新增: 统计竞赛类型分布
     * (用于 V40.0 的饼图)
     * @return 一个有序的 Map (LinkedHashMap)，Key=竞赛类别, Value=该类别竞赛数量
     */
    public Map<String, Integer> getCompetitionTypeDistribution() {
        Map<String, Integer> typeDistributionMap = new LinkedHashMap<>();
        String sql = "SELECT category, COUNT(*) as count " +
                "FROM competitions " +
                "WHERE category IS NOT NULL AND category != '' " +
                "GROUP BY category " +
                "ORDER BY count DESC";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String category = rs.getString("category");
                int count = rs.getInt("count");
                typeDistributionMap.put(category, count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查询竞赛类型分布(V40.0)时出错！");
        }

        return typeDistributionMap;
    }

    /**
     * V40.1 新增: 统计各专业参赛情况
     * (用于 V40.1 的柱状图)
     * @return 一个有序的 Map (LinkedHashMap)，Key=专业名称, Value=该专业总报名人次
     */
    public Map<String, Integer> getMajorParticipationStats() {
        Map<String, Integer> majorStatsMap = new LinkedHashMap<>();
        String sql = "SELECT u.major, COUNT(r.registration_id) AS count " +
                "FROM registrations r " +
                "JOIN users u ON r.user_id = u.user_id " +
                "WHERE u.major IS NOT NULL AND u.major != '' " +
                "GROUP BY u.major " +
                "ORDER BY count DESC";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String major = rs.getString("major");
                int count = rs.getInt("count");
                majorStatsMap.put(major, count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查询各专业参赛统计(V40.1)时出错！");
        }

        return majorStatsMap;
    }

    /**
     * V43.0 新增: 获取个人参赛统计数据
     * @param userId 当前登录用户的 ID
     * @return 一个 Map, 包含 "totalRegistrations", "approvedRegistrations", "totalAwards"
     */
    public Map<String, Integer> getPersonalStats(int userId) {
        Map<String, Integer> personalStats = new HashMap<>();
        personalStats.put("totalRegistrations", 0);
        personalStats.put("approvedRegistrations", 0);
        personalStats.put("totalAwards", 0);

        String totalSql = "SELECT COUNT(*) FROM registrations WHERE user_id = ?";
        String approvedSql = "SELECT COUNT(*) FROM registrations WHERE user_id = ? AND status = '已通过'";
        String awardsSql = "SELECT COUNT(*) FROM registrations WHERE user_id = ? AND award IS NOT NULL AND award != ''";

        try (Connection conn = DatabaseConnector.getConnection()) {
            // 查询总报名次数
            try (PreparedStatement pstmt = conn.prepareStatement(totalSql)) {
                pstmt.setInt(1, userId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        personalStats.put("totalRegistrations", rs.getInt(1));
                    }
                }
            }
            // 查询成功参赛次数
            try (PreparedStatement pstmt = conn.prepareStatement(approvedSql)) {
                pstmt.setInt(1, userId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        personalStats.put("approvedRegistrations", rs.getInt(1));
                    }
                }
            }
            // 查询总获奖次数
            try (PreparedStatement pstmt = conn.prepareStatement(awardsSql)) {
                pstmt.setInt(1, userId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        personalStats.put("totalAwards", rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查询个人参赛统计(V43.0)时出错！ UserID: " + userId);
        }
        return personalStats;
    }
}