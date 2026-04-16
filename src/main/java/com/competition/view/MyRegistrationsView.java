package com.competition.view;

import com.competition.model.Competition;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox; // <-- V34.0 新增
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer; // <-- V34.0 新增 (用于编辑指令)

/**
 * (V34.0 升级版)
 * "我的报名" 界面 (View)
 * 升级:
 * 1. 新增 AWARD_KEY 常量
 * 2. 构造函数新增 editAwardHandler
 * 3. 新增 "获奖情况" 列 (awardCol)
 * 4. 新增 "编辑奖项" 操作列 (actionCol)
 */
public class MyRegistrationsView {

    private final VBox root;
    private final TableView<Map<String, Object>> tableView;
    private final ObservableList<Map<String, Object>> registrationData;

    // Map Keys
    private static final String COMPETITION_KEY = "competition";
    private static final String STATUS_KEY = "registration_status";
    private static final String AWARD_KEY = "registration_award";   // <-- V34.0 新增
    private static final String REG_ID_KEY = "registration_id"; // <-- V34.0 新增 (用于编辑)

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * V34.0 构造函数升级
     * @param registrationDetailsList DAO 返回的详细报名列表 (需包含 award 和 registration_id)
     * @param editAwardHandler        处理“编辑奖项”按钮点击的指令 (接收包含报名信息的 Map)
     */
    public MyRegistrationsView(List<Map<String, Object>> registrationDetailsList,
                               Consumer<Map<String, Object>> editAwardHandler) { // <-- V34.0 修改签名
        root = new VBox(10);
        root.setPadding(new Insets(10));

        Label titleLabel = new Label("我的报名记录");
        titleLabel.setFont(Font.font("Arial", 20));

        registrationData = FXCollections.observableArrayList(registrationDetailsList);
        tableView = new TableView<>();
        tableView.setItems(registrationData);
        tableView.setPrefHeight(500);

        // --- 表格列 (V34.0 新增 awardCol, actionCol) ---
        TableColumn<Map<String, Object>, String> titleCol = new TableColumn<>("竞赛标题");
        titleCol.setCellValueFactory(cellData -> {
            Competition comp = (Competition) cellData.getValue().get(COMPETITION_KEY);
            return new SimpleStringProperty(comp.getTitle());
        });
        titleCol.setPrefWidth(250); // V34.0 调窄

        TableColumn<Map<String, Object>, String> categoryCol = new TableColumn<>("类别");
        categoryCol.setCellValueFactory(cellData -> {
            Competition comp = (Competition) cellData.getValue().get(COMPETITION_KEY);
            return new SimpleStringProperty(comp.getCategory());
        });
        categoryCol.setPrefWidth(90); // V34.0 调窄

        TableColumn<Map<String, Object>, String> levelCol = new TableColumn<>("级别");
        levelCol.setCellValueFactory(cellData -> {
            Competition comp = (Competition) cellData.getValue().get(COMPETITION_KEY);
            return new SimpleStringProperty(comp.getLevel());
        });
        levelCol.setPrefWidth(90); // V34.0 调窄

        TableColumn<Map<String, Object>, LocalDateTime> deadlineCol = new TableColumn<>("截止日期");
        deadlineCol.setCellValueFactory(cellData -> {
            Competition comp = (Competition) cellData.getValue().get(COMPETITION_KEY);
            return new ReadOnlyObjectWrapper<>(comp.getDeadline());
        });
        deadlineCol.setPrefWidth(140); // V34.0 调窄
        deadlineCol.setCellFactory(column -> new TableCell<Map<String, Object>, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.format(dtf));
                setStyle(""); // 确保无特殊样式
            }
        });

        TableColumn<Map<String, Object>, String> statusCol = new TableColumn<>("报名状态");
        statusCol.setCellValueFactory(cellData -> {
            String status = (String) cellData.getValue().get(STATUS_KEY);
            return new SimpleStringProperty(status);
        });
        statusCol.setPrefWidth(80); // V34.0 调窄
        statusCol.setCellFactory(column -> new TableCell<Map<String, Object>, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                if (!empty && item != null) {
                    if ("已通过".equals(item)) setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    else if ("未通过".equals(item)) setStyle("-fx-text-fill: red;");
                    else setStyle("-fx-text-fill: orange;");
                } else setStyle("");
            }
        });

        // --- V34.0 新增: 获奖情况列 ---
        TableColumn<Map<String, Object>, String> awardCol = new TableColumn<>("获奖情况");
        awardCol.setCellValueFactory(cellData -> {
            String award = (String) cellData.getValue().get(AWARD_KEY);
            // 如果数据库 award 为 NULL, 显示 "未记录"
            return new SimpleStringProperty(award == null || award.isEmpty() ? "未记录" : award);
        });
        awardCol.setPrefWidth(120);

        // --- V34.0 新增: 操作列 (编辑奖项) ---
        TableColumn<Map<String, Object>, Void> actionCol = new TableColumn<>("操作");
        actionCol.setPrefWidth(100);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button editAwardButton = new Button("编辑奖项");
            {
                editAwardButton.setOnAction(event -> {
                    // 获取当前行的数据 Map
                    Map<String, Object> rowData = getTableView().getItems().get(getIndex());
                    // 执行 Controller 传来的指令
                    editAwardHandler.accept(rowData);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    // (简单起见，总是显示编辑按钮，用户可以在弹窗中清除奖项)
                    setGraphic(editAwardButton);
                    // (或者，可以加条件只在 status == "已通过" 时显示?)
                    // Map<String, Object> rowData = getTableView().getItems().get(getIndex());
                    // String status = (String) rowData.get(STATUS_KEY);
                    // setGraphic("已通过".equals(status) ? editAwardButton : null);
                }
            }
        });


        // V34.0 修改: 添加新列
        tableView.getColumns().addAll(titleCol, categoryCol, levelCol, deadlineCol, statusCol, awardCol, actionCol);

        root.getChildren().addAll(titleLabel, tableView);
    }

    public VBox getRoot() {
        return root;
    }

    // (V34.0) 如果编辑后需要刷新，可以添加此方法
    public void refreshTable(List<Map<String, Object>> updatedList) {
        registrationData.setAll(updatedList);
    }
}