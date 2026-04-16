package com.competition.view;

import com.competition.model.Competition;
import com.competition.model.Schedule; // <-- V21.1 新增
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.time.LocalDate;
import java.time.LocalDateTime; // <-- V21.1 新增 (用于 populateForm)
import java.time.LocalTime;    // <-- V21.1 新增 (用于 populateForm)
import java.time.format.DateTimeFormatter; // <-- V21.1 新增 (用于 populateForm)
import java.util.ArrayList;
import java.util.List;

/**
 * V21.1 升级: 日程表单 视图 (View) (添加/编辑版)
 * <p>
 * 升级:
 * 1. (V21.1) 构造函数支持传入 scheduleToEdit (null 表示添加模式)。
 * 2. (V21.1) 添加 populateForm 方法用于编辑模式下填充表单。
 * 3. (V21.1) 根据模式动态设置标题和按钮文本。
 */
public class AddScheduleView { // V21.1: 名字可以考虑改成 ScheduleFormView

    private final GridPane gridPane;
    private final TextField eventNameField;
    private final DatePicker datePicker;
    private final TextField timeField;
    private final ComboBox<Competition> competitionComboBox;
    private final Button saveButton; // V21.1: 重命名 addButton
    private final Label messageLabel;

    // V21.1 新增: 用于 populateForm
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * V21.1 升级: 构造函数
     * @param availableCompetitions (不变) 用于填充下拉框
     * @param scheduleToEdit        (V21.1 新增) 如果是编辑模式, 传入要编辑的 Schedule; 添加模式则为 null.
     */
    public AddScheduleView(List<Competition> availableCompetitions, Schedule scheduleToEdit) {
        boolean isEditMode = (scheduleToEdit != null); // V21.1: 判断模式

        gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(25, 25, 25, 25));

        // V21.1: 动态设置标题
        Text sceneTitle = new Text(isEditMode ? "编辑日程" : "添加新日程");
        sceneTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
        gridPane.add(sceneTitle, 0, 0, 2, 1);

        // --- 事件名称 (不变) --- [cite: 46-50]
        Label eventNameLabel = new Label("事件名称:");
        gridPane.add(eventNameLabel, 0, 1);
        eventNameField = new TextField();
        eventNameField.setPromptText("例如：蓝桥杯报名截止");
        gridPane.add(eventNameField, 1, 1);

        // --- 日期选择 (不变) --- [cite: 52-56]
        Label dateLabel = new Label("日 期:");
        gridPane.add(dateLabel, 0, 2);
        datePicker = new DatePicker();
        // datePicker.setValue(LocalDate.now()); // V21.1: 不再设置默认值，由 populateForm 或 Controller 处理
        gridPane.add(datePicker, 1, 2);

        // --- 时间输入 (不变) --- [cite: 58-62]
        Label timeLabel = new Label("时间 (HH:mm):");
        gridPane.add(timeLabel, 0, 3);
        timeField = new TextField();
        timeField.setPromptText("例如：18:00");
        gridPane.add(timeField, 1, 3);

        // --- 关联竞赛 (可选) (不变) --- [cite: 64-83]
        Label competitionLabel = new Label("关联竞赛:");
        gridPane.add(competitionLabel, 0, 4);
        List<Competition> compsWithNone = new ArrayList<>();
        compsWithNone.add(null);
        compsWithNone.addAll(availableCompetitions);
        competitionComboBox = new ComboBox<>(FXCollections.observableArrayList(compsWithNone));
        competitionComboBox.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Competition c) { return c == null ? "-- 无 --" : c.getTitle(); }
            @Override public Competition fromString(String s) { return null; }
        });
        competitionComboBox.setMaxWidth(Double.MAX_VALUE);
        gridPane.add(competitionComboBox, 1, 4);

        // --- 保存按钮 (V21.1: 动态文本) ---
        saveButton = new Button(isEditMode ? "确认更新" : "确认添加"); // V21.1: 重命名并设置文本
        gridPane.add(saveButton, 1, 5);

        // --- 提示信息 (不变) --- [cite: 89-92]
        messageLabel = new Label();
        messageLabel.setWrapText(true);
        gridPane.add(messageLabel, 1, 6);

        // --- V21.1 新增: 如果是编辑模式，填充表单 ---
        if (isEditMode) {
            populateForm(scheduleToEdit);
        } else {
            // 添加模式下，给日期选择器一个默认值
            datePicker.setValue(LocalDate.now());
        }
    }

    /**
     * V21.1 新增: (编辑模式下) 辅助方法：用 Schedule 数据填充表单
     */
    private void populateForm(Schedule schedule) {
        eventNameField.setText(schedule.getEventName());
        if (schedule.getEventTime() != null) {
            datePicker.setValue(schedule.getEventTime().toLocalDate());
            timeField.setText(schedule.getEventTime().format(timeFormatter));
        } else {
            datePicker.setValue(LocalDate.now()); // 如果没时间，默认今天
        }

        // 查找并选中关联的竞赛
        Competition relatedComp = null;
        if (schedule.getRelatedCompetitionId() != null) {
            for (Competition c : competitionComboBox.getItems()) {
                // 注意比较 ID (要处理 c 可能为 null 的情况)
                if (c != null && schedule.getRelatedCompetitionId().equals(c.getCompetitionId())) {
                    relatedComp = c;
                    break;
                }
            }
        }
        competitionComboBox.setValue(relatedComp); // 设置选中项 (如果没找到就是 null，显示 "-- 无 --")
    }


    /**
     * 返回根布局 (不变)
     */
    public GridPane getRoot() {
        return gridPane;
    }

    // --- Getters for Controller (V21.1 升级: addButton -> saveButton) ---

    public TextField getEventNameField() { return eventNameField; }
    public DatePicker getDatePicker() { return datePicker; }
    public TextField getTimeField() { return timeField; }
    public ComboBox<Competition> getCompetitionComboBox() { return competitionComboBox; }
    public Button getSaveButton() { return saveButton; } // V21.1: 重命名 getter
    public Label getMessageLabel() { return messageLabel; }
}