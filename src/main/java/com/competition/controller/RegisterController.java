package com.competition.controller;

import com.competition.db.UserDAO;
import com.competition.model.User;
import com.competition.view.RegisterView;
import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * 注册界面的控制器 (V4.0)
 * <p>
 * 升级:
 * 1. 每次点击按钮时，先清空旧的提示信息。
 * 2. 处理 DAO 返回的 String 结果，并显示精确的错误信息。
 */
public class RegisterController {

    private final RegisterView registerView;
    private final UserDAO userDAO;
    private final Stage stage;

    public RegisterController(Stage stage, RegisterView registerView, UserDAO userDAO) {
        this.stage = stage;
        this.registerView = registerView;
        this.userDAO = userDAO;

        this.registerView.getRegisterButton().setOnAction(event -> handleRegister());
    }

    /**
     * V4.0 智能版注册处理
     */
    private void handleRegister() {
        Label messageLabel = registerView.getMessageLabel();

        // V4.0 新增: 每次点击，立刻清空上一次的提示信息！
        messageLabel.setText("");

        // 1. 从视图 (View) 中获取所有用户输入
        String username = registerView.getUserTextField().getText();
        String password = registerView.getPasswordField().getText();
        String confirmPassword = registerView.getConfirmPasswordField().getText();
        String studentId = registerView.getStudentIdField().getText();
        String major = registerView.getMajorField().getText();
        String grade = registerView.getGradeField().getText();

        // 2. 输入验证
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("用户名或密码不能为空!");
            return;
        }

        if (!password.equals(confirmPassword)) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("两次输入的密码不一致!");
            return;
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password);
        newUser.setStudentId(studentId);
        newUser.setMajor(major);
        newUser.setGrade(grade);

        // 4. 调用 DAO (数据访问对象) 来注册
        new Thread(() -> {
            // V4.0 升级: 接收 String 结果
            String result = userDAO.registerUser(newUser);

            Platform.runLater(() -> {
                if (result.equals("SUCCESS")) {
                    // 注册成功
                    messageLabel.setStyle("-fx-text-fill: green;");
                    messageLabel.setText("注册成功! 你现在可以关闭此窗口并登录了。");
                    registerView.getRegisterButton().setDisable(true);
                } else {
                    // 注册失败: 显示 DAO 返回的精确错误信息！
                    messageLabel.setStyle("-fx-text-fill: red;");
                    messageLabel.setText(result); // <-- 显示精确错误!
                }
            });
        }).start();
    }
}