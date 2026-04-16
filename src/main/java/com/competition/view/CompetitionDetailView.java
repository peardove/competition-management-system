package com.competition.view;

import com.competition.model.Competition;
import javafx.geometry.Insets;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.format.DateTimeFormatter;
import java.util.List; // <-- V38.0 新增

/**
 * V38.0 升级: (相似竞赛版)
 * 竞赛详情展示视图 (弹窗)
 *
 * 升级:
 * 1. (V38.0) 构造函数接收 "相似竞赛" 列表
 * 2. (V38.0) 在底部动态添加 "相似竞赛推荐" 板块
 */
public class CompetitionDetailView {

    private final VBox root;
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // ↓↓↓↓↓↓ V38.0 升级: 构造函数签名改变 ↓↓↓↓↓↓
    public CompetitionDetailView(Competition competition, List<Competition> similarCompetitions) {
        root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setPrefWidth(500); // 设置一个合适的宽度

        // 1. 标题 (不变)
        Label titleLabel = new Label(competition.getTitle());
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setWrapText(true);

        // 2. 元数据 (不变)
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);

        // -- 静态标签 (加粗) --
        Label organizerLabel = new Label("主办方:");
        organizerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label categoryLabel = new Label("竞赛类别:");
        categoryLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label levelLabel = new Label("竞赛级别:");
        levelLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label deadlineLabel = new Label("截止日期:");
        deadlineLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label descriptionLabel = new Label("详细介绍:");
        descriptionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        // -- 动态数据 --
        Label organizerValue = new Label(competition.getOrganizer());
        Label categoryValue = new Label(competition.getCategory());
        Label levelValue = new Label(competition.getLevel());
        String deadlineStr = (competition.getDeadline() != null) ?
                competition.getDeadline().format(dtf) : "N/A";
        Label deadlineValue = new Label(deadlineStr);

        // -- 布局到 GridPane --
        grid.add(organizerLabel, 0, 0);
        grid.add(organizerValue, 1, 0);
        grid.add(categoryLabel, 0, 1);
        grid.add(categoryValue, 1, 1);
        grid.add(levelLabel, 0, 2);
        grid.add(levelValue, 1, 2);
        grid.add(deadlineLabel, 0, 3);
        grid.add(deadlineValue, 1, 3);

        // 3. 详细介绍 (不变)
        TextArea descriptionArea = new TextArea();
        String descText = (competition.getDescription() != null && !competition.getDescription().isEmpty()) ?
                competition.getDescription() : "暂无详细介绍。";
        descriptionArea.setText(descText);
        descriptionArea.setEditable(false); // 只读
        descriptionArea.setWrapText(true); // 自动换行
        descriptionArea.setPrefHeight(200);
        VBox.setVgrow(descriptionArea, Priority.ALWAYS); // 允许拉伸

        // 4. 组装 VBox (不变)
        root.getChildren().addAll(
                titleLabel,
                grid,
                new Separator(),
                descriptionLabel,
                descriptionArea
        );

        // --- 5. V38.0 新增: 相似竞赛推荐 ---
        if (similarCompetitions != null && !similarCompetitions.isEmpty()) {

            // 5.1 (V38.0) 添加分割线
            root.getChildren().add(new Separator());

            // 5.2 (V38.0) 添加 "相似竞赛" 标题
            Label similarTitleLabel = new Label("相似竞赛推荐:");
            similarTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

            // 5.3 (V38.0) 创建一个 VBox 存放推荐列表
            VBox similarBox = new VBox(5); // 5px 间距
            similarBox.setPadding(new Insets(5, 0, 0, 10)); // 向内缩进

            // 5.4 (V38.0) 遍历列表，创建 Label
            for (Competition simComp : similarCompetitions) {
                String simDeadlineStr = (simComp.getDeadline() != null) ?
                        simComp.getDeadline().format(dtf) : "N/A";

                Label compLabel = new Label("• " + simComp.getTitle() +
                        " (截止: " + simDeadlineStr + ")");
                compLabel.setWrapText(true);
                similarBox.getChildren().add(compLabel);
            }

            // 5.5 (V38.0) 将标题和列表 VBox 添加到主 VBox
            root.getChildren().addAll(similarTitleLabel, similarBox);
        }
    }
    // ↑↑↑↑↑↑ V38.0 升级: 构造函数结束 ↑↑↑↑↑↑

    public VBox getRoot() {
        return root;
    }
}