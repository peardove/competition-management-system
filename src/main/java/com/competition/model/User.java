package com.competition.model;

/**
 * 用户模型类 (POJO)
 * <p>
 * V31.0a 升级:
 * 1. 新增 role 字段
 */
public class User {

    private int userId;
    private String username;
    private String password;
    private String studentId;
    private String major;
    private String grade;
    private String preferences;
    private String history;
    private String role; // <-- V31.0a 新增

    public User() {
    }

    // (V31.0a 更新构造函数)
    public User(int userId, String username, String password, String studentId, String major, String grade, String preferences, String history, String role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.studentId = studentId;
        this.major = major;
        this.grade = grade;
        this.preferences = preferences;
        this.history = history;
        this.role = role; // <-- V31.0a 新增
    }

    // --- Getters and Setters ---

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getPreferences() { return preferences; }
    public void setPreferences(String preferences) { this.preferences = preferences; }
    public String getHistory() { return history; }
    public void setHistory(String history) { this.history = history; }

    // --- V31.0a 新增 Getter/Setter ---
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }


    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' + // V31.0a
                '}';
    }
}