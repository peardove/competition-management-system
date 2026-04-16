package com.competition.view;

import com.competition.model.User;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

/**
 * V53.0 升级: 主界面视图 (美化导航栏 - Part 1)
 * <p>
 * 升级:
 * 1. (V53.0) 为 navigationPanel 和按钮添加 StyleClass。
 * 2. (V53.0) 移除部分内联样式 (setStyle)。
 */
public class MainView {

    // --- (字段声明不变) ---
    private final BorderPane root;
    private final VBox navigationPanel;
    private final Label welcomeLabel;
    private final Button browseCompetitionsButton;
    private final Button myRegistrationsButton;
    private final Button myTeamsButton;
    private final Button myScheduleButton;
    private final Button resourcesButton;
    private final Button statisticsButton;
    private final Button personalProfileButton;
    private final Button manageCompetitionsButton;
    private final Button manageResourcesButton;
    private final Button manageRegistrationsButton;
    private final Button notificationButton;

    public MainView(User user) {
        root = new BorderPane();
        root.setPadding(new Insets(10));

        // ↓↓↓↓↓↓ V53.0 修改: 添加 StyleClass, 移除 setStyle ↓↓↓↓↓↓
        navigationPanel = new VBox(15);
        navigationPanel.setPadding(new Insets(10));
        // navigationPanel.setStyle("-fx-background-color: #f4f4f4; -fx-border-width: 0 1 0 0; -fx-border-color: #cccccc;"); // <-- V53.0 移除
        navigationPanel.getStyleClass().add("navigation-panel"); // <-- V53.0 新增
        // ↑↑↑↑↑↑ V53.0 修改: 添加 StyleClass, 移除 setStyle ↑↑↑↑↑↑

        // ↓↓↓↓↓↓ V53.0 修改: 移除 setStyle ↓↓↓↓↓↓
        welcomeLabel = new Label("欢迎你," + user.getUsername());
        // welcomeLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;"); // <-- V53.0 移除
        // ↑↑↑↑↑↑ V53.0 修改: 移除 setStyle ↑↑↑↑↑↑


        // --- 初始化通知按钮 (V52.1 不变) ---
        notificationButton = new Button("🔔 通知 (0)");
        notificationButton.setMaxWidth(Double.MAX_VALUE);
        notificationButton.setId("notificationButton");
        notificationButton.getStyleClass().add("notification-button-default");
        notificationButton.setDisable(true);

        // --- 初始化普通用户按钮 (V53.0 添加 StyleClass) ---
        browseCompetitionsButton = new Button("浏览竞赛");
        browseCompetitionsButton.setMaxWidth(Double.MAX_VALUE);
        browseCompetitionsButton.getStyleClass().add("nav-button"); // <-- V53.0 新增

        myRegistrationsButton = new Button("我的报名");
        myRegistrationsButton.setMaxWidth(Double.MAX_VALUE);
        myRegistrationsButton.getStyleClass().add("nav-button"); // <-- V53.0 新增

        myTeamsButton = new Button("我的团队");
        myTeamsButton.setMaxWidth(Double.MAX_VALUE);
        myTeamsButton.getStyleClass().add("nav-button"); // <-- V53.0 新增

        myScheduleButton = new Button("我的日程");
        myScheduleButton.setMaxWidth(Double.MAX_VALUE);
        myScheduleButton.getStyleClass().add("nav-button"); // <-- V53.0 新增

        resourcesButton = new Button("资源中心");
        resourcesButton.setMaxWidth(Double.MAX_VALUE);
        resourcesButton.getStyleClass().add("nav-button"); // <-- V53.0 新增

        statisticsButton = new Button("统计分析");
        statisticsButton.setMaxWidth(Double.MAX_VALUE);
        statisticsButton.getStyleClass().add("nav-button"); // <-- V53.0 新增

        personalProfileButton = new Button("个人中心");
        personalProfileButton.setMaxWidth(Double.MAX_VALUE);
        personalProfileButton.getStyleClass().add("nav-button"); // <-- V53.0 新增

        // --- 初始化 Admin 按钮 (V53.0 添加 StyleClass, 移除 setStyle) ---
        manageCompetitionsButton = new Button("竞赛管理 (Admin)");
        manageCompetitionsButton.setMaxWidth(Double.MAX_VALUE);
        // manageCompetitionsButton.setStyle("-fx-text-fill: #8B4513; -fx-font-weight: bold;"); // <-- V53.0 移除
        manageCompetitionsButton.getStyleClass().addAll("nav-button", "nav-button-admin"); // <-- V53.0 新增

        manageResourcesButton = new Button("资源管理 (Admin)");
        manageResourcesButton.setMaxWidth(Double.MAX_VALUE);
        // manageResourcesButton.setStyle("-fx-text-fill: #8B4513; -fx-font-weight: bold;"); // <-- V53.0 移除
        manageResourcesButton.getStyleClass().addAll("nav-button", "nav-button-admin"); // <-- V53.0 新增

        manageRegistrationsButton = new Button("报名管理 (Admin)");
        manageRegistrationsButton.setMaxWidth(Double.MAX_VALUE);
        // manageRegistrationsButton.setStyle("-fx-text-fill: #8B4513; -fx-font-weight: bold;"); // <-- V53.0 移除
        manageRegistrationsButton.getStyleClass().addAll("nav-button", "nav-button-admin"); // <-- V53.0 新增


        // --- (将按钮添加到导航面板 - 不变) ---
        navigationPanel.getChildren().addAll(
                welcomeLabel,
                notificationButton,
                browseCompetitionsButton,
                myRegistrationsButton,
                myTeamsButton,
                myScheduleButton,
                resourcesButton,
                statisticsButton,
                personalProfileButton
        );
        if (user != null && "admin".equals(user.getRole())) {
            navigationPanel.getChildren().addAll(
                    manageCompetitionsButton,
                    manageResourcesButton,
                    manageRegistrationsButton
            );
        }

        root.setLeft(navigationPanel);
    }

    /**
     * 返回根布局 (不变)
     */
    public BorderPane getRoot() {
        return root;
    }

    // --- Getters (不变) ---
    // ... (所有 getter 方法不变) ...
    public Button getBrowseCompetitionsButton() { return browseCompetitionsButton; }
    public Button getMyRegistrationsButton() { return myRegistrationsButton; }
    public Button getMyTeamsButton() { return myTeamsButton; }
    public Button getMyScheduleButton() { return myScheduleButton; }
    public Button getResourcesButton() { return resourcesButton; }
    public Button getStatisticsButton() { return statisticsButton; }
    public Button getPersonalProfileButton() { return personalProfileButton; }
    public Button getManageCompetitionsButton() { return manageCompetitionsButton; }
    public Button getManageResourcesButton() { return manageResourcesButton; }
    public Button getManageRegistrationsButton() { return manageRegistrationsButton; }
    public Button getNotificationButton() { return notificationButton; }
}