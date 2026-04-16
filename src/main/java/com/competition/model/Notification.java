package com.competition.model;

import java.time.LocalDateTime;

/**
 * (V35.0 新增)
 * 通知模型类 (POJO)
 * <p>
 * 对应数据库中的 `notifications` 表。
 */
public class Notification {

    private int notificationId;
    private int userId;
    private String message;
    private String notificationType;
    private Integer relatedId; // 使用 Integer 允许 null
    private boolean isRead;
    private LocalDateTime createdAt;

    // 空构造函数
    public Notification() {
    }

    // --- Getters and Setters ---

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public Integer getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(Integer relatedId) {
        this.relatedId = relatedId;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "notificationId=" + notificationId +
                ", userId=" + userId +
                ", message='" + message + '\'' +
                ", isRead=" + isRead +
                '}';
    }
}