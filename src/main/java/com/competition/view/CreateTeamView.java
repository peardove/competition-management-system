package com.competition.view;

import com.competition.model.Competition; // 需要用到 Competition 模型
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*; // 引入所有控件
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import java.util.List; // 需要 List

/**
 * 创建团队界面的视图 (View)
 * <p>
 * 用于弹窗显示，包含创建团队所需的表单元素。
 */
public class CreateTeamView {

    private final GridPane gridPane;
    private final TextField teamNameField;
    private final ComboBox<Competition> competitionComboBox; // 下拉列表选择竞赛
    private final TextArea descriptionArea; // 多行文本框输入描述
    private final Button createButton;
    private final Label messageLabel;

    public CreateTeamView(List<Competition> availableCompetitions) {
        gridPane = new GridPane();
        gridPane.setAlignment(javafx.geometry.Pos.CENTER);
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(25, 25, 25, 25));

        Text sceneTitle = new Text("创建新团队");
        sceneTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
        gridPane.add(sceneTitle, 0, 0, 2, 1);

        // --- 团队名称 ---
        Label teamNameLabel = new Label("团队名称:");
        gridPane.add(teamNameLabel, 0, 1);
        teamNameField = new TextField();
        gridPane.add(teamNameField, 1, 1);

        // --- 选择竞赛 ---
        Label competitionLabel = new Label("目标竞赛:");
        gridPane.add(competitionLabel, 0, 2);
        // 创建下拉列表，并填充从 DAO 查出来的竞赛数据
        competitionComboBox = new ComboBox<>(FXCollections.observableArrayList(availableCompetitions));
        // 设置下拉列表显示竞赛标题 (需要 Competition 类里有 toString 方法，或者自定义 CellFactory)
        competitionComboBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Competition competition) {
                return competition == null ? null : competition.getTitle();
            }
            @Override
            public Competition fromString(String string) {
                // 通常不需要实现这个
                return null;
            }
        });
        competitionComboBox.setMaxWidth(Double.MAX_VALUE);
        gridPane.add(competitionComboBox, 1, 2);

        // --- 需求描述 ---
        Label descriptionLabel = new Label("需求描述:");
        gridPane.add(descriptionLabel, 0, 3);
        descriptionArea = new TextArea();
        descriptionArea.setPromptText("例如：招募Java后端一名，熟悉Spring Boot...");
        descriptionArea.setPrefRowCount(3); // 设置默认显示 3 行
        gridPane.add(descriptionArea, 1, 3);

        // --- 创建按钮 ---
        createButton = new Button("确认创建");
        gridPane.add(createButton, 1, 4);

        // --- 提示信息 ---
        messageLabel = new Label();
        gridPane.add(messageLabel, 1, 5);
    }

    /**
     * 返回根布局
     */
    public GridPane getRoot() {
        return gridPane;
    }

    // --- 为 Controller 提供访问 UI 控件的 "Getter" 方法 ---

    public TextField getTeamNameField() {
        return teamNameField;
    }

    public ComboBox<Competition> getCompetitionComboBox() {
        return competitionComboBox;
    }

    public TextArea getDescriptionArea() {
        return descriptionArea;
    }

    public Button getCreateButton() {
        return createButton;
    }

    public Label getMessageLabel() {
        return messageLabel;
    }
}