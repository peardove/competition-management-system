package com.competition.view;

import com.competition.model.Competition;
import com.competition.model.Registration;
import com.competition.model.User;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * (V35.0a 修正版)
 * Admin - 报名管理界面 (View)
 * 修正:
 * 1. 修改 statusUpdateHandler 类型为 BiConsumer<Map<String, Object>, String>
 * 2. 修改构造函数签名
 * 3. 修改 createActionColumn 签名和实现，传递 rowData 给 handler
 */
public class ManageRegistrationsView {

    private final VBox root;
    private final TableView<Map<String, Object>> tableView;
    private final ObservableList<Map<String, Object>> registrationData;

    private final ComboBox<Competition> competitionFilter;
    private final TextField userSearchField;
    private final Button filterButton;
    private final Button exportButton;

    // V35.0a 修正: 修改 statusUpdateHandler 类型
    private final BiConsumer<Map<String, Object>, String> statusUpdateHandler;

    private static final String REGISTRATION_KEY = "registration";
    private static final String USER_KEY = "user";
    private static final String COMPETITION_KEY = "competition";

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * (V35.0a 构造函数修正)
     * @param registrationDetailsList DAO 查询返回的详细报名列表
     * @param competitions            所有竞赛列表 (用于填充筛选下拉框)
     * @param statusUpdateHandler     处理状态更新的指令 (接收 Map<String, Object> 和新状态)
     */
    public ManageRegistrationsView(List<Map<String, Object>> registrationDetailsList,
                                   List<Competition> competitions,
                                   BiConsumer<Map<String, Object>, String> statusUpdateHandler) { // <-- V35.0a 修改签名
        this.statusUpdateHandler = statusUpdateHandler; // V35.0a: 保存 handler

        root = new VBox(10);
        root.setPadding(new Insets(15));

        Label titleLabel = new Label("报名管理 (Admin)");
        titleLabel.setFont(Font.font("Arial", 20));

        // --- 筛选面板 (不变) ---
        GridPane filterPane = new GridPane();
        filterPane.setHgap(10);
        filterPane.setVgap(10);
        filterPane.setAlignment(Pos.CENTER_LEFT);
        competitionFilter = new ComboBox<>();
        competitionFilter.setPromptText("所有竞赛");
        competitionFilter.getItems().add(null);
        competitionFilter.getItems().addAll(competitions);
        competitionFilter.setConverter(new StringConverter<Competition>() {
            @Override public String toString(Competition c) { return c == null ? "所有竞赛" : c.getTitle(); }
            @Override public Competition fromString(String s) { return null; }
        });
        competitionFilter.setCellFactory(lv -> new ListCell<Competition>() {
            @Override protected void updateItem(Competition item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "所有竞赛" : item.getTitle());
            }
        });
        competitionFilter.getSelectionModel().selectFirst();
        userSearchField = new TextField();
        userSearchField.setPromptText("按申请人用户名/学号搜索");
        userSearchField.setMinWidth(250);
        filterButton = new Button("筛选");
        filterPane.add(new Label("竞赛:"), 0, 0);
        filterPane.add(competitionFilter, 1, 0);
        filterPane.add(new Label("申请人:"), 2, 0);
        filterPane.add(userSearchField, 3, 0);
        filterPane.add(filterButton, 4, 0);

        // --- 表格 (不变) ---
        registrationData = FXCollections.observableArrayList(registrationDetailsList);
        tableView = new TableView<>();
        tableView.setItems(registrationData);
        tableView.setPrefHeight(450);

        // --- 表格列 (V35.0a 修改 createActionColumn 调用) ---
        TableColumn<Map<String, Object>, Integer> regIdCol = createIntegerColumn("报名ID", REGISTRATION_KEY, "getRegistrationId", 60);
        TableColumn<Map<String, Object>, String> compTitleCol = createStringColumn("竞赛名称", COMPETITION_KEY, "getTitle", 200);
        TableColumn<Map<String, Object>, String> usernameCol = createStringColumn("申请人", USER_KEY, "getUsername", 100);
        TableColumn<Map<String, Object>, String> studentIdCol = createStringColumn("学号", USER_KEY, "getStudentId", 120);
        TableColumn<Map<String, Object>, String> majorCol = createStringColumn("专业", USER_KEY, "getMajor", 150);
        TableColumn<Map<String, Object>, String> statusCol = createStatusColumn(80);
        TableColumn<Map<String, Object>, String> submittedAtCol = createFormattedDateTimeColumn(150);
        // V35.0a 修正: 将 this.statusUpdateHandler 传入
        TableColumn<Map<String, Object>, Void> actionCol = createActionColumn(this.statusUpdateHandler);

        tableView.getColumns().addAll(regIdCol, compTitleCol, usernameCol, studentIdCol, majorCol, statusCol, submittedAtCol, actionCol);

        // --- 导出按钮 (不变) ---
        exportButton = new Button("导出当前列表为 CSV...");

        // --- 布局 (不变) ---
        root.getChildren().addAll(titleLabel, filterPane, tableView, exportButton);
    }

    public VBox getRoot() { return root; }
    public void refreshTable(List<Map<String, Object>> updatedList) { registrationData.setAll(updatedList); }
    public ComboBox<Competition> getCompetitionFilter() { return competitionFilter; }
    public TextField getUserSearchField() { return userSearchField; }
    public Button getFilterButton() { return filterButton; }
    public Button getExportButton() { return exportButton; }

    // --- 辅助方法 (V35.0a 修改 createActionColumn) ---
    private TableColumn<Map<String, Object>, Integer> createIntegerColumn(String title, String dataKey, String methodName, double width) { /* ... (代码不变) ... */
        TableColumn<Map<String, Object>, Integer> column = new TableColumn<>(title); column.setCellValueFactory(cellData -> { try { Object dataObject = cellData.getValue().get(dataKey); java.lang.reflect.Method method = dataObject.getClass().getMethod(methodName); return new ReadOnlyObjectWrapper<>((Integer) method.invoke(dataObject)); } catch (Exception e) { e.printStackTrace(); return null; } }); column.setPrefWidth(width); return column;
    }
    private TableColumn<Map<String, Object>, String> createStringColumn(String title, String dataKey, String methodName, double width) { /* ... (代码不变) ... */
        TableColumn<Map<String, Object>, String> column = new TableColumn<>(title); column.setCellValueFactory(cellData -> { try { Object dataObject = cellData.getValue().get(dataKey); java.lang.reflect.Method method = dataObject.getClass().getMethod(methodName); return new SimpleStringProperty((String) method.invoke(dataObject)); } catch (Exception e) { e.printStackTrace(); return null; } }); column.setPrefWidth(width); return column;
    }
    private TableColumn<Map<String, Object>, String> createStatusColumn(double width) { /* ... (代码不变) ... */
        TableColumn<Map<String, Object>, String> statusCol = new TableColumn<>("状态"); statusCol.setCellValueFactory(cellData -> { Registration reg = (Registration) cellData.getValue().get(REGISTRATION_KEY); return new SimpleStringProperty(reg.getStatus()); }); statusCol.setPrefWidth(width); statusCol.setCellFactory(column -> new TableCell<Map<String, Object>, String>() { @Override protected void updateItem(String item, boolean empty) { super.updateItem(item, empty); setText(empty ? null : item); if (!empty && item != null) { if ("已通过".equals(item)) setStyle("-fx-text-fill: green; -fx-font-weight: bold;"); else if ("未通过".equals(item)) setStyle("-fx-text-fill: red;"); else setStyle("-fx-text-fill: orange;"); } else setStyle(""); } }); return statusCol;
    }
    private TableColumn<Map<String, Object>, String> createFormattedDateTimeColumn(double width) { /* ... (代码不变) ... */
        TableColumn<Map<String, Object>, String> submittedAtCol = new TableColumn<>("提交时间"); submittedAtCol.setCellValueFactory(cellData -> { Registration reg = (Registration) cellData.getValue().get(REGISTRATION_KEY); LocalDateTime time = reg.getSubmittedAt(); String formattedTime = (time != null) ? time.format(dtf) : ""; return new SimpleStringProperty(formattedTime); }); submittedAtCol.setPrefWidth(width); return submittedAtCol;
    }

    // ↓↓↓↓↓↓ 替换掉旧的 createActionColumn 方法 ↓↓↓↓↓↓
    /**
     * V35.0a 修正: 创建操作列 (批准/拒绝)
     * @param statusUpdateHandler 处理状态更新的指令 (接收 Map<String, Object> 和新状态)
     */
    private TableColumn<Map<String, Object>, Void> createActionColumn(BiConsumer<Map<String, Object>, String> statusUpdateHandler) { // <-- V35.0a 修改签名
        TableColumn<Map<String, Object>, Void> actionCol = new TableColumn<>("审核操作");
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button approveBtn = new Button("批准");
            private final Button rejectBtn = new Button("拒绝");
            private final HBox btnBox = new HBox(5, approveBtn, rejectBtn);
            {
                approveBtn.setStyle("-fx-text-fill: green;");
                rejectBtn.setStyle("-fx-text-fill: red;");
                approveBtn.setOnAction(event -> handleAction("已通过"));
                rejectBtn.setOnAction(event -> handleAction("未通过"));
            }
            // V35.0a 修改: handleAction 现在传递 rowData
            private void handleAction(String newStatus) {
                Map<String, Object> rowData = getTableView().getItems().get(getIndex());
                Registration reg = (Registration) rowData.get(REGISTRATION_KEY);
                if ("审核中".equals(reg.getStatus())) {
                    // V35.0a 修改: 传递 rowData 而不是 reg
                    statusUpdateHandler.accept(rowData, newStatus);
                }
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    Map<String, Object> rowData = getTableView().getItems().get(getIndex());
                    Registration reg = (Registration) rowData.get(REGISTRATION_KEY);
                    setGraphic("审核中".equals(reg.getStatus()) ? btnBox : null);
                }
            }
        });
        return actionCol;
    }
    // ↑↑↑↑↑↑ 替换掉旧的 createActionColumn 方法 ↑↑↑↑↑↑
}