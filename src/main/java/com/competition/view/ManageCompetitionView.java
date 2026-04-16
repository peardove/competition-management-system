package com.competition.view;

import com.competition.model.Competition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*; // <-- V20.0: Wildcard import handles TextField
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority; // <-- V20.0: For TextField growth
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.time.LocalDateTime;
import java.util.List;

/**
 * V20.0 升级: 竞赛管理 视图 (爬虫版)
 * 升级:
 * 1. (V20.0) 新增 "爬取新竞赛" 按钮 (scrapeButton) 和 URL 输入框 (urlField)
 */
public class ManageCompetitionView {

    private final VBox root;
    private final TableView<Competition> tableView;
    private final ObservableList<Competition> competitionData;

    // (V17.0 按钮不变)
    private final Button addButton;
    private final Button editButton;
    private final Button deleteButton;

    // --- V20.0 新增控件 ---
    private final TextField urlField;
    private final Button scrapeButton;

    public ManageCompetitionView(List<Competition> competitions) {
        root = new VBox(10);
        root.setPadding(new Insets(10));

        Label titleLabel = new Label("竞赛信息管理 (Admin)");
        titleLabel.setFont(Font.font("Arial", 20));
        titleLabel.setStyle("-fx-font-weight: bold;");

        // --- 1. 按钮栏 (V20.0 升级) ---
        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER_LEFT);

        // (V17.0 按钮不变)
        addButton = new Button("添加新竞赛");
        addButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        editButton = new Button("编辑所选竞赛");
        editButton.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        editButton.setDisable(true);

        deleteButton = new Button("删除所选竞赛");
        deleteButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteButton.setDisable(true);

        // --- V20.0 新增: 爬虫 URL 输入框和按钮 ---
        urlField = new TextField("http://bisai.172xiaoyuan.com/"); // V20.0: 添加默认 URL
        urlField.setPromptText("输入要爬取的网址...");
        urlField.setMinWidth(300);
        HBox.setHgrow(urlField, Priority.ALWAYS); // V20.0: 让输入框尽可能宽

        scrapeButton = new Button("爬取新竞赛");
        scrapeButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;"); // V20.0: 蓝色按钮

        // V20.0 升级: 将所有按钮和输入框添加到 HBox
        buttonBar.getChildren().addAll(addButton, editButton, deleteButton, new Separator(), urlField, scrapeButton);


        // --- 2. 竞赛表格 (不变) [cite: 58-111] ---
        competitionData = FXCollections.observableArrayList(competitions);
        tableView = new TableView<>();
        tableView.setItems(competitionData);

        // (监听选择 - 不变) [cite: 61-65]
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean isItemSelected = (newSelection != null);
            editButton.setDisable(!isItemSelected);
            deleteButton.setDisable(!isItemSelected);
        });

        // (表格列 - 不变) [cite: 68-108]
        TableColumn<Competition, String> titleCol = new TableColumn<>("竞赛标题");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(250);

        TableColumn<Competition, String> categoryCol = new TableColumn<>("类别");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryCol.setPrefWidth(100);

        TableColumn<Competition, String> levelCol = new TableColumn<>("级别");
        levelCol.setCellValueFactory(new PropertyValueFactory<>("level"));
        levelCol.setPrefWidth(100);

        TableColumn<Competition, String> organizerCol = new TableColumn<>("主办方");
        organizerCol.setCellValueFactory(new PropertyValueFactory<>("organizer"));
        organizerCol.setPrefWidth(150);

        TableColumn<Competition, LocalDateTime> deadlineCol = new TableColumn<>("截止日期");
        deadlineCol.setCellValueFactory(new PropertyValueFactory<>("deadline"));
        deadlineCol.setPrefWidth(150);

        TableColumn<Competition, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("competitionId"));
        idCol.setVisible(false);

        tableView.getColumns().addAll(idCol, titleCol, categoryCol, levelCol, organizerCol, deadlineCol);

        // 3. 组合布局 (不变) [cite: 111]
        root.getChildren().addAll(titleLabel, buttonBar, tableView);
    }

    public VBox getRoot() {
        return root;
    }

    // --- Getters for Controller (V20.0 升级) ---

    // (V17.0 Getters 不变) [cite: 117-128]
    public Button getAddButton() { return addButton; }
    public Button getEditButton() { return editButton; }
    public Button getDeleteButton() { return deleteButton; }
    public TableView<Competition> getTableView() { return tableView; }

    // --- V20.0 新增 Getters ---
    public TextField getUrlField() { return urlField; }
    public Button getScrapeButton() { return scrapeButton; }


    // --- 刷新方法 (不变) [cite: 130-137] ---
    public void refreshTable(List<Competition> competitions) {
        competitionData.clear();
        competitionData.addAll(competitions);
        tableView.getSelectionModel().clearSelection();
    }
}