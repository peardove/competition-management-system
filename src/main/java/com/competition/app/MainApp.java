package com.competition.app;

import com.competition.controller.LoginController;
import com.competition.db.UserDAO;
import com.competition.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL; // <-- V50.0 新增

/**
 * V50.0 升级: JavaFX 应用程序的主入口类 (加载 CSS)
 * <p>
 * 升级:
 * 1. (V50.0) 在 start() 和 showMainScreen() 中加载 main.css。
 * 2. (V50.0) 添加 loadCSS() 辅助方法。
 */
public class MainApp extends Application {

    private Stage primaryStage;
    private Scene loginScene;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        UserDAO userDAO = new UserDAO();
        LoginView loginView = new LoginView();

        new LoginController(this, primaryStage, loginView, userDAO);

        this.loginScene = new Scene(loginView.getRoot(), 600, 400);

        // --- V50.0 新增: 加载 CSS 到登录场景 ---
        loadCSS(loginScene);
        // --- V50.0 结束 ---

        primaryStage.setTitle("大学生竞赛信息聚合与报名系统 - 登录");
        primaryStage.setScene(loginScene);
        primaryStage.show();
    }

    /**
     * V47.0 新增: 显示登录界面 (不变)
     */
    public void showLoginScreen() {
        if (primaryStage != null && loginScene != null) {
            primaryStage.setScene(loginScene);
            primaryStage.setTitle("大学生竞赛信息聚合与报名系统 - 登录");
            primaryStage.setWidth(600);
            primaryStage.setHeight(400);
            primaryStage.centerOnScreen();
        } else {
            System.err.println("错误：无法切换回登录界面，primaryStage 或 loginScene 为 null！");
        }
    }

    /**
     * V47.1 新增: 显示主菜单界面 (V50.0 添加 CSS 加载)
     */
    public void showMainScreen(Scene mainScene) {
        if (primaryStage != null && mainScene != null) {
            // --- V50.0 新增: 加载 CSS 到主场景 ---
            loadCSS(mainScene);
            // --- V50.0 结束 ---

            primaryStage.setScene(mainScene);
            primaryStage.setTitle("大学生竞赛信息聚合系统 - 主菜单");
            primaryStage.setWidth(1000);
            primaryStage.setHeight(700);
            primaryStage.centerOnScreen();
        } else {
            System.err.println("错误：无法切换到主菜单界面！");
        }
    }

    /**
     * V47.1 新增: 获取主舞台 primaryStage (不变)
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    // ↓↓↓↓↓↓ V50.0 新增方法 ↓↓↓↓↓↓
    /**
     * V50.0 新增: 辅助方法，加载 CSS 文件到场景
     * @param scene 要应用样式的场景
     */
    private void loadCSS(Scene scene) {
        // CSS 文件路径相对于 resources 目录
        String cssPath = "/styles/main.css";
        URL cssURL = getClass().getResource(cssPath);
        if (cssURL != null) {
            scene.getStylesheets().add(cssURL.toExternalForm());
            System.out.println("成功加载 CSS: " + cssPath);
        } else {
            System.err.println("错误：找不到 CSS 文件: " + cssPath);
        }
    }
    // ↑↑↑↑↑↑ V50.0 新增方法 ↑↑↑↑↑↑

    public static void main(String[] args) {
        launch(args);
    }
}