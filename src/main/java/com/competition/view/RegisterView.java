package com.competition.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * 注册界面的视图 (View)
 * <p>
 * 负责创建和布局注册表单的 UI 元素。
 */
public class RegisterView {

    private final GridPane gridPane;
    private final TextField userTextField;
    private final PasswordField passwordField;
    private final PasswordField confirmPasswordField; // 新增：确认密码
    private final TextField studentIdField;       // 新增：学号
    private final TextField majorField;           // 新增：专业
    private final TextField gradeField;           // 新增：年级
    private final Button registerButton;
    private final Label messageLabel;             // 用于显示提示信息

    public RegisterView() {
        gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(25, 25, 25, 25));

        Text sceneTitle = new Text("创建新账户");
        sceneTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
        gridPane.add(sceneTitle, 0, 0, 2, 1);

        // --- 用户名 ---
        Label userNameLabel = new Label("用户名:");
        gridPane.add(userNameLabel, 0, 1);
        userTextField = new TextField();
        gridPane.add(userTextField, 1, 1);

        // --- 密码 ---
        Label passwordLabel = new Label("密 码:");
        gridPane.add(passwordLabel, 0, 2);
        passwordField = new PasswordField();
        gridPane.add(passwordField, 1, 2);

        // --- 确认密码 ---
        Label confirmPasswordLabel = new Label("确认密码:");
        gridPane.add(confirmPasswordLabel, 0, 3);
        confirmPasswordField = new PasswordField();
        gridPane.add(confirmPasswordField, 1, 3);

        // --- 学号 ---
        Label studentIdLabel = new Label("学 号:");
        gridPane.add(studentIdLabel, 0, 4);
        studentIdField = new TextField();
        gridPane.add(studentIdField, 1, 4);

        // --- 专业 ---
        Label majorLabel = new Label("专 业:");
        gridPane.add(majorLabel, 0, 5);
        majorField = new TextField();
        gridPane.add(majorField, 1, 5);

        // --- 年级 ---
        Label gradeLabel = new Label("年 级:");
        gridPane.add(gradeLabel, 0, 6);
        gradeField = new TextField();
        gridPane.add(gradeField, 1, 6);

        // --- 注册按钮 ---
        registerButton = new Button("立即注册");
        gridPane.add(registerButton, 1, 7);

        // --- 提示信息 ---
        messageLabel = new Label();
        gridPane.add(messageLabel, 1, 8);
    }

    /**
     * 返回根布局
     */
    public GridPane getRoot() {
        return gridPane;
    }

    // --- 为 Controller 提供访问 UI 控件的 "Getter" 方法 ---

    public TextField getUserTextField() {
        return userTextField;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }

    public PasswordField getConfirmPasswordField() {
        return confirmPasswordField;
    }

    public TextField getStudentIdField() {
        return studentIdField;
    }

    public TextField getMajorField() {
        return majorField;
    }

    public TextField getGradeField() {
        return gradeField;
    }

    public Button getRegisterButton() {
        return registerButton;
    }

    public Label getMessageLabel() {
        return messageLabel;
    }
}