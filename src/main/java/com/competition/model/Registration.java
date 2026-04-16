package com.competition.model;

import java.time.LocalDateTime;

/**
 * 报名记录模型类 (POJO)
 * (V31.0c 新增 - 补全 V16.0 缺失的模型)
 * <p>
 * 对应数据库中的 `registrations` 表。
 */
public class Registration {

    private int registrationId;
    private int userId;
    private int competitionId;
    private String status;         // 例如 "审核中", "已通过", "未通过"
    private String materialsPath;  // 报名材料的文件存储路径
    private LocalDateTime submittedAt; // 报名提交时间

    // 空构造函数
    public Registration() {
    }

    // --- Getters and Setters ---

    public int getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(int registrationId) {
        this.registrationId = registrationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getCompetitionId() {
        return competitionId;
    }

    public void setCompetitionId(int competitionId) {
        this.competitionId = competitionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMaterialsPath() {
        return materialsPath;
    }

    public void setMaterialsPath(String materialsPath) {
        this.materialsPath = materialsPath;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    // (toString 方法可选)
    @Override
    public String toString() {
        return "Registration{" +
                "registrationId=" + registrationId +
                ", userId=" + userId +
                ", competitionId=" + competitionId +
                ", status='" + status + '\'' +
                '}';
    }
}