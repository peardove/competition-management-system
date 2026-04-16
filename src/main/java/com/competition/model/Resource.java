package com.competition.model;

import java.time.LocalDateTime;

/**
 * 资源模型类 (POJO)
 * <p>
 * V28.0 升级:
 * 1. 新增 isFavorited 字段 (非数据库字段，用于UI显示)
 */
public class Resource {

    private int resourceId;
    private String title;
    private String description;
    private String filePath;
    private int uploaderId;
    private LocalDateTime uploadAt;

    private String uploaderName;

    private double ratingAvg;
    private int ratingCount;

    // --- V28.0 新增字段 ---
    // (注意：这个字段不是从 resources 表直接读取的,
    // 而是 DAO 通过 LEFT JOIN 动态计算出来的)
    private boolean isFavorited;

    // 空构造函数
    public Resource() {
    }

    // --- Getters and Setters ---

    public int getResourceId() {
        return resourceId;
    }

    public void setResourceId(int resourceId) {
        this.resourceId = resourceId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public int getUploaderId() {
        return uploaderId;
    }

    public void setUploaderId(int uploaderId) {
        this.uploaderId = uploaderId;
    }

    public LocalDateTime getUploadAt() {
        return uploadAt;
    }

    public void setUploadAt(LocalDateTime uploadAt) {
        this.uploadAt = uploadAt;
    }

    public String getUploaderName() {
        return uploaderName;
    }

    public void setUploaderName(String uploaderName) {
        this.uploaderName = uploaderName;
    }

    public double getRatingAvg() {
        return ratingAvg;
    }

    public void setRatingAvg(double ratingAvg) {
        this.ratingAvg = ratingAvg;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(int ratingCount) {
        this.ratingCount = ratingCount;
    }

    // --- V28.0 新增 Getter/Setter ---

    public boolean isFavorited() {
        return isFavorited;
    }

    public void setFavorited(boolean favorited) {
        isFavorited = favorited;
    }

    // (toString 方法可以不用更新)
}