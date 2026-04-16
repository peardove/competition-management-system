package com.competition.view;

import com.competition.model.Competition;
import javafx.collections.FXCollections; // <-- V17.1 新增
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List; // <-- V17.1 新增

/**
 * V17.1 升级: 竞赛表单 视图 (View)
 * 升级 "类别" 和 "级别" 为可编辑的 ComboBox
 */
public class CompetitionFormView {

    private final VBox root;
    private final GridPane grid;

    // 表单控件
    private final TextField titleField;
    private final TextArea descriptionArea;
    private final TextField organizerField;
    // V17.1 升级: 从 TextField 改为 ComboBox
    private final ComboBox<String> categoryField;
    private final ComboBox<String> levelField;
    private final TextField deadlineField;
    private final Button saveButton;

    // (此 formatter 不变)
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * V17.1 升级: 构造函数
     * @param competition (不变) 如果是 "编辑" 模式, 传入要编辑的竞赛对象;
     * @param categories (V17.1 新增) 用于填充 "类别" 下拉框
     * @param levels (V17.1 新增) 用于填充 "级别" 下拉框
     */
    public CompetitionFormView(Competition competition, List<String> categories, List<String> levels) {
        root = new VBox(10);
        root.setPadding(new Insets(20));

        grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);

        // --- 1. 标题 (Title) (不变) ---
        grid.add(new Label("竞赛标题:"), 0, 0);
        titleField = new TextField();
        titleField.setPromptText("例如：蓝桥杯大赛");
        grid.add(titleField, 1, 0);

        // --- 2. 类别 (Category) (V17.1 升级) ---
        grid.add(new Label("类别:"), 0, 1);
        categoryField = new ComboBox<>(); // V17.1
        categoryField.setItems(FXCollections.observableArrayList(categories)); // V17.1
        categoryField.setEditable(true); // V17.1 (关键: 允许管理员输入新类别)
        categoryField.setPromptText("例如：编程、数学、电子");
        grid.add(categoryField, 1, 1);

        // --- 3. 级别 (Level) (V17.1 升级) ---
        grid.add(new Label("级别:"), 0, 2);
        levelField = new ComboBox<>(); // V17.1
        levelField.setItems(FXCollections.observableArrayList(levels)); // V17.1
        levelField.setEditable(true); // V17.1 (关键: 允许管理员输入新级别)
        levelField.setPromptText("例如：校级、省级、国家级");
        grid.add(levelField, 1, 2);

        // --- 4. 主办方 (Organizer) (不变) ---
        grid.add(new Label("主办方:"), 0, 3);
        organizerField = new TextField();
        organizerField.setPromptText("例如：教育部");
        grid.add(organizerField, 1, 3);

        // --- 5. 截止日期 (Deadline) (不变) ---
        grid.add(new Label("截止日期:"), 0, 4);
        deadlineField = new TextField();
        deadlineField.setPromptText("格式: yyyy-MM-dd HH:mm:ss");
        grid.add(deadlineField, 1, 4);

        // --- 6. 描述 (Description) (不变) ---
        grid.add(new Label("详细描述:"), 0, 5);
        descriptionArea = new TextArea();
        descriptionArea.setPromptText("输入竞赛的详细介绍...");
        descriptionArea.setPrefRowCount(5);
        grid.add(descriptionArea, 1, 5);

        // --- 7. 保存按钮 (不变) ---
        saveButton = new Button("保存");
        saveButton.setMaxWidth(Double.MAX_VALUE);
        grid.add(saveButton, 1, 6);

        // --- 检查是 "添加" 还是 "编辑" ---
        if (competition != null) {
            // "编辑" 模式: 用现有数据填充表单
            populateForm(competition);
        }

        root.getChildren().add(grid);
    }

    /**
     * (编辑模式下) 辅助方法：用竞赛数据填充表单
     */
    private void populateForm(Competition comp) {
        titleField.setText(comp.getTitle());
        descriptionArea.setText(comp.getDescription());
        organizerField.setText(comp.getOrganizer());
        // V17.1 升级: ComboBox 使用 setValue
        categoryField.setValue(comp.getCategory());
        levelField.setValue(comp.getLevel());
        if (comp.getDeadline() != null) {
            deadlineField.setText(comp.getDeadline().format(formatter));
        }
    }

    /**
     * (Controller 调用) 辅助方法：从表单中收集数据
     * @return 打包好的 Competition 对象, 如果日期格式错误则返回 null
     */
    public Competition getCompetitionFromForm() {
        Competition comp = new Competition();
        comp.setTitle(titleField.getText());
        comp.setDescription(descriptionArea.getText());
        comp.setOrganizer(organizerField.getText());
        // V17.1 升级: ComboBox 使用 getValue
        comp.setCategory(categoryField.getValue());
        comp.setLevel(levelField.getValue());

        // 处理日期时间 (不变)
        try {
            LocalDateTime deadline = LocalDateTime.parse(deadlineField.getText(), formatter);
            comp.setDeadline(deadline);
        } catch (DateTimeParseException e) {
            // 如果日期格式错误，返回 null
            System.err.println("日期格式错误: " + e.getMessage());
            return null;
        }

        return comp;
    }

    /**
     * (Controller 调用) 辅助方法：显示日期格式错误
     * (此方法不变)
     */
    public void showDateError() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("保存失败");
        alert.setHeaderText("日期格式不正确");
        alert.setContentText("请输入正确的日期时间格式: yyyy-MM-dd HH:mm:ss");
        alert.showAndWait();
    }


    public VBox getRoot() {
        return root;
    }

    // --- Getters for Controller ---

    public Button getSaveButton() {
        return saveButton;
    }
}