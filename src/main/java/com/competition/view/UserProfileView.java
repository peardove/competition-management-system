package com.competition.view;

import com.competition.model.Resource;
import com.competition.model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * V48.1 升级: 个人中心界面 (修复收藏列获取)
 * 1. (V48.1) 添加 favActionCol 字段和 getter
 */
public class UserProfileView {

    // --- (字段声明 - 大部分不变) ---
    private final VBox root;
    private final TextField usernameField;
    private final TextField studentIdField;
    private final ComboBox<String> majorCombo;
    private final TextField gradeField;
    private final ComboBox<String> preferencesCombo;
    private final TextArea historyArea;
    private final Button saveProfileButton;
    private final PasswordField oldPasswordField;
    private final PasswordField newPasswordField;
    private final PasswordField confirmPasswordField;
    private final Button changePasswordButton;
    private final Label passwordStatusLabel;
    private final TableView<Resource> favoritesTable;
    private final ObservableList<Resource> favoritesData;
    private final Button logoutButton;

    // ↓↓↓↓↓↓ V48.1 新增字段 ↓↓↓↓↓↓
    private final TableColumn<Resource, Void> favActionCol;
    // ↑↑↑↑↑↑ V48.1 新增字段 ↑↑↑↑↑↑

    /**
     * V14.1 构造函数 (V48.1 修改收藏列赋值)
     */
    public UserProfileView(User user, List<String> allCategories) {
        root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setMinWidth(450);

        // --- 1. 个人信息表单 (不变) ---
        GridPane profileGrid = new GridPane();
        // ... (GridPane 内容不变) ...
        profileGrid.setVgap(10);
        profileGrid.setHgap(10);
        profileGrid.add(new Label("用户名:"), 0, 0);
        usernameField = new TextField(user.getUsername());
        usernameField.setEditable(false);
        usernameField.setStyle("-fx-opacity: 0.7;");
        profileGrid.add(usernameField, 1, 0);
        profileGrid.add(new Label("学号:"), 0, 1);
        studentIdField = new TextField(user.getStudentId());
        profileGrid.add(studentIdField, 1, 1);
        profileGrid.add(new Label("专业:"), 0, 2);
        majorCombo = new ComboBox<>();
        majorCombo.setItems(FXCollections.observableArrayList(allCategories));
        majorCombo.getItems().add(0, "未设置");
        majorCombo.setPromptText("请选择你的专业方向");
        majorCombo.setMaxWidth(Double.MAX_VALUE);
        if (user.getMajor() != null && !user.getMajor().isEmpty()) { majorCombo.setValue(user.getMajor()); } else { majorCombo.getSelectionModel().selectFirst(); }
        profileGrid.add(majorCombo, 1, 2);
        profileGrid.add(new Label("年级:"), 0, 3);
        gradeField = new TextField(user.getGrade());
        profileGrid.add(gradeField, 1, 3);
        profileGrid.add(new Label("竞赛偏好:"), 0, 4);
        preferencesCombo = new ComboBox<>();
        preferencesCombo.setItems(FXCollections.observableArrayList(allCategories));
        preferencesCombo.getItems().add(0, "未设置");
        preferencesCombo.setPromptText("请选择你的竞赛偏好");
        preferencesCombo.setMaxWidth(Double.MAX_VALUE);
        if (user.getPreferences() != null && !user.getPreferences().isEmpty()) { preferencesCombo.setValue(user.getPreferences()); } else { preferencesCombo.getSelectionModel().selectFirst(); }
        profileGrid.add(preferencesCombo, 1, 4);
        profileGrid.add(new Label("参赛记录:"), 0, 5);
        historyArea = new TextArea(user.getHistory());
        historyArea.setPrefRowCount(3);
        profileGrid.add(historyArea, 1, 5);
        saveProfileButton = new Button("保存个人信息");
        saveProfileButton.setMaxWidth(Double.MAX_VALUE);
        HBox saveButtonBox = new HBox(saveProfileButton);
        saveButtonBox.setAlignment(Pos.CENTER);
        profileGrid.add(saveButtonBox, 0, 6, 2, 1);


        // --- 2. 修改密码表单 (不变) ---
        GridPane passwordGrid = new GridPane();
        // ... (GridPane 内容不变) ...
        passwordGrid.setVgap(10);
        passwordGrid.setHgap(10);
        passwordGrid.add(new Label("旧密码:"), 0, 0);
        oldPasswordField = new PasswordField();
        passwordGrid.add(oldPasswordField, 1, 0);
        passwordGrid.add(new Label("新密码:"), 0, 1);
        newPasswordField = new PasswordField();
        passwordGrid.add(newPasswordField, 1, 1);
        passwordGrid.add(new Label("确认新密码:"), 0, 2);
        confirmPasswordField = new PasswordField();
        passwordGrid.add(confirmPasswordField, 1, 2);
        changePasswordButton = new Button("确认修改密码");
        changePasswordButton.setMaxWidth(Double.MAX_VALUE);
        passwordStatusLabel = new Label();
        passwordStatusLabel.setStyle("-fx-text-fill: red;");
        HBox changeButtonBox = new HBox(10, changePasswordButton, passwordStatusLabel);
        changeButtonBox.setAlignment(Pos.CENTER_LEFT);
        passwordGrid.add(changeButtonBox, 0, 3, 2, 1);

        // --- 3. V48.1 升级: 我的收藏板块 ---
        favoritesData = FXCollections.observableArrayList();
        favoritesTable = new TableView<>(favoritesData);
        favoritesTable.setPlaceholder(new Label("您还没有收藏任何资源"));
        favoritesTable.setPrefHeight(200);

        TableColumn<Resource, String> favTitleCol = new TableColumn<>("收藏的资源标题");
        favTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        favTitleCol.setPrefWidth(300);

        // ↓↓↓↓↓↓ V48.1 升级: 将创建的列赋值给字段 ↓↓↓↓↓↓
        favActionCol = new TableColumn<>("操作"); // <-- V48.1 修改: 赋值给字段
        favActionCol.setPrefWidth(150);
        // ↑↑↑↑↑↑ V48.1 升级: 将创建的列赋值给字段 ↑↑↑↑↑↑

        favoritesTable.getColumns().addAll(favTitleCol, favActionCol); // <-- V48.1: 添加字段
        TitledPane favoritesPane = new TitledPane("我的收藏", favoritesTable);
        favoritesPane.setCollapsible(true);
        favoritesPane.setExpanded(true);
        // --- V48.1 结束 ---


        // --- 4. 退出登录按钮 (不变) ---
        logoutButton = new Button("退出登录");
        // ... (按钮样式不变) ...
        logoutButton.setMaxWidth(Double.MAX_VALUE);
        logoutButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");
        HBox logoutBox = new HBox(logoutButton);
        logoutBox.setAlignment(Pos.CENTER);
        logoutBox.setPadding(new Insets(15, 0, 0, 0));

        // --- 5. 组合 (不变) ---
        root.getChildren().addAll(
                new TitledPane("修改个人资料", profileGrid),
                new TitledPane("修改密码", passwordGrid),
                favoritesPane,
                logoutBox
        );
    }

    public VBox getRoot() {
        return root;
    }

    // --- Getters (V48.1 添加 favoritesActionColumn getter) ---

    // (个人信息 Getters 不变)
    public TextField getStudentIdField() { return studentIdField; }
    public ComboBox<String> getMajorCombo() { return majorCombo; }
    public TextField getGradeField() { return gradeField; }
    public ComboBox<String> getPreferencesCombo() { return preferencesCombo; }
    public TextArea getHistoryArea() { return historyArea; }
    public Button getSaveProfileButton() { return saveProfileButton; }
    // (密码 Getters 不变)
    public PasswordField getOldPasswordField() { return oldPasswordField; }
    public PasswordField getNewPasswordField() { return newPasswordField; }
    public PasswordField getConfirmPasswordField() { return confirmPasswordField; }
    public Button getChangePasswordButton() { return changePasswordButton; }
    public Label getPasswordStatusLabel() { return passwordStatusLabel; }
    // (退出登录 Getter 不变)
    public Button getLogoutButton() { return logoutButton; }
    // (收藏 Getters 不变)
    public TableView<Resource> getFavoritesTable() { return favoritesTable; }
    public ObservableList<Resource> getFavoritesData() { return favoritesData; }

    // ↓↓↓↓↓↓ V48.1 新增 Getter ↓↓↓↓↓↓
    public TableColumn<Resource, Void> getFavoritesActionColumn() { return favActionCol; }
    // ↑↑↑↑↑↑ V48.1 新增 Getter ↑↑↑↑↑↑
}