package com.competition.db;

import com.competition.model.Schedule;

import java.sql.*;
import java.time.LocalDateTime; // <-- V46.0 新增
import java.util.ArrayList;
import java.util.List;

/**
 * V46.0 升级: 日程数据访问对象 (DAO) (冲突检测版)
 * <p>
 * 升级:
 * 1. (V46.0) 新增 findConflictingSchedules 方法
 */
public class ScheduleDAO {

    /**
     * 功能 1: 查询某个用户的所有日程 (不变)
     */
    public List<Schedule> getSchedulesByUserId(int userId) {
        // ... (方法体不变) ...
        List<Schedule> scheduleList = new ArrayList<>();
        String sql = "SELECT s.*, c.title as relatedCompetitionName FROM schedules s " +
                "LEFT JOIN competitions c ON s.related_competition_id = c.competition_id " +
                "WHERE s.user_id = ? " +
                "ORDER BY s.event_time ASC";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Schedule schedule = mapResultSetToSchedule(rs);
                    scheduleList.add(schedule);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("数据库查询用户日程时出错！");
        }
        return scheduleList;
    }

    /**
     * 功能 2: 添加一条新的日程记录 (不变)
     */
    public boolean addSchedule(Schedule schedule) {
        // ... (方法体不变) ...
        String sql = "INSERT INTO schedules (user_id, event_name, event_time, related_competition_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, schedule.getUserId());
            pstmt.setString(2, schedule.getEventName());
            pstmt.setTimestamp(3, Timestamp.valueOf(schedule.getEventTime()));
            if (schedule.getRelatedCompetitionId() != null) {
                pstmt.setInt(4, schedule.getRelatedCompetitionId());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("添加日程记录失败！");
            return false;
        }
    }

    /**
     * 辅助方法: 将 ResultSet 的一行数据映射到一个 Schedule 对象 (不变)
     */
    private Schedule mapResultSetToSchedule(ResultSet rs) throws SQLException {
        // ... (方法体不变) ...
        Schedule schedule = new Schedule();
        schedule.setScheduleId(rs.getInt("schedule_id"));
        schedule.setUserId(rs.getInt("user_id"));
        schedule.setEventName(rs.getString("event_name"));
        Timestamp eventTs = rs.getTimestamp("event_time");
        if (eventTs != null) {
            schedule.setEventTime(eventTs.toLocalDateTime());
        }
        Integer relatedCompId = (Integer) rs.getObject("related_competition_id");
        schedule.setRelatedCompetitionId(relatedCompId);
        schedule.setRelatedCompetitionName(rs.getString("relatedCompetitionName"));
        return schedule;
    }

    /**
     * V21.1 新增: 更新一条已有的日程记录 (不变)
     */
    public boolean updateSchedule(Schedule schedule) {
        // ... (方法体不变) ...
        String sql = "UPDATE schedules SET event_name = ?, event_time = ?, related_competition_id = ? " +
                "WHERE schedule_id = ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, schedule.getEventName());
            pstmt.setTimestamp(2, Timestamp.valueOf(schedule.getEventTime()));

            if (schedule.getRelatedCompetitionId() != null) {
                pstmt.setInt(3, schedule.getRelatedCompetitionId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            pstmt.setInt(4, schedule.getScheduleId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("更新日程记录时数据库出错！ Schedule ID: " + schedule.getScheduleId());
            return false;
        }
    }

    /**
     * V21.1 新增: 删除一条日程记录 (不变)
     */
    public boolean deleteSchedule(int scheduleId) {
        // ... (方法体不变) ...
        String sql = "DELETE FROM schedules WHERE schedule_id = ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, scheduleId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("删除日程记录时数据库出错！ Schedule ID: " + scheduleId);
            return false;
        }
    }

    // --- V46.0 (冲突检测) 新增方法 (开始) ---

    /**
     * V46.0 新增: 查找指定时间点附近可能冲突的日程
     * (查找指定用户在 eventTime 前后 1 小时内的其他日程)
     *
     * @param userId               用户 ID
     * @param eventTime            要检查的时间点
     * @param scheduleIdToExclude  (用于编辑模式) 要排除的当前日程 ID，如果是添加模式则传入 null
     * @return 冲突的 Schedule 列表 (可能为空)
     */
    public List<Schedule> findConflictingSchedules(int userId, LocalDateTime eventTime, Integer scheduleIdToExclude) {
        List<Schedule> conflicts = new ArrayList<>();

        // 计算时间窗口：eventTime 的前一小时 和 后一小时
        LocalDateTime startTime = eventTime.minusHours(1);
        LocalDateTime endTime = eventTime.plusHours(1);

        // SQL: 查询 user_id 匹配，且 event_time 在时间窗口内，且 schedule_id 不是要排除的那个
        String baseSql = "SELECT s.*, c.title as relatedCompetitionName FROM schedules s " +
                "LEFT JOIN competitions c ON s.related_competition_id = c.competition_id " +
                "WHERE s.user_id = ? " +
                "AND s.event_time > ? " + // 大于开始时间 (不含边界)
                "AND s.event_time < ? ";  // 小于结束时间 (不含边界)

        // 如果是编辑模式，添加排除条件
        String finalSql = baseSql;
        if (scheduleIdToExclude != null) {
            finalSql += "AND s.schedule_id != ? ";
        }
        finalSql += "ORDER BY s.event_time ASC";


        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(finalSql)) {

            pstmt.setInt(1, userId);
            pstmt.setTimestamp(2, Timestamp.valueOf(startTime));
            pstmt.setTimestamp(3, Timestamp.valueOf(endTime));
            if (scheduleIdToExclude != null) {
                pstmt.setInt(4, scheduleIdToExclude); // 设置排除 ID
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // 使用已有的辅助方法映射
                    conflicts.add(mapResultSetToSchedule(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("查找冲突日程(V46.0)时出错！ UserID: " + userId + ", Time: " + eventTime);
        }
        return conflicts;
    }
    // --- V46.0 (冲突检测) 新增方法 (结束) ---
}