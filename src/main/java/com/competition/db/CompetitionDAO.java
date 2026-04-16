package com.competition.db;

import com.competition.model.Competition;
import com.competition.model.User; // <-- V18.0 新增

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet; // <-- V18.0 新增
import java.util.LinkedHashMap; // V19.0 新增: 用于保持排序 (Oops, 上次我忘了在 V18.0 代码里加这个 import)
import java.util.List;
import java.util.Map;   // Map 接口 (Oops, 上次我忘了在 V18.0 代码里加这个 import)
import java.util.Set; // <-- V18.0 新增

/**
 * 竞赛数据访问对象 (DAO) - V4.1 (爬虫去重版)
 * <p>
 * 升级:
 * 1. (V17.0) 新增 addCompetition, updateCompetition, deleteCompetition
 * 2. (V18.0) 新增 getRecommendedCompetitions (智能推荐)
 * 3. (V20.1) 新增 findByTitle (爬虫去重)
 */
public class CompetitionDAO {

    /**
     * V2.0 升级: 获取所有竞赛信息 (支持筛选和搜索)
     * (此方法不变) [cite: 17-94]
     */
    public List<Competition> getAllCompetitions(String searchTerm, String category, String level) {
        List<Competition> competitionList = new ArrayList<>();

        // (此方法的全部实现保持不变) [cite: 17-94]
        StringBuilder sql = new StringBuilder("SELECT * FROM competitions");
        List<Object> params = new ArrayList<>();
        List<String> whereClauses = new ArrayList<>();
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            whereClauses.add("title LIKE ?");
            params.add("%" + searchTerm.trim() + "%");
        }
        if (category != null && !category.trim().isEmpty()) {
            whereClauses.add("category = ?");
            params.add(category.trim());
        }
        if (level != null && !level.trim().isEmpty()) {
            whereClauses.add("level = ?");
            params.add(level.trim());
        }
        if (!whereClauses.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", whereClauses));
        }
        sql.append(" ORDER BY deadline DESC");
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Competition competition = mapRowToCompetition(rs); // V20.1: Extract mapping logic
                    competitionList.add(competition);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("数据库查询(带筛选)所有竞赛时出错！");
        }
        return competitionList;
    }

    /**
     * V15.0 新增: 获取所有不重复的“竞赛类别”
     * (此方法不变) [cite: 100-117]
     */
    public List<String> getDistinctCategories() {
        // (此方法的实现不变) [cite: 100-117]
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM competitions WHERE category IS NOT NULL AND category != '' ORDER BY category";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查询竞赛类别时出错！");
        }
        return categories;
    }

    /**
     * V15.0 新增: 获取所有不重复的“竞赛级别”
     * (此方法不变) [cite: 123-140]
     */
    public List<String> getDistinctLevels() {
        // (此方法的实现不变) [cite: 123-140]
        List<String> levels = new ArrayList<>();
        String sql = "SELECT DISTINCT level FROM competitions WHERE level IS NOT NULL AND level != '' ORDER BY level";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                levels.add(rs.getString("level"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查询竞赛级别时出错！");
        }
        return levels;
    }

    /**
     * V17.0 新增: 添加一场新竞赛
     * (此方法不变) [cite: 147-172]
     */
    public boolean addCompetition(Competition comp) {
        // (此方法的实现不变) [cite: 147-172]
        String sql = "INSERT INTO competitions (title, description, organizer, category, level, deadline) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, comp.getTitle());
            pstmt.setString(2, comp.getDescription());
            pstmt.setString(3, comp.getOrganizer());
            pstmt.setString(4, comp.getCategory());
            pstmt.setString(5, comp.getLevel());
            pstmt.setTimestamp(6, Timestamp.valueOf(comp.getDeadline()));
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("添加竞赛时数据库出错！");
            return false;
        }
    }

    /**
     * V17.0 新增: 更新一场已有的竞赛
     * (此方法不变) [cite: 178-203]
     */
    public boolean updateCompetition(Competition comp) {
        // (此方法的实现不变) [cite: 178-203]
        String sql = "UPDATE competitions SET title = ?, description = ?, organizer = ?, category = ?, level = ?, deadline = ? " +
                "WHERE competition_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, comp.getTitle());
            pstmt.setString(2, comp.getDescription());
            pstmt.setString(3, comp.getOrganizer());
            pstmt.setString(4, comp.getCategory());
            pstmt.setString(5, comp.getLevel());
            pstmt.setTimestamp(6, Timestamp.valueOf(comp.getDeadline()));
            pstmt.setInt(7, comp.getCompetitionId());
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("更新竞赛时数据库出错！");
            return false;
        }
    }

    /**
     * V17.0 新增: 删除一场竞赛
     * (此方法不变) [cite: 209-228]
     */
    public boolean deleteCompetition(int competitionId) {
        // (此方法的实现不变) [cite: 209-228]
        String sql = "DELETE FROM competitions WHERE competition_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, competitionId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("删除竞赛时数据库出错！(可能存在外键约束)");
            return false;
        }
    }
    // --- V17.0 (Admin) 新增方法 (结束) --- [cite: 228]


    // ↓↓↓↓↓↓ 替换掉 V18.0 的 getRecommendedCompetitions 方法 ↓↓↓↓↓↓
    /**
     * V37.0 升级: 获取推荐的竞赛列表 (加入年级筛选)
     *
     * 1. 匹配专业/偏好 (category)
     * 2. (V37.0) 匹配年级 (level):
     * - 大一/大二: 只看 校级, 省级
     * - 大三/大四: 看所有级别
     *
     * @param user 登录的用户
     * @return 推荐的竞赛列表
     */
    public List<Competition> getRecommendedCompetitions(User user) {
        List<Competition> recommendedList = new ArrayList<>();

        // 1. (不变) 获取专业和偏好
        String major = user.getMajor();
        String preference = user.getPreferences();
        Set<String> criteria = new HashSet<>();
        if (major != null && !major.isEmpty()) criteria.add(major);
        if (preference != null && !preference.isEmpty()) criteria.add(preference);

        // 如果用户没设置专业和偏好，无法推荐
        if (criteria.isEmpty()) return recommendedList;

        // 2. (V37.0 新增) 获取年级和对应级别
        String grade = user.getGrade();
        List<String> levelParams = new ArrayList<>();

        if ("大一".equals(grade) || "大二".equals(grade)) {
            levelParams.add("校级");
            levelParams.add("省级");
        }
        // 如果是 大三, 大四 或其他 (null, 空), levelParams 保持为空，即不筛选级别

        // 3. (V37.0 升级) 构造 SQL
        StringBuilder sql = new StringBuilder("SELECT * FROM competitions WHERE ");

        // 3.1 (不变) 拼接 Category (专业/偏好)
        sql.append("category IN (");
        for (int i = 0; i < criteria.size(); i++) {
            sql.append("?");
            if (i < criteria.size() - 1) sql.append(", ");
        }
        sql.append(")");

        // 3.2 (V37.0 新增) 拼接 Level (年级)
        if (!levelParams.isEmpty()) {
            sql.append(" AND level IN (");
            for (int i = 0; i < levelParams.size(); i++) {
                sql.append("?");
                if (i < levelParams.size() - 1) sql.append(", ");
            }
            sql.append(")");
        }

        sql.append(" ORDER BY deadline DESC");

        // 4. (V37.0 升级) 执行查询
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1; // 参数索引

            // (不变) 设置 Category 参数
            for (String c : criteria) {
                pstmt.setString(paramIndex++, c);
            }

            // (V37.0 新增) 设置 Level 参数
            for (String l : levelParams) {
                pstmt.setString(paramIndex++, l);
            }

            // (不变) 执行
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Competition competition = mapRowToCompetition(rs);
                    recommendedList.add(competition);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查询推荐竞赛(V37.0)时数据库出错！");
        }
        return recommendedList;
    }
    // ↑↑↑↑↑↑ 替换掉 V18.0 的 getRecommendedCompetitions 方法 ↑↑↑↑↑↑

    // --- V20.1 (Crawler Deduplication) 新增方法 (开始) ---
    /**
     * V20.1 新增: 根据竞赛标题查找竞赛
     * (用于爬虫去重)
     * @param title 竞赛标题 (精确匹配)
     * @return 如果找到, 返回 Competition 对象; 否则返回 null
     */
    public Competition findByTitle(String title) {
        String sql = "SELECT * FROM competitions WHERE title = ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, title);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // 如果找到了匹配项, 返回完整的 Competition 对象
                    return mapRowToCompetition(rs); // V20.1: Use helper
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("根据标题查找竞赛时出错！ Title: " + title);
        }
        // 如果没找到或出错, 返回 null
        return null;
    }
    // --- V20.1 (Crawler Deduplication) 新增方法 (结束) ---

    // --- V20.1 新增: 辅助方法 ---
    /**
     * V20.1 新增: 辅助方法，将 ResultSet 的当前行映射到 Competition 对象
     * (提取自 getAllCompetitions 和 findByTitle)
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
    // --- V20.1 新增辅助方法结束 ---
    // --- V38.0 (Similar Competitions) 新增方法 (开始) ---

    /**
     * V38.0 新增: 获取相似竞赛列表
     *
     * 我们的"取巧"方案: "相似" = "同类别"
     *
     * @param category 竞赛类别 (例如 "数学")
     * @param currentCompetitionId 当前正在查看的竞赛ID (用于将其排除在列表外)
     * @return 同类别的其他竞赛列表 (最多5条)
     */
    public List<Competition> getSimilarCompetitions(String category, int currentCompetitionId) {
        List<Competition> similarList = new ArrayList<>();

        // 1. (V38.0) 检查类别是否有效
        if (category == null || category.trim().isEmpty()) {
            return similarList; // 如果没有类别，无法推荐
        }

        // 2. (V38.0) 构造 SQL
        // 查找 (类别相同) 且 (ID不同) 的竞赛，按截止日期降序排列，最多5条
        String sql = "SELECT * FROM competitions " +
                "WHERE category = ? " +
                "AND competition_id != ? " +
                "ORDER BY deadline DESC " +
                "LIMIT 5";

        // 3. (V38.0) 执行查询
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, category);
            pstmt.setInt(2, currentCompetitionId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // 使用 V20.1 的辅助方法来映射对象
                    similarList.add(mapRowToCompetition(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查询相似竞赛(V38.0)时数据库出错！ Category: " + category);
        }

        // 4. (V38.0) 返回结果 (可能为空列表)
        return similarList;
    }

    // --- V38.0 (Similar Competitions) 新增方法 (结束) ---
}