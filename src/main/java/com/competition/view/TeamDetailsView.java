package com.competition.view;

import com.competition.model.Team;
import com.competition.model.User; // <-- V22.1 Bug Fix: Add import
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.ArrayList; // (不变)
import java.util.List;
import java.util.Map;
import java.util.Map.Entry; // <-- V22.1 Bug Fix: Add import

/**
 * V22.1 Bug Fix: 团队详情弹窗 视图 (View)
 * 修复构造函数参数类型以匹配 DAO 返回值。
 */
public class TeamDetailsView {

    private final VBox root;
    private final ListView<String> membersListView;

    /**
     * V22.1 Bug Fix: 构造函数
     * @param team          (不变) 要显示的团队对象
     * @param membersWithStatus (V22.1 修改) 成员列表 (每个 Entry 包含 User 对象和 status 字符串)
     */
    public TeamDetailsView(Team team, List<Map.Entry<User, String>> membersWithStatus) { // <-- V22.1 修改类型
        root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setMinWidth(400);

        // --- 1. 团队基本信息 (不变) [cite: 36-64] ---
        Label titleLabel = new Label("团队详情: " + team.getTeamName());
        titleLabel.setFont(Font.font("Arial", 18));
        titleLabel.setStyle("-fx-font-weight: bold;");
        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(10);
        detailsGrid.setVgap(8);
        detailsGrid.add(new Label("目标竞赛:"), 0, 0);
        Label compLabel = new Label(team.getCompetitionName() != null ? team.getCompetitionName() : "未指定");
        detailsGrid.add(compLabel, 1, 0);
        detailsGrid.add(new Label("队 长:"), 0, 1);
        Label leaderLabel = new Label(team.getLeaderName() != null ? team.getLeaderName() : "未知");
        detailsGrid.add(leaderLabel, 1, 1);
        detailsGrid.add(new Label("需求描述:"), 0, 2);
        Label descLabel = new Label(team.getDescription() != null ? team.getDescription() : "无");
        descLabel.setWrapText(true);
        detailsGrid.add(descLabel, 1, 2);


        // --- 2. 成员列表 (V22.1 修改) ---
        Label membersLabel = new Label("团队成员:");
        membersLabel.setFont(Font.font("Arial", 16));

        membersListView = new ListView<>();
        List<String> memberDisplayList = new ArrayList<>();
        if (membersWithStatus != null) {
            // V22.1 修改: 遍历 Map.Entry
            for (Map.Entry<User, String> entry : membersWithStatus) {
                User user = entry.getKey();
                String status = entry.getValue();
                String username = (user != null) ? user.getUsername() : "未知用户";
                String displayStatus = (status != null) ? status : "未知状态";

                // 格式化显示
                String display = String.format("%s (%s)", username, displayStatus);
                memberDisplayList.add(display);
            }
        }
        membersListView.setItems(FXCollections.observableArrayList(memberDisplayList));
        membersListView.setPrefHeight(150);


        // --- 3. 组合布局 (不变) [cite: 93-100] ---
        root.getChildren().addAll(
                titleLabel,
                detailsGrid,
                new Separator(),
                membersLabel,
                membersListView
        );
    }

    public VBox getRoot() {
        return root;
    }

    // (不变) [cite: 102-104]
}