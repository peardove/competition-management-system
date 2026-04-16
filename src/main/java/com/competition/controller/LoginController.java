package com.competition.controller;

import com.competition.app.MainApp;
import com.competition.db.UserDAO;
import com.competition.model.User;
import com.competition.view.LoginView;
import com.competition.view.RegisterView;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * V47.1 升级: 登录界面的控制器 (修复 V47.0 错误)
 * <p>
 * 升级:
 * 1. (V47.1) 构造函数现在接收 primaryStage。
 * 2. (V47.1) handleShowRegisterWindow 恢复使用 primaryStage 作为 Owner。
 * 3. (V47.1) showMainMenu 调用 mainApp.showMainScreen() (正确)。
 */
public class LoginController {

    private final LoginView loginView;
    private final UserDAO userDAO;
    private final Stage primaryStage; // <-- V47.1 恢复: 用于注册窗口 Owner
    private final MainApp mainApp;

    // ↓↓↓↓↓↓ V47.1 升级: 构造函数签名改变 ↓↓↓↓↓↓
    public LoginController(MainApp mainApp, Stage primaryStage, LoginView loginView, UserDAO userDAO) {
        this.mainApp = mainApp;
        this.primaryStage = primaryStage; // <-- V47.1 恢复
        this.loginView = loginView;
        this.userDAO = userDAO;

        this.loginView.getLoginButton().setOnAction(event -> handleLogin());
        this.loginView.getRegisterButton().setOnAction(event -> handleShowRegisterWindow());
    }
    // ↑↑↑↑↑↑ V47.1 升级: 构造函数签名改变 ↑↑↑↑↑↑

    /**
     * V47.1 升级: 处理“注册”按钮点击事件 (恢复 Owner)
     */
    private void handleShowRegisterWindow() {
        RegisterView regView = new RegisterView();
        Stage registerStage = new Stage();
        registerStage.setTitle("创建新账户");
        new RegisterController(registerStage, regView, userDAO);
        Scene scene = new Scene(regView.getRoot(), 400, 500);
        registerStage.setScene(scene);
        registerStage.initModality(Modality.APPLICATION_MODAL);

        // ↓↓↓↓↓↓ V47.1 恢复 ↓↓↓↓↓↓
        registerStage.initOwner(primaryStage); // <-- V47.1 恢复: 使用 primaryStage
        // ↑↑↑↑↑↑ V47.1 恢复 ↑↑↑↑↑↑

        registerStage.showAndWait();
    }

    /**
     * 处理登录按钮点击事件 (不变)
     */
    private void handleLogin() {
        String username = loginView.getUserTextField().getText();
        String password = loginView.getPasswordField().getText();
        Label messageLabel = loginView.getMessageLabel();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("用户名或密码不能为空!");
            return;
        }

        new Thread(() -> {
            User user = userDAO.login(username, password);
            Platform.runLater(() -> {
                if (user != null) {
                    messageLabel.setStyle("-fx-text-fill: green;");
                    messageLabel.setText("登录成功!");
                    showMainMenu(user); // 调用 V47.1 升级版
                } else {
                    messageLabel.setStyle("-fx-text-fill: red;");
                    messageLabel.setText("用户名或密码错误!");
                }
            });
        }).start();
    }

    /**
     * V47.1 升级: 登录成功后，显示主界面 (调用 MainApp 的方法)
     */
    private void showMainMenu(User user) {
        // 1. 创建 MainController 时，传入 mainApp 实例 (不变)
        MainController mainController = new MainController(mainApp, user);

        // 2. 获取主布局 (不变)
        BorderPane mainLayout = mainController.getRootLayout();

        // 3. 创建主场景 (不变)
        Scene scene = new Scene(mainLayout, 1000, 700);

        // 4. (V47.1) 调用 MainApp 的方法来切换场景
        mainApp.showMainScreen(scene); // <-- V47.1: 现在 MainApp 有这个方法了
    }
}