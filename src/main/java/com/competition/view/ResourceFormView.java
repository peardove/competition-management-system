package com.competition.view;

import com.competition.model.Resource;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints; // <-- V49.0 新增
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;      // <-- V49.0 新增
import javafx.scene.layout.VBox;

/**
 * (V49.0 升級)
 * Admin - 編輯資源彈窗 (View) - 佈局優化版
 * 1. (V49.0) 優化 GridPane 列寬設置
 * 2. (V49.0) 稍微增加窗口寬度
 */
public class ResourceFormView {

    private final VBox root;
    private final TextField titleField;
    private final TextArea descriptionArea;
    private final Button saveButton;
    private final Label errorLabel;

    private final int resourceId;

    public ResourceFormView(Resource resource) {
        root = new VBox(10);
        root.setPadding(new Insets(20));
        // ↓↓↓↓↓↓ V49.0 升級: 稍微加寬 ↓↓↓↓↓↓
        root.setPrefWidth(450);
        // ↑↑↑↑↑↑ V49.0 升級: 稍微加寬 ↑↑↑↑↑↑

        this.resourceId = (resource != null) ? resource.getResourceId() : 0;

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        // --- V49.0 新增: 設置列約束 ---
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPrefWidth(60); // 固定標籤列寬度
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS); // 允許輸入框列拉伸
        grid.getColumnConstraints().addAll(col1, col2);
        // --- V49.0 結束 ---


        // --- 1. 標題 (佈局不變) ---
        Label titleLabel = new Label("標題:");
        titleField = new TextField();
        grid.add(titleLabel, 0, 0);
        grid.add(titleField, 1, 0);

        // --- 2. 描述 (佈局不變) ---
        Label descriptionLabel = new Label("描述:");
        descriptionArea = new TextArea();
        descriptionArea.setPrefHeight(100);
        descriptionArea.setWrapText(true);
        grid.add(descriptionLabel, 0, 1);
        grid.add(descriptionArea, 1, 1);

        // --- 3. 錯誤提示 (佈局不變) ---
        errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: red;");

        // --- 4. 保存按鈕 (佈局不變) ---
        saveButton = new Button("保存更改");

        // --- 預填充數據 (不變) ---
        if (resource != null) {
            titleField.setText(resource.getTitle());
            descriptionArea.setText(resource.getDescription());
        }

        root.getChildren().addAll(grid, errorLabel, saveButton);
    }

    public VBox getRoot() {
        return root;
    }

    public Button getSaveButton() {
        return saveButton;
    }

    /**
     * 從表單打包數據 (不變)
     */
    public Resource getResourceFromForm() {
        // ... (方法體不變) ...
        String title = titleField.getText();
        String description = descriptionArea.getText();
        if (title == null || title.trim().isEmpty()) {
            showError("標題不能為空！");
            return null;
        }
        Resource resource = new Resource();
        resource.setResourceId(this.resourceId);
        resource.setTitle(title.trim());
        resource.setDescription(description.trim());
        return resource;
    }

    /**
     * 顯示錯誤 (不變)
     */
    public void showError(String message) {
        errorLabel.setText(message);
    }
}