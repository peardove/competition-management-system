package com.competition.view;

import com.competition.model.Competition;
import com.competition.model.User; // <-- V33.1 新增
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField; // <-- V33.1 新增 (用于只读显示)
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.control.Separator; // <-- V33.1 修正: 添加 Separator 导入
/**
 * V33.1 升级版: 报名提交弹窗 视图 (View)
 * 升级:
 * 1. 新增用户信息展示区域 (只读)
 * 2. 构造函数接受 User 对象
 */
public class RegistrationSubmitView {

    private final VBox root;
    private final Button fileChooseButton;
    private final Label selectedFileLabel;
    private final Button submitButton;

    // --- V33.1 新增: 用于显示用户信息的控件 ---
    private final TextField usernameField;
    private final TextField studentIdField;
    private final TextField majorField;
    private final TextField gradeField;

    /**
     * V33.1 构造函数升级
     * @param competition 要报名的竞赛
     * @param user        当前登录的用户
     */
    public RegistrationSubmitView(Competition competition, User user) { // <-- V33.1 修改签名
        root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setMinWidth(500);

        // 1. 标题 (不变)
        Label titleLabel = new Label("报名确认: " + competition.getTitle());
        titleLabel.setFont(Font.font("Arial", 18));
        titleLabel.setStyle("-fx-font-weight: bold;");

        // --- 2. V33.1 新增: 用户信息确认区域 ---
        Label userInfoTitle = new Label("请确认您的报名信息:");
        userInfoTitle.setStyle("-fx-font-weight: bold;");

        GridPane userInfoGrid = new GridPane();
        userInfoGrid.setHgap(10);
        userInfoGrid.setVgap(8);
        userInfoGrid.setPadding(new Insets(5, 0, 10, 0)); // 加点间距

        userInfoGrid.add(new Label("用户名:"), 0, 0);
        usernameField = new TextField(user.getUsername());
        usernameField.setEditable(false); // 设置为不可编辑
        userInfoGrid.add(usernameField, 1, 0);

        userInfoGrid.add(new Label("学 号:"), 0, 1);
        studentIdField = new TextField(user.getStudentId());
        studentIdField.setEditable(false);
        userInfoGrid.add(studentIdField, 1, 1);

        userInfoGrid.add(new Label("专 业:"), 0, 2);
        majorField = new TextField(user.getMajor());
        majorField.setEditable(false);
        userInfoGrid.add(majorField, 1, 2);

        userInfoGrid.add(new Label("年 级:"), 0, 3);
        gradeField = new TextField(user.getGrade());
        gradeField.setEditable(false);
        userInfoGrid.add(gradeField, 1, 3);
        // --- 用户信息区域结束 ---


        // 3. 竞赛详情 (不变)
        Label compDetailsTitle = new Label("竞赛详情:");
        compDetailsTitle.setStyle("-fx-font-weight: bold;");

        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(10);
        detailsGrid.setVgap(8);

        detailsGrid.add(new Label("主办方:"), 0, 0);
        Label organizerLabel = new Label(competition.getOrganizer());
        detailsGrid.add(organizerLabel, 1, 0);

        detailsGrid.add(new Label("截止日期:"), 0, 1);
        Label deadlineLabel = new Label(competition.getDeadline().toString().replace("T", " "));
        detailsGrid.add(deadlineLabel, 1, 1);

        detailsGrid.add(new Label("详情描述:"), 0, 2);
        TextArea descriptionArea = new TextArea(competition.getDescription());
        descriptionArea.setEditable(false);
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefHeight(80); // V33.1 稍微调小一点
        GridPane.setColumnSpan(descriptionArea, 2);
        detailsGrid.add(descriptionArea, 0, 3);

        // 4. 文件上传区域 (不变)
        Label fileUploadTitle = new Label("上传报名材料 (如PDF, ZIP):");
        HBox fileUploadBox = new HBox(10);
        fileChooseButton = new Button("选择材料文件...");
        selectedFileLabel = new Label("未选择文件");
        selectedFileLabel.setStyle("-fx-text-fill: #555;");
        fileUploadBox.getChildren().addAll(fileChooseButton, selectedFileLabel);

        // 5. 提交按钮 (不变)
        submitButton = new Button("确认提交报名");
        submitButton.setStyle("-fx-font-weight: bold; -fx-background-color: #4CAF50; -fx-text-fill: white;");
        submitButton.setMinWidth(150);
        submitButton.setDisable(true); // 默认禁用

        // 6. 布局组合 (V33.1 修改)
        root.getChildren().addAll(
                titleLabel,
                new Separator(), // 分隔线
                userInfoTitle,
                userInfoGrid,
                new Separator(), // 分隔线
                compDetailsTitle,
                detailsGrid,
                fileUploadTitle,
                fileUploadBox,
                submitButton
        );

        // (不需要 VBox.setVgrow 了)
    }

    public VBox getRoot() {
        return root;
    }

    // --- Getters for Controller (不变) ---
    public Button getFileChooseButton() { return fileChooseButton; }
    public Label getSelectedFileLabel() { return selectedFileLabel; }
    public Button getSubmitButton() { return submitButton; }

    // (V33.1) 不需要提供用户信息字段的 Getter，因为它们是只读的
}