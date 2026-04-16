package com.competition.view;

import com.competition.model.Team;
import com.competition.model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.io.File; // <-- V23.0 Needed for path manipulation
import java.nio.file.Paths; // <-- V23.0 Needed for path manipulation
import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.lang.Runnable;
import java.util.function.Supplier; // <-- V23.0 新增 (for uploadHandler)


/**
 * V23.0 升级: 管理团队界面的视图 (作品提交版)
 * <p>
 * 升级:
 * 1. (V22.1) 显示所有成员及其状态。
 * 2. (V22.1) 添加 "踢人" 按钮。
 * 3. (V22.2) 添加 "解散团队" 按钮。
 * 4. (V23.0) 添加 "上传/更新作品" 按钮和显示标签。
 * 5. (V23.0) 构造函数新增 uploadHandler 参数。
 * 6. (V23.0) 新增 updateSubmissionLabel 方法。
 */
public class ManageTeamView {

    private final VBox root;
    private final TableView<Map.Entry<User, String>> membersTable;
    private final ObservableList<Map.Entry<User, String>> membersData;
    private final Button dissolveButton;
    // --- V23.0 新增控件 ---
    private final Label submissionLabel;
    private final Button uploadSubmissionButton;


    /**
     * V23.0 升级: 构造函数
     * @param team                (不变)
     * @param membersWithStatus   (不变)
     * @param actionHandler       (不变)
     * @param kickHandler         (不变)
     * @param dissolveHandler     (不变)
     * @param uploadHandler       (V23.0 新增) 处理 "上传作品" 的指令, 返回新路径
     */
    public ManageTeamView(Team team, List<Map.Entry<User, String>> membersWithStatus,
                          BiConsumer<User, String> actionHandler, Consumer<User> kickHandler,
                          Runnable dissolveHandler, Supplier<String> uploadHandler) { // <-- V23.0 新增 uploadHandler

        root = new VBox(10);
        root.setPadding(new Insets(15));

        // --- 标题 (不变) --- [cite: 63-69]
        Label titleLabel = new Label("管理团队: " + team.getTeamName());
        titleLabel.setFont(Font.font("Arial", 18));
        Label subTitleLabel = new Label("团队成员:");
        subTitleLabel.setFont(Font.font("Arial", 14));

        // --- 成员表格 (不变) --- [cite: 72-176]
        membersData = FXCollections.observableArrayList(membersWithStatus);
        membersTable = new TableView<>();
        membersTable.setItems(membersData);
        membersTable.setPrefHeight(200); // V23.0: 稍微调小一点，给下面留空间

        // --- 表格列 (不变) --- [cite: 79-173]
        TableColumn<Map.Entry<User, String>, String> usernameCol = new TableColumn<>("用户名");
        usernameCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getKey() != null ? cellData.getValue().getKey().getUsername() : "未知"));
        usernameCol.setPrefWidth(120);
        TableColumn<Map.Entry<User, String>, String> statusCol = new TableColumn<>("状态");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getValue() != null ? cellData.getValue().getValue() : "未知"));
        statusCol.setPrefWidth(80);
        TableColumn<Map.Entry<User, String>, Void> actionCol = new TableColumn<>("申请处理");
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(param -> new TableCell<>() { /* ... Approve/Reject button logic ... */
            private final Button approveButton = new Button("批准"); private final Button rejectButton = new Button("拒绝"); private final HBox buttonBox = new HBox(5, approveButton, rejectButton);
            { approveButton.setOnAction(event -> { User applicant = getTableView().getItems().get(getIndex()).getKey(); if (applicant != null) actionHandler.accept(applicant, "已加入"); }); rejectButton.setOnAction(event -> { User applicant = getTableView().getItems().get(getIndex()).getKey(); if (applicant != null) actionHandler.accept(applicant, "已拒绝"); }); }
            @Override protected void updateItem(Void item, boolean empty) { super.updateItem(item, empty); if (empty || getTableView().getItems().get(getIndex()) == null) setGraphic(null); else { String status = getTableView().getItems().get(getIndex()).getValue(); setGraphic("申请中".equals(status) ? buttonBox : null); } }
        });
        TableColumn<Map.Entry<User, String>, Void> kickActionCol = new TableColumn<>("成员管理");
        kickActionCol.setPrefWidth(100);
        kickActionCol.setCellFactory(param -> new TableCell<>() { /* ... Kick button logic ... */
            private final Button kickButton = new Button("踢出队伍");
            { kickButton.setStyle("-fx-text-fill: red;"); kickButton.setOnAction(event -> { User memberToKick = getTableView().getItems().get(getIndex()).getKey(); if (memberToKick != null) kickHandler.accept(memberToKick); }); }
            @Override protected void updateItem(Void item, boolean empty) { super.updateItem(item, empty); if (empty || getTableView().getItems().get(getIndex()) == null) setGraphic(null); else { Map.Entry<User, String> entry = getTableView().getItems().get(getIndex()); User member = entry.getKey(); String status = entry.getValue(); boolean showKickButton = "已加入".equals(status) && member.getUserId() != team.getLeaderId(); setGraphic(showKickButton ? kickButton : null); } }
        });
        membersTable.getColumns().addAll(usernameCol, statusCol, actionCol, kickActionCol);


        // --- V23.0 新增: 团队作品提交区域 ---
        Label submissionTitleLabel = new Label("团队作品提交:");
        submissionTitleLabel.setFont(Font.font("Arial", 14));

        submissionLabel = new Label(); // 用于显示当前文件
        updateSubmissionLabel(team.getSubmissionPath()); // 初始化显示

        uploadSubmissionButton = new Button("上传/更新作品");
        uploadSubmissionButton.setOnAction(e -> {
            String newPath = uploadHandler.get(); // 调用 Controller 的处理逻辑
            // Controller 负责处理文件选择和上传，这里只负责更新 Label (如果 Controller 没更新的话)
            // updateSubmissionLabel(newPath); // 通常 Controller 会调用 update 方法
        });

        HBox submissionBox = new HBox(10, submissionLabel, uploadSubmissionButton);
        submissionBox.setAlignment(Pos.CENTER_LEFT);


        // --- 解散团队按钮 (不变) ---
        dissolveButton = new Button("解散团队");
        dissolveButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        dissolveButton.setOnAction(e -> dissolveHandler.run());
        HBox dissolveBox = new HBox(dissolveButton);
        dissolveBox.setAlignment(Pos.CENTER_RIGHT);
        dissolveBox.setPadding(new Insets(10, 0, 0, 0));


        // --- 将所有控件添加到根布局 ---
        // V23.0 修改: 添加 submissionTitleLabel, submissionBox, 和 Separator
        root.getChildren().addAll(
                titleLabel,
                subTitleLabel,
                membersTable,
                new Separator(), // 分隔线
                submissionTitleLabel,
                submissionBox,
                dissolveBox // 解散按钮现在在最下面
        );
    }

    /**
     * 返回根布局 (不变) [cite: 181-185]
     */
    public VBox getRoot() {
        return root;
    }

    /**
     * V22.1 升级: 刷新成员列表 (不变) [cite: 190-196]
     */
    public void updateMembersList(List<Map.Entry<User, String>> updatedMembers) {
        membersData.setAll(updatedMembers);
    }

    // --- V22.2 Getter (不变) ---
    public Button getDissolveButton() { return dissolveButton; } // [cite: 199-201]

    // --- V23.0 新增 Getter 和 更新方法 ---
    public Button getUploadSubmissionButton() {
        return uploadSubmissionButton;
    }

    public Label getSubmissionLabel() {
        return submissionLabel;
    }

    /**
     * V23.0 新增: 更新界面上显示的当前作品路径
     * @param filePath 新的文件路径 (可能为 null 或空)
     */
    public void updateSubmissionLabel(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            submissionLabel.setText("当前作品: 尚未提交");
            submissionLabel.setStyle("-fx-text-fill: grey;");
        } else {
            // 只显示文件名，而不是完整路径
            String fileName = Paths.get(filePath).getFileName().toString();
            submissionLabel.setText("当前作品: " + fileName);
            submissionLabel.setStyle("-fx-text-fill: black;");
        }
    }
}