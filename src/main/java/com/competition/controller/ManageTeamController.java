package com.competition.controller;

import com.competition.db.NotificationDAO; // <-- V35.0a 新增
import com.competition.db.TeamDAO;
import com.competition.model.Notification;  // <-- V35.0a 新增
import com.competition.model.Team;
import com.competition.model.User;
import com.competition.view.ManageTeamView;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import javafx.scene.layout.VBox;

/**
 * V35.0a 升级: 管理团队界面的控制器 (通知版)
 * <p>
 * 升级:
 * 1. (V35.0a) 引入 NotificationDAO
 * 2. (V35.0a) 修改 handleApplicantAction 调用新 DAO
 * 3. (V35.0a) 修改 handleKickMember 调用新 DAO
 * 4. (V35.0a) 修改 handleDissolveTeam 添加通知逻辑
 */
public class ManageTeamController {

    private final ManageTeamView manageTeamView;
    private final TeamDAO teamDAO;
    private final Team teamToManage;
    private final Stage stage;
    private static final String SUBMISSION_DIR = "team_submissions";

    // V35.0a 新增: 引入 NotificationDAO
    private final NotificationDAO notificationDAO;


    /**
     * V35.0a 升级: 构造函数
     */
    public ManageTeamController(Stage stage, TeamDAO teamDAO, Team teamToManage) {
        this.stage = stage;
        this.teamDAO = teamDAO;
        this.teamToManage = teamToManage;
        this.notificationDAO = new NotificationDAO(); // V35.0a 初始化

        List<Map.Entry<User, String>> initialMembers = teamDAO.getTeamMembersWithStatus(teamToManage.getTeamId());

        this.manageTeamView = new ManageTeamView(
                teamToManage,
                initialMembers,
                this::handleApplicantAction, // 批准/拒绝
                this::handleKickMember,      // 踢人
                this::handleDissolveTeam,    // 解散
                this::handleUploadSubmission // 上传
        );

        createSubmissionDirectory();
    }

    // ↓↓↓↓↓↓ 替换掉 V9.0 的 handleApplicantAction 方法 ↓↓↓↓↓↓
    /**
     * V35.0a 修正: 处理“批准”或“拒绝”按钮的点击事件 (调用新DAO)
     * @param applicant 申请者 User 对象
     * @param action    "已加入" 或 "已拒绝"
     */
    private void handleApplicantAction(User applicant, String action) {
        int teamId = teamToManage.getTeamId();
        int userId = applicant.getUserId();
        String teamName = teamToManage.getTeamName(); // V35.0a: 获取团队名

        new Thread(() -> {
            // V35.0a: 调用【新签名】的 DAO 方法
            boolean success = teamDAO.updateMemberStatus(teamId, userId, action, teamName);

            Platform.runLater(() -> {
                if (success) {
                    List<Map.Entry<User, String>> updatedMembers = teamDAO.getTeamMembersWithStatus(teamId);
                    manageTeamView.updateMembersList(updatedMembers);
                    showAlert(Alert.AlertType.INFORMATION, "操作成功", "已" + (action.equals("已加入") ? "批准" : "拒绝") + "用户 " + applicant.getUsername() + " 的申请。");
                } else {
                    showAlert(Alert.AlertType.ERROR, "操作失败", "处理申请失败，请重试。");
                }
            });
        }).start();
    }
    // ↑↑↑↑↑↑ 替换掉 V9.0 的 handleApplicantAction 方法 ↑↑↑↑↑↑


    // ↓↓↓↓↓↓ 替换掉 V22.1 的 handleKickMember 方法 ↓↓↓↓↓↓
    /**
     * V35.0a 修正: 处理 "踢出队伍" 按钮点击事件 (调用新DAO)
     * @param memberToKick 要踢出的 User 对象
     */
    private void handleKickMember(User memberToKick) {
        // (队长检查不变)
        if (memberToKick.getUserId() == teamToManage.getLeaderId()) {
            showAlert(Alert.AlertType.WARNING, "操作无效", "不能踢出队长！");
            return;
        }

        // (确认弹窗不变)
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("踢人确认");
        alert.setHeaderText("您确定要将成员 “" + memberToKick.getUsername() + "” 踢出队伍吗？");
        alert.setContentText("该成员将从队伍中移除。");
        alert.initOwner(stage); // V35.0a 修正: 确保 initOwner
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            int teamId = teamToManage.getTeamId();
            int userIdToKick = memberToKick.getUserId();
            String teamName = teamToManage.getTeamName(); // V35.0a: 获取团队名

            new Thread(() -> {
                // V35.0a: 调用【新签名】的 DAO 方法
                boolean success = teamDAO.kickMember(teamId, userIdToKick, teamName);

                Platform.runLater(() -> {
                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "操作成功", "成员 " + memberToKick.getUsername() + " 已被踢出队伍。");
                        // (刷新列表不变)
                        List<Map.Entry<User, String>> updatedMembers = teamDAO.getTeamMembersWithStatus(teamId);
                        manageTeamView.updateMembersList(updatedMembers);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "操作失败", "踢出成员失败，请检查日志。");
                    }
                });
            }).start();
        }
    }
    // ↑↑↑↑↑↑ 替换掉 V22.1 的 handleKickMember 方法 ↑↑↑↑↑↑


    // ↓↓↓↓↓↓ 替换掉 V22.2 的 handleDissolveTeam 方法 ↓↓↓↓↓↓
    /**
     * V35.0a 修正: 处理 "解散团队" 按钮点击事件 (添加通知逻辑)
     */
    private void handleDissolveTeam() {
        // (确认弹窗不变)
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("！！！解散团队确认！！！");
        alert.setHeaderText("【警告】您确定要解散团队 “" + teamToManage.getTeamName() + "” 吗？");
        alert.setContentText("此操作不可逆！所有成员关系将立即解除，团队将被永久删除！");
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.CANCEL);
        alert.initOwner(stage); // V35.0a 修正: 确保 initOwner
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            int teamId = teamToManage.getTeamId();
            String teamName = teamToManage.getTeamName(); // V35.0a: 获取团队名
            int leaderId = teamToManage.getLeaderId();   // V35.0a: 获取队长ID

            // V35.0a 新增: 在解散前获取成员列表
            List<Map.Entry<User, String>> membersToNotify = teamDAO.getTeamMembersWithStatus(teamId);

            new Thread(() -> {
                // (调用 DAO 解散团队 - 不变)
                boolean success = teamDAO.dissolveTeam(teamId);

                Platform.runLater(() -> {
                    if (success) {
                        // --- V35.0a 新增: 发送解散通知 ---
                        for (Map.Entry<User, String> entry : membersToNotify) {
                            User member = entry.getKey();
                            // 只通知非队长成员
                            if (member.getUserId() != leaderId) {
                                Notification notification = new Notification();
                                notification.setUserId(member.getUserId());
                                notification.setNotificationType("TEAM_DISSOLVED");
                                notification.setRelatedId(teamId); // 关联已删除的 teamId (可能无法跳转)
                                notification.setMessage("您所在的团队 [" + teamName + "] 已被队长解散。");
                                notification.setRead(false);

                                // 调用 NotificationDAO 添加通知 (忽略失败)
                                if (!notificationDAO.addNotification(notification)) {
                                    System.err.println("警告: 解散团队成功，但为 User ID: " + member.getUserId() + " 添加通知失败！");
                                }
                            }
                        }
                        // --- V35.0a 新增结束 ---

                        showAlert(Alert.AlertType.INFORMATION, "操作成功", "团队 “" + teamName + "” 已成功解散。");
                        stage.close(); // 关闭管理弹窗
                        // (MainController 会自动刷新 "我的团队" 列表)
                    } else {
                        showAlert(Alert.AlertType.ERROR, "操作失败", "解散团队失败，请检查数据库日志。");
                    }
                });
            }).start();
        }
    }
    // ↑↑↑↑↑↑ 替换掉 V22.2 的 handleDissolveTeam 方法 ↑↑↑↑↑↑

    /**
     * (V23.0 - V35.0a 未修改)
     */
    private String handleUploadSubmission() { /* ... (代码不变) ... */
        FileChooser fileChooser = new FileChooser(); fileChooser.setTitle("选择团队作品文件"); fileChooser.getExtensionFilters().addAll( new FileChooser.ExtensionFilter("压缩文件 (ZIP, RAR)", "*.zip", "*.rar"), new FileChooser.ExtensionFilter("PDF 文档", "*.pdf"), new FileChooser.ExtensionFilter("All Files", "*.*") ); File selectedFile = fileChooser.showOpenDialog(stage); if (selectedFile != null) { manageTeamView.getUploadSubmissionButton().setDisable(true); manageTeamView.getUploadSubmissionButton().setText("上传中..."); try { String targetFilePath = copyFileToSubmissionDir(selectedFile); boolean success = teamDAO.updateTeamSubmissionPath(teamToManage.getTeamId(), targetFilePath); if (success) { teamToManage.setSubmissionPath(targetFilePath); manageTeamView.updateSubmissionLabel(targetFilePath); showAlert(Alert.AlertType.INFORMATION, "上传成功", "团队作品已更新。"); manageTeamView.getUploadSubmissionButton().setDisable(false); manageTeamView.getUploadSubmissionButton().setText("上传/更新作品"); return targetFilePath; } else { showAlert(Alert.AlertType.ERROR, "上传失败", "更新数据库路径失败！"); } } catch (IOException e) { e.printStackTrace(); showAlert(Alert.AlertType.ERROR, "上传失败", "复制文件时发生 IO 错误！"); } finally { manageTeamView.getUploadSubmissionButton().setDisable(false); manageTeamView.getUploadSubmissionButton().setText("上传/更新作品"); } } return null;
    }

    /**
     * (V23.0 - V35.0a 未修改)
     */
    private String copyFileToSubmissionDir(File file) throws IOException { /* ... (代码不变) ... */
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")); String newFileName = String.format("team%d_%s_%s", teamToManage.getTeamId(), timestamp, file.getName() ); Path targetPath = Paths.get(SUBMISSION_DIR, newFileName); Files.copy(file.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING); return targetPath.toString();
    }

    /**
     * (V23.0 - V35.0a 未修改)
     */
    private void createSubmissionDirectory() { /* ... (代码不变) ... */
        try { Path path = Paths.get(SUBMISSION_DIR); if (!Files.exists(path)) { Files.createDirectories(path); System.out.println("团队作品文件夹已创建: " + SUBMISSION_DIR); } } catch (IOException e) { e.printStackTrace(); System.err.println("创建团队作品文件夹失败！"); }
    }


    /**
     * (V9.0 - V35.0a 未修改)
     */
    public VBox getViewRoot() {
        return manageTeamView.getRoot();
    }

    /**
     * (V9.0 - V35.0a 未修改)
     */
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(stage); // 确保 initOwner
        alert.showAndWait();
    }
}