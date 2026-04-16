package com.competition.view;

import com.competition.model.Team;
import com.competition.model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*; // V22.0: Wildcard for Separator, Alert etc. might be needed later
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * V22.0 升级: 组队界面的视图 (查看详情/退出版)
 * <p>
 * 升级:
 * 1. (不变) createTeamTableView 增加 currentUser 参数
 * 2. (不变) 在“我的团队”表格中，添加“管理”按钮列，且只对队长可见
 * 3. (V22.0) 新增 "查看详情" 和 "退出队伍" 按钮列 (退出仅非队长可见)。
 * 4. (V22.0) 构造函数新增 viewDetailsHandler 和 leaveTeamHandler 参数。
 */
public class TeamView {

    private final VBox root;
    private final TableView<Team> myTeamsTable;
    private final TableView<Team> availableTeamsTable;
    private final ObservableList<Team> myTeamsData;
    private final ObservableList<Team> availableTeamsData;
    private final Button createTeamButton;

    /**
     * V22.0 升级: 构造函数
     * @param currentUser       (不变)
     * @param myTeams           (不变)
     * @param availableTeams    (不变)
     * @param applyHandler      (不变)
     * @param createTeamHandler (不变)
     * @param manageTeamHandler (不变) 队长的“管理团队”指令
     * @param viewDetailsHandler (V22.0 新增) “查看详情”指令
     * @param leaveTeamHandler   (V22.0 新增) “退出队伍”指令
     */
    public TeamView(User currentUser, List<Team> myTeams, List<Team> availableTeams,
                    Consumer<Team> applyHandler, Supplier<Void> createTeamHandler,
                    Consumer<Team> manageTeamHandler,
                    Consumer<Team> viewDetailsHandler, // <-- V22.0 新增
                    Consumer<Team> leaveTeamHandler) {   // <-- V22.0 新增

        root = new VBox(20);
        root.setPadding(new Insets(15));

        // (创建按钮不变) [cite: 109-110]
        createTeamButton = new Button("创建新团队");
        createTeamButton.setOnAction(event -> createTeamHandler.get());

        // --- "我的团队" 表格 ---
        Label myTeamsLabel = new Label("我加入的团队");
        myTeamsLabel.setFont(Font.font("Arial", 16));
        myTeamsData = FXCollections.observableArrayList(myTeams);
        // V22.0 修改: 调用 V22.0 版本的 createTeamTableView, 传入新 handlers
        myTeamsTable = createTeamTableView(currentUser, myTeamsData, null, manageTeamHandler, viewDetailsHandler, leaveTeamHandler);

        // --- "可申请的团队" 表格 ---
        Label availableTeamsLabel = new Label("可申请的团队");
        availableTeamsLabel.setFont(Font.font("Arial", 16));
        availableTeamsData = FXCollections.observableArrayList(availableTeams);
        // "可申请"列表不需要管理/详情/退出, handlers 传 null
        availableTeamsTable = createTeamTableView(currentUser, availableTeamsData, applyHandler, null, null, null);

        root.getChildren().addAll(createTeamButton, myTeamsLabel, myTeamsTable, availableTeamsLabel, availableTeamsTable);
    }

    /**
     * V22.0 升级: 辅助方法：创建团队 TableView
     * @param currentUser   (不变)
     * @param data          (不变)
     * @param applyAction   (不变)
     * @param manageAction  (不变)
     * @param detailsAction (V22.0 新增) “查看详情”指令
     * @param leaveAction   (V22.0 新增) “退出队伍”指令
     * @return TableView
     */
    private TableView<Team> createTeamTableView(User currentUser, ObservableList<Team> data,
                                                Consumer<Team> applyAction, Consumer<Team> manageAction,
                                                Consumer<Team> detailsAction, Consumer<Team> leaveAction) { // <-- V22.0 新增
        TableView<Team> tableView = new TableView<>();
        tableView.setItems(data);
        tableView.setPrefHeight(200);

        // (基础列不变) [cite: 138-151]
        TableColumn<Team, String> nameCol = new TableColumn<>("团队名称");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("teamName"));
        nameCol.setPrefWidth(150);
        TableColumn<Team, String> competitionCol = new TableColumn<>("目标竞赛");
        competitionCol.setCellValueFactory(new PropertyValueFactory<>("competitionName"));
        competitionCol.setPrefWidth(250);
        TableColumn<Team, String> leaderCol = new TableColumn<>("队长");
        leaderCol.setCellValueFactory(new PropertyValueFactory<>("leaderName"));
        leaderCol.setPrefWidth(100);
        TableColumn<Team, String> descriptionCol = new TableColumn<>("需求描述");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descriptionCol.setPrefWidth(200);

        tableView.getColumns().addAll(nameCol, competitionCol, leaderCol, descriptionCol);

        // --- 操作列 ---

        // "申请加入" 列 (不变) [cite: 157-175]
        if (applyAction != null) {
            TableColumn<Team, Void> actionCol = createButtonColumn("申请加入", applyAction);
            tableView.getColumns().add(actionCol);
        }
        // "我的团队" 的操作列 (V22.0 升级)
        else { // applyAction is null, meaning it's "My Teams" table

            // "查看详情" 列 (V22.0 新增 - 对所有人都可见)
            if (detailsAction != null) {
                TableColumn<Team, Void> detailsCol = createButtonColumn("查看详情", detailsAction);
                tableView.getColumns().add(detailsCol);
            }

            // "管理团队" 列 (不变 - 仅队长可见) [cite: 176-199]
            if (manageAction != null) {
                TableColumn<Team, Void> manageCol = new TableColumn<>("管理");
                manageCol.setPrefWidth(100);
                manageCol.setCellFactory(param -> new TableCell<>() {
                    private final Button manageButton = new Button("管理团队");
                    {
                        manageButton.setOnAction(event -> {
                            Team team = getTableView().getItems().get(getIndex());
                            manageAction.accept(team);
                        });
                    }
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) { setGraphic(null); }
                        else {
                            Team team = getTableView().getItems().get(getIndex());
                            // 仅队长可见
                            setGraphic(team.getLeaderId() == currentUser.getUserId() ? manageButton : null);
                        }
                    }
                });
                tableView.getColumns().add(manageCol);
            }

            // "退出队伍" 列 (V22.0 新增 - 仅非队长可见)
            if (leaveAction != null) {
                TableColumn<Team, Void> leaveCol = new TableColumn<>("退出");
                leaveCol.setPrefWidth(100);
                leaveCol.setCellFactory(param -> new TableCell<>() {
                    private final Button leaveButton = new Button("退出队伍");
                    {
                        leaveButton.setStyle("-fx-text-fill: red;"); // 红色提示
                        leaveButton.setOnAction(event -> {
                            Team team = getTableView().getItems().get(getIndex());
                            leaveAction.accept(team);
                        });
                    }
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) { setGraphic(null); }
                        else {
                            Team team = getTableView().getItems().get(getIndex());
                            // 仅非队长可见
                            setGraphic(team.getLeaderId() != currentUser.getUserId() ? leaveButton : null);
                        }
                    }
                });
                tableView.getColumns().add(leaveCol);
            }
        }

        return tableView;
    }

    /**
     * V22.0 新增: 辅助方法，创建一个包含单个按钮的操作列
     * (提取自 V21.1 ScheduleView 的 createActionColumn)
     * @param buttonText 按钮文字
     * @param handler    点击事件
     * @return TableColumn
     */
    private TableColumn<Team, Void> createButtonColumn(String buttonText, Consumer<Team> handler) {
        TableColumn<Team, Void> actionCol = new TableColumn<>("操作");
        actionCol.setPrefWidth(100); // 调整宽度
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button actionButton = new Button(buttonText);
            {
                actionButton.setOnAction(event -> {
                    Team team = getTableView().getItems().get(getIndex());
                    handler.accept(team);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionButton);
            }
        });
        return actionCol;
    }


    public VBox getRoot() {
        return root;
    }
}