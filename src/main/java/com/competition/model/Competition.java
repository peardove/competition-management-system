package com.competition.model;

import java.time.LocalDateTime;

/**
 * 竞赛模型类 (POJO)
 * <p>
 * 对应数据库中的 `competitions` 表。
 */
public class Competition {

    private int competitionId;
    private String title;
    private String description;
    private String organizer;
    private String category;
    private String level;
    private LocalDateTime deadline; // 对应数据库的 DATETIME 类型

    // 空构造函数
    public Competition() {
    }

    // --- 下面是所有字段的 Getter 和 Setter 方法 ---
    // 你会发现，我们又严格遵守了“宪法”里的字段名

    public int getCompetitionId() {
        return competitionId;
    }

    public void setCompetitionId(int competitionId) {
        this.competitionId = competitionId;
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

    public String getOrganizer() {
        return organizer;
    }

    public void setOrganizer(String organizer) {
        this.organizer = organizer;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    // 一个 toString 方法，方便我们打印调试
    @Override
    public String toString() {
        return "Competition{" +
                "competitionId=" + competitionId +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                '}';
    }
}