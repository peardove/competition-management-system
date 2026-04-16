package com.competition.controller;

import com.competition.db.RegistrationDAO;
import com.competition.view.AwardEditView;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * (V34.0 新增)
 * 编辑获奖情况弹窗 (Controller)
 */
public class AwardEditController {

    private final Stage stage;
    private final AwardEditView view;
    private final RegistrationDAO registrationDAO;
    private final int registrationId; // 要更新的报名记录 ID

    public AwardEditController(Stage stage, AwardEditView view, RegistrationDAO registrationDAO, int registrationId) {
        this.stage = stage;
        this.view = view;
        this.registrationDAO = registrationDAO;
        this.registrationId = registrationId;

        // 绑定保存按钮
        this.view.getSaveButton().setOnAction(e -> handleSaveAward());
    }

    private void handleSaveAward() {
        String awardText = view.getAwardField().getText(); // 获取用户输入的奖项

        // 禁用按钮
        view.getSaveButton().setDisable(true);
        view.getSaveButton().setText("保存中...");

        // 在新线程中执行数据库操作
        new Thread(() -> {
            boolean success = registrationDAO.updateRegistrationAward(registrationId, awardText);

            // 在 JavaFX 线程处理结果
            Platform.runLater(() -> {
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "保存成功", "获奖情况已更新。");
                    stage.close(); // 关闭弹窗
                } else {
                    showAlert(Alert.AlertType.ERROR, "保存失败", "数据库操作失败，请重试。");
                    // 恢复按钮
                    view.getSaveButton().setDisable(false);
                    view.getSaveButton().setText("保存奖项信息");
                }
            });
        }).start();
    }

    /**
     * 显示弹窗的辅助方法
     */
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(stage);
        alert.showAndWait();
    }
}