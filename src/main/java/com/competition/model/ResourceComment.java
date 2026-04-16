package com.competition.model;

import java.time.LocalDateTime;

/**
 * 资源评论模型类 (POJO) (V24.0 新增)
 * <p>
 * 对应数据库中的 `resource_comments` 表。
 */
public class ResourceComment {

    private int commentId;
    private int resourceId;
    private int userId;
    private Integer rating; // 使用 Integer 而不是 int，允许为 null
    private String commentText;
    private LocalDateTime createdAt;

    // 额外字段 (用于 JOIN 查询显示用户名)
    private String username;

    // --- Getters and Setters ---

    public int getCommentId() {
        return commentId;
    }

    public void setCommentId(int commentId) {
        this.commentId = commentId;
    }

    public int getResourceId() {
        return resourceId;
    }

    public void setResourceId(int resourceId) {
        this.resourceId = resourceId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getCommentText() {
        return commentText;
    }

    public void setCommentText(String commentText) {
        this.commentText = commentText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}