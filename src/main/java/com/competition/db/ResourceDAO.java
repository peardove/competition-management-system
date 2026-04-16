package com.competition.db;

import com.competition.model.Resource;
import com.competition.model.ResourceComment;
import com.competition.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 资源模块的数据访问对象 (DAO) - V48.0 (我的收藏版)
 * <p>
 * V48.0 升级:
 * 1. (V48.0) 新增 getFavoriteResources(int userId) 方法
 */
public class ResourceDAO {

    /**
     * (V28.0 升级版 - 不变)
     */
    public List<Resource> getAllResources(String searchTerm, int currentUserId) {
        // ... (方法体不变) ...
        List<Resource> resources = new ArrayList<>();
        String sql = "SELECT r.*, u.username, r.rating_avg, r.rating_count, " +
                " (rf.user_id IS NOT NULL) AS is_favorited " +
                " FROM resources r " +
                " JOIN users u ON r.uploader_id = u.user_id " +
                " LEFT JOIN resource_favorites rf ON r.resource_id = rf.resource_id AND rf.user_id = ? ";

        List<Object> params = new ArrayList<>();
        params.add(currentUserId);

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            sql += "WHERE (r.title LIKE ? OR r.description LIKE ? OR u.username LIKE ?) ";
            String likeTerm = "%" + searchTerm.trim() + "%";
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
        }
        sql += "ORDER BY r.rating_avg DESC, r.rating_count DESC, r.upload_at DESC";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            for (Object param : params) {
                pstmt.setObject(paramIndex++, param);
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Resource resource = mapResultSetToResource(rs);
                resources.add(resource);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resources;
    }

    /**
     * (V25.1 修正版 - 不变)
     */
    public boolean addResource(Resource resource) {
        // ... (方法体不变) ...
        String sql = "INSERT INTO resources (title, description, file_path, uploader_id, upload_at) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, resource.getTitle());
            pstmt.setString(2, resource.getDescription());
            pstmt.setString(3, resource.getFilePath());
            pstmt.setInt(4, resource.getUploaderId());
            if (resource.getUploadAt() != null) {
                pstmt.setTimestamp(5, Timestamp.valueOf(resource.getUploadAt()));
            } else {
                pstmt.setTimestamp(5, Timestamp.valueOf(java.time.LocalDateTime.now()));
            }
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * V24.0 方法 (不变)
     */
    public List<ResourceComment> getCommentsByResourceId(int resourceId) {
        // ... (方法体不变) ...
        List<ResourceComment> comments = new ArrayList<>();
        String sql = "SELECT rc.*, u.username FROM resource_comments rc " +
                "JOIN users u ON rc.user_id = u.user_id " +
                "WHERE rc.resource_id = ? " +
                "ORDER BY rc.created_at DESC";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, resourceId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ResourceComment comment = new ResourceComment();
                comment.setCommentId(rs.getInt("comment_id"));
                comment.setResourceId(rs.getInt("resource_id"));
                comment.setUserId(rs.getInt("user_id"));
                comment.setRating((Integer) rs.getObject("rating"));
                comment.setCommentText(rs.getString("comment_text"));
                comment.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                comment.setUsername(rs.getString("username"));
                comments.add(comment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return comments;
    }

    /**
     * V24.0 方法 (不变)
     */
    public boolean addCommentAndRating(int resourceId, int userId, Integer rating, String commentText) {
        // ... (方法体不变) ...
        Connection conn = null;
        try {
            conn = DatabaseConnector.getConnection();
            conn.setAutoCommit(false);
            String sqlInsert = "INSERT INTO resource_comments (resource_id, user_id, rating, comment_text, created_at) " +
                    "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement pstmtInsert = conn.prepareStatement(sqlInsert)) {
                pstmtInsert.setInt(1, resourceId);
                pstmtInsert.setInt(2, userId);
                if (rating != null) {
                    pstmtInsert.setInt(3, rating);
                } else {
                    pstmtInsert.setNull(3, Types.INTEGER);
                }
                pstmtInsert.setString(4, commentText);
                pstmtInsert.setTimestamp(5, Timestamp.valueOf(java.time.LocalDateTime.now()));
                pstmtInsert.executeUpdate();
            }
            String sqlUpdate = "UPDATE resources r SET " +
                    "r.rating_avg = (SELECT AVG(rc.rating) FROM resource_comments rc WHERE rc.resource_id = r.resource_id AND rc.rating IS NOT NULL), " +
                    "r.rating_count = (SELECT COUNT(rc.rating) FROM resource_comments rc WHERE rc.resource_id = r.resource_id AND rc.rating IS NOT NULL) " +
                    "WHERE r.resource_id = ?";
            try (PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdate)) {
                pstmtUpdate.setInt(1, resourceId);
                pstmtUpdate.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    /**
     * V28.0 新增方法 (不变)
     */
    public boolean addFavorite(int userId, int resourceId) {
        // ... (方法体不变) ...
        String sql = "INSERT INTO resource_favorites (user_id, resource_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, resourceId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            if (!e.getSQLState().equals("23000")) {
                e.printStackTrace();
            }
            return false;
        }
    }

    /**
     * V28.0 新增方法 (不变)
     */
    public boolean removeFavorite(int userId, int resourceId) {
        // ... (方法体不变) ...
        String sql = "DELETE FROM resource_favorites WHERE user_id = ? AND resource_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, resourceId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * V29.0 新增方法 (不变)
     */
    public boolean updateResourceMetadata(Resource resource) {
        // ... (方法体不变) ...
        String sql = "UPDATE resources SET title = ?, description = ? WHERE resource_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, resource.getTitle());
            pstmt.setString(2, resource.getDescription());
            pstmt.setInt(3, resource.getResourceId());
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * V29.0 新增方法 (不变)
     */
    public boolean deleteResource(int resourceId) {
        // ... (方法体不变) ...
        String sql = "DELETE FROM resources WHERE resource_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, resourceId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- V48.0 (我的收藏) 新增方法 (开始) ---

    /**
     * V48.0 新增: 获取指定用户收藏的所有资源
     * @param userId 用户 ID
     * @return 该用户收藏的资源列表 (Resource 对象)
     */
    public List<Resource> getFavoriteResources(int userId) {
        List<Resource> favorites = new ArrayList<>();
        // SQL: 通过 resource_favorites 表连接 resources 和 users 表
        // 同时查询评分信息 (因为 mapResultSetToResource 需要)
        String sql = "SELECT r.*, u.username, r.rating_avg, r.rating_count " +
                "FROM resources r " +
                "JOIN resource_favorites rf ON r.resource_id = rf.resource_id " +
                "JOIN users u ON r.uploader_id = u.user_id " + // 获取上传者用户名
                "WHERE rf.user_id = ? " +
                "ORDER BY r.upload_at DESC"; // 按上传时间排序

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                // 使用现有的 map 方法，注意 is_favorited 在这里肯定是 true，但 map 方法不依赖它
                Resource resource = mapResultSetToResource(rs);
                // (V48.0 确保) 手动将收藏状态设为 true
                resource.setFavorited(true);
                favorites.add(resource);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查询用户收藏列表(V48.0)时出错！ UserID: " + userId);
        }
        return favorites;
    }
    // --- V48.0 (我的收藏) 新增方法 (结束) ---


    /**
     * V28.0 升级 - 辅助方法 (不变)
     */
    private Resource mapResultSetToResource(ResultSet rs) throws SQLException {
        // ... (方法体不变) ...
        Resource resource = new Resource();
        resource.setResourceId(rs.getInt("resource_id"));
        resource.setTitle(rs.getString("title"));
        resource.setDescription(rs.getString("description"));
        resource.setFilePath(rs.getString("file_path"));
        resource.setUploaderId(rs.getInt("uploader_id"));
        Timestamp uploadTs = rs.getTimestamp("upload_at");
        if (uploadTs != null) {
            resource.setUploadAt(uploadTs.toLocalDateTime());
        }
        resource.setUploaderName(rs.getString("username"));
        resource.setRatingAvg(rs.getDouble("rating_avg"));
        resource.setRatingCount(rs.getInt("rating_count"));
        if (hasColumn(rs, "is_favorited")) {
            resource.setFavorited(rs.getBoolean("is_favorited"));
        }
        return resource;
    }

    /**
     * V28.0 新增 - 辅助方法 (不变)
     */
    private boolean hasColumn(ResultSet rs, String columnName) throws SQLException {
        // ... (方法体不变) ...
        ResultSetMetaData rsmd = rs.getMetaData();
        int columns = rsmd.getColumnCount();
        for (int x = 1; x <= columns; x++) {
            if (columnName.equals(rsmd.getColumnName(x))) {
                return true;
            }
        }
        return false;
    }
}