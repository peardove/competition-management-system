package com.competition.controller;

// 测试用注释: 由 Cursor AI 自动添加，用于验证编辑是否生效

import com.competition.db.ScheduleDAO;
import com.competition.model.Competition;
import com.competition.model.Schedule;
import com.competition.model.User;
import com.competition.view.AddScheduleView;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType; // <-- V46.0 新增
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;     // <-- V46.0 新增
import java.util.Optional; // <-- V46.0 新增
import java.util.stream.Collectors; // <-- V46.0 新增 (用于构建提示信息)


/**
 * V46.0 升级: 日程表单 控制器 (Controller) (冲突检测版)
 * <p>
 * 升级:
 * 1. (V46.0) 在 handleSaveSchedule 中添加冲突检测逻辑。
 */
public class AddScheduleController {

    private final AddScheduleView scheduleFormView;
    private final ScheduleDAO scheduleDAO;
    private final User currentUser;
    private final Stage stage;
    private final Schedule scheduleToEdit;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter CONFLICT_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm"); // V46.0: 用于冲突提示

    /**
     * V21.1 构造函数 (不变)
     */
    public AddScheduleController(Stage stage, AddScheduleView scheduleFormView, ScheduleDAO scheduleDAO, User currentUser, Schedule scheduleToEdit) {
        this.stage = stage;
        this.scheduleFormView = scheduleFormView;
        this.scheduleDAO = scheduleDAO;
        this.currentUser = currentUser;
        this.scheduleToEdit = scheduleToEdit;
        this.scheduleFormView.getSaveButton().setOnAction(event -> handleSaveSchedule());
    }

    // ↓↓↓↓↓↓ V46.0 升级: 替换 handleSaveSchedule 方法 ↓↓↓↓↓↓
    /**
     * V46.0 升级: 处理保存 (添加或更新) 日程按钮点击事件 (加入冲突检测)
     */
    private void handleSaveSchedule() {
        Label messageLabel = scheduleFormView.getMessageLabel();
        messageLabel.setText(""); // 清空旧消息

        // 1. 获取用户输入 (不变)
        String eventName = scheduleFormView.getEventNameField().getText();
        LocalDate selectedDate = scheduleFormView.getDatePicker().getValue();
        String timeString = scheduleFormView.getTimeField().getText();
        Competition selectedCompetition = scheduleFormView.getCompetitionComboBox().getValue();

        // 2. 输入验证 (不变)
        if (eventName.isEmpty()) { messageLabel.setStyle("-fx-text-fill: red;"); messageLabel.setText("事件名称不能为空!"); return; }
        if (selectedDate == null) { messageLabel.setStyle("-fx-text-fill: red;"); messageLabel.setText("请选择日期!"); return; }
        if (timeString.isEmpty()) { messageLabel.setStyle("-fx-text-fill: red;"); messageLabel.setText("请输入时间 (格式 HH:mm)!"); return; }

        // 3. 尝试解析时间 (不变)
        LocalDateTime eventDateTime;
        try {
            LocalTime selectedTime = LocalTime.parse(timeString, TIME_FORMATTER);
            eventDateTime = LocalDateTime.of(selectedDate, selectedTime);
        } catch (DateTimeParseException e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("时间格式错误! 请输入 HH:mm (例如 09:30 或 18:00)");
            return;
        }

        // --- 4. V46.0 新增: 冲突检测 ---
        boolean isEditMode = (scheduleToEdit != null);
        Integer scheduleIdToExclude = isEditMode ? scheduleToEdit.getScheduleId() : null;

        // 调用 DAO 查找冲突
        List<Schedule> conflicts = scheduleDAO.findConflictingSchedules(
                currentUser.getUserId(),
                eventDateTime,
                scheduleIdToExclude
        );

        // 如果找到冲突
        if (!conflicts.isEmpty()) {
            // 构建提示信息
            String conflictDetails = conflicts.stream()
                    .map(s -> " - " + s.getEventName() + " (" + s.getEventTime().format(CONFLICT_TIME_FORMATTER) + ")")
                    .collect(Collectors.joining("\n"));

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("日程冲突提醒");
            alert.setHeaderText("您选择的时间点附近 (前后1小时内) 已有其他安排：");
            alert.setContentText(conflictDetails + "\n\n您确定要继续保存吗？");
            alert.initOwner(stage);

            // 显示确认对话框并获取结果
            Optional<ButtonType> result = alert.showAndWait();

            // 如果用户点击了 "取消" (或关闭了对话框)，则停止保存
            if (result.isEmpty() || result.get() != ButtonType.OK) {
                return; // 中断执行
            }
            // 如果用户点击了 "确定"，则继续执行下面的保存逻辑
        }
        // --- V46.0 冲突检测结束 ---


        // 5. (不变) 创建或更新 Schedule 对象
        Schedule scheduleToSave;
        if (isEditMode) {
            scheduleToSave = scheduleToEdit;
        } else {
            scheduleToSave = new Schedule();
            scheduleToSave.setUserId(currentUser.getUserId());
        }
        scheduleToSave.setEventName(eventName);
        scheduleToSave.setEventTime(eventDateTime);
        if (selectedCompetition != null) {
            scheduleToSave.setRelatedCompetitionId(selectedCompetition.getCompetitionId());
        } else {
            scheduleToSave.setRelatedCompetitionId(null);
        }

        // 6. (不变) 调用 DAO 添加或更新日程 (在新线程中)
        new Thread(() -> {
            boolean successResult;
            if (isEditMode) {
                successResult = scheduleDAO.updateSchedule(scheduleToSave);
            } else {
                successResult = scheduleDAO.addSchedule(scheduleToSave);
            }
            final boolean finalSuccess = successResult;
            Platform.runLater(() -> {
                if (finalSuccess) {
                    String action = isEditMode ? "更新" : "添加";
                    showAlert(Alert.AlertType.INFORMATION, action + "成功",   "日程 '" + eventName + "' 已成功" + action + "！");
                    stage.close();
                } else {
                    String action = isEditMode ? "更新" : "添加";
                    messageLabel.setStyle("-fx-text-fill: red;");
                    messageLabel.setText(action + "失败！请检查数据库或联系管理员。");
                }
            });
        }).start();
    }
    // ↑↑↑↑↑↑ V46.0 升级: 替换 handleSaveSchedule 方法 ↑↑↑↑↑↑

    /**
     * 显示弹窗的辅助方法 (不变)
     */
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        // ... (方法体不变) ...
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(stage);
        alert.showAndWait();
    }
}