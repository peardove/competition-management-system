package com.competition.model;

/**
 * 团队模型类 (POJO)
 * <p>
 * 对应数据库中的 `teams` 表。
 */
public class Team {

    private int teamId;
    private String teamName;
    private int competitionId;
    private int leaderId;
    private String description;
    private boolean isFull;

    // (为了方便显示，我们额外加两个字段，用来装查询到的队长和竞赛名字)
    private String leaderName;
    private String submissionPath; // <-- V23.0 新增
    private String competitionName;

    // 空构造函数
    public Team() {
    }

    // --- 下面是所有字段的 Getter 和 Setter 方法 ---

    public int getTeamId() {
        return teamId;
    }

    public void setTeamId(int teamId) {
        this.teamId = teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public int getCompetitionId() {
        return competitionId;
    }

    public void setCompetitionId(int competitionId) {
        this.competitionId = competitionId;
    }

    public int getLeaderId() {
        return leaderId;
    }

    public void setLeaderId(int leaderId) {
        this.leaderId = leaderId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isFull() {
        return isFull;
    }

    public void setFull(boolean full) {
        isFull = full;
    }

    // --- 额外字段的 Getter/Setter ---

    public String getLeaderName() {
        return leaderName;
    }

    public void setLeaderName(String leaderName) {
        this.leaderName = leaderName;
    }

    public String getCompetitionName() {
        return competitionName;
    }

    public void setCompetitionName(String competitionName) {
        this.competitionName = competitionName;
    }


    // toString 方法，方便调试
    @Override
    public String toString() {
        return "Team{" +
                "teamId=" + teamId +
                ", teamName='" + teamName + '\'' +
                ", competitionId=" + competitionId +
                ", leaderId=" + leaderId +
                '}';
    }
    // --- V23.0 新增 Getter 和 Setter ---
    public String getSubmissionPath() {
        return submissionPath;
    }

    public void setSubmissionPath(String submissionPath) {
        this.submissionPath = submissionPath;
    }
    // --- V23.0 新增结束 ---
}