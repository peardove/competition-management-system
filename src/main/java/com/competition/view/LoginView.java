package com.competition.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * V51.0 升级: 登录界面的视图 (添加项目标题)
 * <p>
 * 升级:
 * 1. (V51.0) 添加 projectTitleLabel。
 */
public class LoginView {

    private final VBox root;
    private final TextField userTextField;
    private final PasswordField passwordField;
    private final Button loginButton;
    private final Button registerButton;
    private final Label messageLabel;

    public LoginView() {
        root = new VBox(10);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25, 25, 25, 25));
        root.getStyleClass().add("login-view");

        // --- V51.0 新增: 项目标题 ---
        Label projectTitleLabel = new Label("大学生竞赛信息聚合与报名系统");
        projectTitleLabel.getStyleClass().add("project-title"); // 添加样式类
        root.getChildren().add(projectTitleLabel);
        // --- V51.0 结束 ---

        // --- 欢迎标题 (不变) ---
        Label titleLabel = new Label("欢迎登录");
        titleLabel.getStyleClass().add("login-title");
        root.getChildren().add(titleLabel);

        // --- 输入区 GridPane (不变) ---
        GridPane grid = new GridPane();
        // ... (grid 内容不变) ...
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        Label userName = new Label("用户名:");
        grid.add(userName, 0, 1);
        userTextField = new TextField();
        grid.add(userTextField, 1, 1);
        Label pw = new Label("密   码:");
        grid.add(pw, 0, 2);
        passwordField = new PasswordField();
        grid.add(passwordField, 1, 2);
        root.getChildren().add(grid);

        // --- 登录和注册按钮 (不变) ---
        loginButton = new Button("登录");
        loginButton.setId("loginButton");
        registerButton = new Button("注册");
        registerButton.setId("registerButton");
        HBox buttonBox = new HBox(10);
        buttonBox.getStyleClass().add("login-button-hbox");
        buttonBox.getChildren().addAll(registerButton, loginButton);
        root.getChildren().add(buttonBox);

        // --- 消息标签 (不变) ---
        messageLabel = new Label();
        messageLabel.setId("messageLabel");
        root.getChildren().add(messageLabel);
    }

    /**
     * V50.1 修复: 返回 VBox 根布局 (不变)
     */
    public VBox getRoot() {
        return root;
    }

    // --- Getters (不变) ---
    // ... (所有 getter 方法不变) ...
    public TextField getUserTextField() { return userTextField; }
    public PasswordField getPasswordField() { return passwordField; }
    public Button getLoginButton() { return loginButton; }
    public Button getRegisterButton() { return registerButton; }
    public Label getMessageLabel() { return messageLabel; }
}