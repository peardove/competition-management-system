package com.competition.view;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * (V34.0 新增)
 * 编辑获奖情况弹窗 (View)
 */
public class AwardEditView {

    private final VBox root;
    private final TextField awardField;
    private final Button saveButton;
    private final Label infoLabel; // 用于显示竞赛名称

    /**
     * 构造函数
     * @param competitionTitle 正在编辑奖项的竞赛标题
     * @param currentAward     当前的奖项信息 (用于预填充)
     */
    public AwardEditView(String competitionTitle, String currentAward) {
        root = new VBox(10);
        root.setPadding(new Insets(15));
        root.setPrefWidth(350);

        infoLabel = new Label("正在编辑竞赛: " + competitionTitle);
        infoLabel.setStyle("-fx-font-weight: bold;");

        Label promptLabel = new Label("请输入获奖情况 (留空则清除):");
        awardField = new TextField();
        // 预填充当前奖项
        if (currentAward != null && !currentAward.isEmpty() && !"未记录".equals(currentAward)) {
            awardField.setText(currentAward);
        }

        saveButton = new Button("保存奖项信息");
        saveButton.setMaxWidth(Double.MAX_VALUE);

        root.getChildren().addAll(infoLabel, promptLabel, awardField, saveButton);
    }

    public VBox getRoot() {
        return root;
    }

    // --- Getters ---
    public TextField getAwardField() {
        return awardField;
    }

    public Button getSaveButton() {
        return saveButton;
    }
}