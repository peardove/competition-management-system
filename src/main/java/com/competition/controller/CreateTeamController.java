package com.competition.controller;

import com.competition.db.TeamDAO;
import com.competition.model.Competition;
import com.competition.model.Team;
import com.competition.model.User;
import com.competition.view.CreateTeamView;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * 创建团队界面的控制器 (Controller)
 * <p>
 * 负责处理 CreateTeamView 上的交互逻辑。
 */
public class CreateTeamController {

    private final CreateTeamView createTeamView;
    private final TeamDAO teamDAO;
    private final User currentUser; // 需要知道是谁在创建团队
    private final Stage stage;      // 需要控制弹窗的关闭

    public CreateTeamController(Stage stage, CreateTeamView createTeamView, TeamDAO teamDAO, User currentUser) {
        this.stage = stage;
        this.createTeamView = createTeamView;
        this.teamDAO = teamDAO;
        this.currentUser = currentUser;

        // 绑定“确认创建”按钮的点击事件
        this.createTeamView.getCreateButton().setOnAction(event -> handleCreateTeam());
    }

    /**
     * 处理创建团队按钮点击事件
     */
    private void handleCreateTeam() {
        Label messageLabel = createTeamView.getMessageLabel();
        messageLabel.setText(""); // 清空旧消息

        // 1. 获取用户输入
        String teamName = createTeamView.getTeamNameField().getText();
        Competition selectedCompetition = createTeamView.getCompetitionComboBox().getValue();
        String description = createTeamView.getDescriptionArea().getText();

        // 2. 输入验证
        if (teamName.isEmpty()) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("团队名称不能为空!");
            return;
        }
        if (selectedCompetition == null) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("请选择目标竞赛!");
            return;
        }

        // 3. 创建 Team 对象 ("篮子")
        Team newTeam = new Team();
        newTeam.setTeamName(teamName);
        newTeam.setCompetitionId(selectedCompetition.getCompetitionId());
        newTeam.setLeaderId(currentUser.getUserId()); // 创建者就是队长
        newTeam.setDescription(description);
        newTeam.setFull(false); // 新团队默认未满

        // 4. 调用 DAO 创建团队 (在新线程中)
        new Thread(() -> {
            boolean success = teamDAO.createTeam(newTeam);

            Platform.runLater(() -> {
                if (success) {
                    // 创建成功，显示成功消息并关闭窗口
                    showAlert(Alert.AlertType.INFORMATION, "创建成功", "团队 '" + teamName + "' 已成功创建！");
                    stage.close(); // 关闭弹窗
                } else {
                    // 创建失败，显示错误消息
                    messageLabel.setStyle("-fx-text-fill: red;");
                    messageLabel.setText("创建失败！请检查数据库或联系管理员。");
                }
            });
        }).start();
    }

    /**
     * 显示弹窗的辅助方法 (和 MainController 里的类似)
     */
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}