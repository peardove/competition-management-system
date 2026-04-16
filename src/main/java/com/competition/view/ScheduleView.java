package com.competition.view;

import com.competition.model.Schedule;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Callback;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * V45.0 升级: 我的日程界面的视图 (倒计时提醒版)
 * <p>
 * 升级:
 * 1. (V45.0) 新增 "剩余时间" 列。
 */
public class ScheduleView {

    private final VBox root;
    private final TableView<Schedule> scheduleTable;
    private final ObservableList<Schedule> scheduleData;
    private final FilteredList<Schedule> filteredData;
    private final Button addScheduleButton;
    private final DatePicker datePicker;
    private final Button showAllButton;

    /**
     * V44.0 构造函数 (V45.0 修改内部实现)
     */
    public ScheduleView(List<Schedule> schedules,
                        Supplier<Void> addHandler,
                        Consumer<Schedule> editHandler,
                        Consumer<Schedule> deleteHandler) {

        root = new VBox(10);
        root.setPadding(new Insets(15));

        // --- 1. 标题、日期选择器、按钮 (不变) ---
        Label titleLabel = new Label("我的日程");
        titleLabel.setFont(Font.font("Arial", 20));
        datePicker = new DatePicker();
        datePicker.setPromptText("选择日期筛选");
        showAllButton = new Button("显示全部");
        addScheduleButton = new Button("添加新日程");
        addScheduleButton.setOnAction(event -> addHandler.get());
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        Label spacer = new Label();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        headerBox.getChildren().addAll(titleLabel, spacer, datePicker, showAllButton, addScheduleButton);

        // --- 2. 日程表格 (V45.0 升级: 添加新列) ---
        scheduleData = FXCollections.observableArrayList(schedules);
        filteredData = new FilteredList<>(scheduleData, p -> true);
        scheduleTable = new TableView<>();
        scheduleTable.setItems(filteredData);
        scheduleTable.setPrefHeight(400);

        // --- 表格列 (基本不变) ---
        TableColumn<Schedule, String> eventNameCol = new TableColumn<>("事件名称");
        eventNameCol.setCellValueFactory(new PropertyValueFactory<>("eventName"));
        eventNameCol.setPrefWidth(250);

        TableColumn<Schedule, LocalDateTime> eventTimeCol = new TableColumn<>("时间");
        eventTimeCol.setCellValueFactory(new PropertyValueFactory<>("eventTime"));
        eventTimeCol.setPrefWidth(150);

        // ↓↓↓↓↓↓ V45.0 新增: 剩余时间列 ↓↓↓↓↓↓
        TableColumn<Schedule, String> remainingTimeCol = new TableColumn<>("提醒");
        remainingTimeCol.setCellValueFactory(new PropertyValueFactory<>("timeRemainingString")); // <-- 绑定新 getter
        remainingTimeCol.setPrefWidth(100);
        // ↑↑↑↑↑↑ V45.0 新增: 剩余时间列 ↑↑↑↑↑↑

        TableColumn<Schedule, String> relatedCompCol = new TableColumn<>("关联竞赛");
        relatedCompCol.setCellValueFactory(new PropertyValueFactory<>("relatedCompetitionName"));
        relatedCompCol.setPrefWidth(200); // 稍微调窄一点给新列腾空间

        // --- 操作按钮列 (不变) ---
        TableColumn<Schedule, Void> actionColEdit = createActionColumn("编辑", editHandler);
        TableColumn<Schedule, Void> actionColDelete = createActionColumn("删除", deleteHandler);

        // ↓↓↓↓↓↓ V45.0 升级: 添加 remainingTimeCol ↓↓↓↓↓↓
        scheduleTable.getColumns().addAll(eventNameCol, eventTimeCol, remainingTimeCol, relatedCompCol, actionColEdit, actionColDelete);
        // ↑↑↑↑↑↑ V45.0 升级: 添加 remainingTimeCol ↑↑↑↑↑↑

        // --- 3. DatePicker 日期高亮 (不变) ---
        Map<LocalDate, List<Schedule>> schedulesByDate = schedules.stream()
                .filter(s -> s.getEventTime() != null)
                .collect(Collectors.groupingBy(s -> s.getEventTime().toLocalDate()));
        datePicker.setDayCellFactory(createDayCellFactory(schedulesByDate));

        // --- 4. DatePicker 筛选逻辑 (不变) ---
        datePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            filterTableByDate(newValue);
        });

        // --- 5. "显示全部" 按钮逻辑 (不变) ---
        showAllButton.setOnAction(event -> {
            datePicker.setValue(null);
            filteredData.setPredicate(p -> true);
        });

        // --- 6. 将所有控件添加到根布局 (不变)
        root.getChildren().addAll(headerBox, scheduleTable);
    }

    /**
     * V44.0 辅助方法 (不变)
     */
    private void filterTableByDate(LocalDate selectedDate) {
        // ... (方法体不变) ...
        if (selectedDate == null) {
            filteredData.setPredicate(p -> true);
        } else {
            filteredData.setPredicate(schedule -> {
                if (schedule.getEventTime() == null) {
                    return false;
                }
                return schedule.getEventTime().toLocalDate().equals(selectedDate);
            });
        }
    }

    /**
     * V44.0 辅助方法 (不变)
     */
    private Callback<DatePicker, DateCell> createDayCellFactory(Map<LocalDate, List<Schedule>> schedulesByDate) {
        // ... (方法体不变) ...
        return picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setStyle("");
                setTooltip(null);
                if (empty || date == null) {
                    // Empty cell
                } else {
                    if (schedulesByDate.containsKey(date)) {
                        setStyle("-fx-background-color: #add8e6;");
                        List<Schedule> eventsOnDate = schedulesByDate.get(date);
                        String tooltipText = eventsOnDate.stream()
                                .map(Schedule::getEventName)
                                .collect(Collectors.joining("\n"));
                        setTooltip(new Tooltip(tooltipText));
                    }
                }
            }
        };
    }


    /**
     * V21.1 辅助方法 (不变)
     */
    private TableColumn<Schedule, Void> createActionColumn(String buttonText, Consumer<Schedule> handler) {
        // ... (方法体不变) ...
        TableColumn<Schedule, Void> actionCol = new TableColumn<>("操作");
        actionCol.setPrefWidth(80);

        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button actionButton = new Button(buttonText);
            {
                if ("删除".equals(buttonText)) {
                    actionButton.setStyle("-fx-text-fill: red;");
                }
                actionButton.setOnAction(event -> {
                    Schedule schedule = getTableView().getItems().get(getIndex());
                    if (schedule != null) {
                        handler.accept(schedule);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(actionButton);
                }
            }
        });
        return actionCol;
    }


    /**
     * 返回根布局 (不变)
     */
    public VBox getRoot() {
        return root;
    }

    /**
     * 刷新列表方法 (不变)
     */
    public void updateScheduleList(List<Schedule> updatedSchedules) {
        // ... (方法体不变) ...
        scheduleData.setAll(updatedSchedules);
        datePicker.setValue(null);
        filteredData.setPredicate(p -> true);
    }

    /**
     * Getter (不变)
     */
    public TableView<Schedule> getScheduleTable() {
        return scheduleTable;
    }
}