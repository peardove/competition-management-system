package com.competition.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit; // <-- V45.0 新增
import java.time.Duration;         // <-- V45.0 新增

/**
 * 日程模型类 (POJO) - V45.0 (倒计时版)
 * <p>
 * 升级:
 * 1. (V45.0) 新增 getTimeRemainingString() getter 方法
 */
public class Schedule {

    private int scheduleId;
    private int userId;
    private String eventName;
    private LocalDateTime eventTime;
    private Integer relatedCompetitionId;
    private String relatedCompetitionName;

    public Schedule() {
    }

    // --- Getter 和 Setter (不变) ---

    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public LocalDateTime getEventTime() {
        return eventTime;
    }

    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }

    public Integer getRelatedCompetitionId() {
        return relatedCompetitionId;
    }

    public void setRelatedCompetitionId(Integer relatedCompetitionId) {
        this.relatedCompetitionId = relatedCompetitionId;
    }

    public String getRelatedCompetitionName() {
        return relatedCompetitionName;
    }

    public void setRelatedCompetitionName(String relatedCompetitionName) {
        this.relatedCompetitionName = relatedCompetitionName;
    }

    // --- V45.0 新增: 计算剩余时间的 Getter ---

    /**
     * V45.0 新增: 计算并返回距离事件时间的剩余时间字符串
     * @return 例如 "3天后", "明天", "今天", "已过期", 或 "" (如果时间为空)
     */
    public String getTimeRemainingString() {
        if (eventTime == null) {
            return ""; // 如果没有设置时间，返回空
        }

        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(now, eventTime);
        long daysRemaining = duration.toDays();

        if (duration.isNegative()) {
            // 事件已经过去
            return "已过期";
        } else if (daysRemaining == 0) {
            // 今天发生
            long hoursRemaining = duration.toHours();
            if (hoursRemaining == 0) {
                long minutesRemaining = duration.toMinutes();
                if (minutesRemaining < 60) {
                    return minutesRemaining + "分钟后";
                }
            }
            return hoursRemaining + "小时后"; // 显示剩余小时
            // return "今天";
        } else if (daysRemaining == 1 && eventTime.toLocalDate().equals(now.toLocalDate().plusDays(1))) {
            // 明天发生 (更精确的判断)
            return "明天";
        } else if (daysRemaining <= 7) {
            // 7天内发生
            return daysRemaining + "天后";
        } else {
            // 超过7天
            // return daysRemaining + "天后"; // 或者不显示？按需求定
            return ""; // 超过7天暂时不显示倒计时
        }
    }
    // --- V45.0 新增 Getter 结束 ---


    @Override
    public String toString() {
        // ... (toString 不变) ...
        return "Schedule{" +
                "scheduleId=" + scheduleId +
                ", userId=" + userId +
                ", eventName='" + eventName + '\'' +
                ", eventTime=" + eventTime +
                '}';
    }
}