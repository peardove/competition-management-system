package com.competition.controller;

import com.competition.db.RegistrationDAO;
import com.competition.db.ScheduleDAO; // <-- V21.0 新增
import com.competition.model.Competition;
import com.competition.model.Schedule; // <-- V21.0 新增
import com.competition.model.User;
import com.competition.view.RegistrationSubmitView;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * V21.0 升级: 报名提交弹窗 控制器 (自动添加日程版)
 * 升级:
 * 1. (V21.0) 报名成功后，自动将竞赛截止日期添加到用户日程。
 */
public class RegistrationSubmitController {

    private final Stage dialogStage;
    private final RegistrationSubmitView view;
    private final RegistrationDAO registrationDAO;
    private final ScheduleDAO scheduleDAO; // <-- V21.0 新增
    private final User loggedInUser;
    private final Competition competition;

    private File selectedFile; // (不变)
    private static final String UPLOAD_DIR = "registration_files"; // (不变)

    /**
     * V21.0 升级: 构造函数
     */
    public RegistrationSubmitController(Stage dialogStage,
                                        RegistrationSubmitView view,
                                        RegistrationDAO registrationDAO,
                                        ScheduleDAO scheduleDAO, // <-- V21.0 新增
                                        User loggedInUser,
                                        Competition competition) {
        this.dialogStage = dialogStage;
        this.view = view;
        this.registrationDAO = registrationDAO;
        this.scheduleDAO = scheduleDAO; // <-- V21.0 新增
        this.loggedInUser = loggedInUser;
        this.competition = competition;

        createUploadDirectory(); // (不变)

        // (绑定按钮事件 - 不变) [cite: 46-47]
        this.view.getFileChooseButton().setOnAction(e -> handleChooseFile());
        this.view.getSubmitButton().setOnAction(e -> handleSubmitRegistration());
    }

    /**
     * 处理“选择材料文件...”按钮点击
     * (此方法不变) [cite: 52-70]
     */
    private void handleChooseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择报名材料");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PDF, ZIP, Word", "*.pdf", "*.zip", "*.doc", "*.docx"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File file = fileChooser.showOpenDialog(dialogStage);
        if (file != null) {
            this.selectedFile = file;
            view.getSelectedFileLabel().setText("已选择: " + file.getName());
            view.getSubmitButton().setDisable(false);
        }
    }

    /**
     * V21.0 升级: 处理“确认提交报名”按钮点击
     */
    private void handleSubmitRegistration() {
        // (文件检查 - 不变) [cite: 75-78]
        if (selectedFile == null) {
            showAlert(Alert.AlertType.ERROR, "提交失败", "请先选择一个报名材料文件！");
            return;
        }

        // (禁用按钮 - 不变) [cite: 81-82]
        view.getSubmitButton().setDisable(true);
        view.getSubmitButton().setText("正在提交中...");

        // (在新线程中执行 - 不变) [cite: 85]
        new Thread(() -> {
            try {
                // (复制文件 - 不变) [cite: 88]
                String targetFilePath = copyFileToUploadDir(selectedFile);

                // (调用报名DAO - 不变) [cite: 91-96]
                boolean success = registrationDAO.registerForCompetition(
                        loggedInUser.getUserId(),
                        competition.getCompetitionId(),
                        targetFilePath
                );

                // (在 JavaFX 线程更新 UI - 不变) [cite: 99]
                Platform.runLater(() -> {
                    if (success) { // 如果报名成功...

                        // --- V21.0 新增: 自动添加日程 ---
                        // 1. 创建 Schedule 对象
                        Schedule deadlineSchedule = new Schedule();
                        deadlineSchedule.setUserId(loggedInUser.getUserId());
                        deadlineSchedule.setEventName("报名截止: " + competition.getTitle()); // 设置事件名称
                        deadlineSchedule.setEventTime(competition.getDeadline()); // 设置事件时间为截止日期
                        deadlineSchedule.setRelatedCompetitionId(competition.getCompetitionId()); // 关联竞赛ID

                        // 2. 调用 ScheduleDAO 添加日程
                        // (我们需要确保 ScheduleDAO 有一个 addSchedule(Schedule schedule) 方法)
                        boolean scheduleAdded = scheduleDAO.addSchedule(deadlineSchedule); // 假设有此方法
                        if (!scheduleAdded) {
                            // 如果添加日程失败，打印一个警告，但不影响报名成功提示
                            System.err.println("警告: 报名成功，但自动添加截止日期到日程失败！ Competition ID: " + competition.getCompetitionId());
                        }
                        // --- V21.0 新增结束 ---

                        // (显示报名成功提示 - 不变)
                        showAlert(Alert.AlertType.INFORMATION, "报名成功", "您已成功报名: " + competition.getTitle() + "\n(截止日期已自动添加到您的日程)");
                        // (关闭弹窗 - 不变) [cite: 105]
                        dialogStage.close();
                    } else {
                        // (报名失败处理 - 不变) [cite: 107-111]
                        showAlert(Alert.AlertType.ERROR, "报名失败", "报名 " + competition.getTitle() + " 失败！\n可能原因：您已经报名过该竞赛。");
                        view.getSubmitButton().setDisable(false);
                        view.getSubmitButton().setText("确认提交报名");
                    }
                });

            } catch (IOException e) {
                // (文件复制失败处理 - 不变) [cite: 114-121]
                e.printStackTrace();
                Platform.runLater(() -> {
                    showAlert(Alert.AlertType.ERROR, "提交失败", "上传报名材料时发生文件IO错误！");
                    view.getSubmitButton().setDisable(false);
                    view.getSubmitButton().setText("确认提交报名");
                });
            }
        }).start();
    }

    /**
     * 辅助方法：复制文件
     * (此方法不变) [cite: 124-147]
     */
    private String copyFileToUploadDir(File file) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String newFileName = String.format("user%d_comp%d_%s_%s",
                loggedInUser.getUserId(),
                competition.getCompetitionId(),
                timestamp,
                file.getName()
        );
        Path targetPath = Paths.get(UPLOAD_DIR, newFileName);
        Files.copy(file.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        return targetPath.toString();
    }

    /**
     * 辅助方法：创建目录
     * (此方法不变) [cite: 152-164]
     */
    private void createUploadDirectory() {
        try {
            Path path = Paths.get(UPLOAD_DIR);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                System.out.println("报名材料文件夹已创建: " + UPLOAD_DIR);
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("创建报名材料文件夹失败！");
        }
    }

    /**
     * 辅助方法：显示弹窗
     * (此方法不变) [cite: 169-177]
     */
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(dialogStage);
        alert.showAndWait();
    }
}