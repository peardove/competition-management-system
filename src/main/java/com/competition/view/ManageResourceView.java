package com.competition.view;

import com.competition.model.Resource;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.time.LocalDateTime;
import java.util.List;

/**
 * (V29.0 新增)
 * Admin - 资源管理界面 (View)
 * (仿照 ManageCompetitionView)
 */
public class ManageResourceView {

    private final VBox root;
    private final TableView<Resource> tableView;
    private final ObservableList<Resource> resourceData;
    private final Button editButton;
    private final Button deleteButton;

    public ManageResourceView(List<Resource> resources) {
        root = new VBox(10);
        root.setPadding(new Insets(15));

        // --- 1. 标题 ---
        Label titleLabel = new Label("资源管理 (Admin)");
        titleLabel.setFont(Font.font("Arial", 20));

        // --- 2. 表格 ---
        resourceData = FXCollections.observableArrayList(resources);
        tableView = new TableView<>();
        tableView.setItems(resourceData);
        tableView.setPrefHeight(500);

        // --- 表格列 ---
        TableColumn<Resource, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("resourceId"));
        idCol.setPrefWidth(50);

        TableColumn<Resource, String> titleCol = new TableColumn<>("标题");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(250);

        TableColumn<Resource, String> descCol = new TableColumn<>("描述");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(300);

        TableColumn<Resource, String> uploaderCol = new TableColumn<>("上传者");
        uploaderCol.setCellValueFactory(new PropertyValueFactory<>("uploaderName"));
        uploaderCol.setPrefWidth(100);

        TableColumn<Resource, LocalDateTime> timeCol = new TableColumn<>("上传时间");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("uploadAt"));
        timeCol.setPrefWidth(150);

        tableView.getColumns().addAll(idCol, titleCol, descCol, uploaderCol, timeCol);

        // --- 3. 操作按钮 ---
        editButton = new Button("编辑选中项");
        deleteButton = new Button("删除选中项");
        deleteButton.setStyle("-fx-text-fill: #D32F2F;"); // 红色

        HBox buttonBox = new HBox(10, editButton, deleteButton);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(titleLabel, tableView, buttonBox);
    }

    public VBox getRoot() {
        return root;
    }

    // --- Getters ---
    public TableView<Resource> getTableView() {
        return tableView;
    }

    public Button getEditButton() {
        return editButton;
    }

    public Button getDeleteButton() {
        return deleteButton;
    }

    /**
     * 刷新表格数据
     * @param updatedList 最新的资源列表
     */
    public void refreshTable(List<Resource> updatedList) {
        resourceData.setAll(updatedList);
    }
}