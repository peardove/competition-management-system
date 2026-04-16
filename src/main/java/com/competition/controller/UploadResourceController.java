package com.competition.controller;

import com.competition.db.ResourceDAO;
import com.competition.model.Resource;
import com.competition.model.User;
import com.competition.view.UploadResourceView;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID; // <-- V30.0 新增: 导入 UUID

/**
 * 上传资源界面的控制器 (Controller)
 * <p>
 * V30.0 升级:
 * 1. handleUpload() 中添加 UUID 逻辑，防止文件覆盖。
 */
public class UploadResourceController {

    private final UploadResourceView uploadView;
    private final ResourceDAO resourceDAO;
    private final User currentUser;
    private final Stage stage;

    private static final String UPLOAD_DIRECTORY = "uploaded_files";

    public UploadResourceController(Stage stage, UploadResourceView uploadView, ResourceDAO resourceDAO, User currentUser) {
        this.stage = stage;
        this.uploadView = uploadView;
        this.resourceDAO = resourceDAO;
        this.currentUser = currentUser;

        this.uploadView.getChooseFileButton().setOnAction(event -> handleChooseFile());
        this.uploadView.getUploadButton().setOnAction(event -> handleUpload());

        createUploadDirectoryIfNotExists();
    }

    /**
     * (V10.0 不变) 处理“浏览...”按钮点击事件
     */
    private void handleChooseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择要上传的文件");
        File selectedFile = fileChooser.showOpenDialog(stage);
        uploadView.setSelectedFile(selectedFile);
    }

    /**
     * (V30.0 升级) 处理“确认上传”按钮点击事件
     */
    private void handleUpload() {
        Label messageLabel = uploadView.getMessageLabel();
        messageLabel.setText("");

        // 1. 获取用户输入 (不变)
        String title = uploadView.getTitleField().getText();
        String description = uploadView.getDescriptionArea().getText();
        File selectedFile = uploadView.getSelectedFile();

        // 2. 输入验证 (不变)
        if (title.isEmpty()) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("资源标题不能为空!");
            return;
        }
        if (selectedFile == null) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("请选择要上传的文件!");
            return;
        }

        // 3. 执行文件复制和数据库插入 (在新线程中)
        new Thread(() -> {
            try {
                // --- V30.0 修改: 文件名处理 ---
                // 3.1 获取原始文件名
                String originalFilename = selectedFile.getName();

                // 3.2 生成 UUID
                String uuid = UUID.randomUUID().toString();

                // 3.3 构建新的唯一文件名: [UUID]_[原始文件名]
                String uniqueFilename = uuid + "_" + originalFilename;

                // 3.4 定义目标文件路径 (使用新的唯一文件名)
                Path destinationPath = Paths.get(UPLOAD_DIRECTORY, uniqueFilename);
                // --- V30.0 修改结束 ---

                // 3.5 复制文件! (现在目标路径永远是唯一的，REPLACE_EXISTING 选项其实不再必要，但保留也无妨)
                Files.copy(selectedFile.toPath(), destinationPath, StandardCopyOption.REPLACE_EXISTING);

                // 3.6 创建 Resource 对象 ("篮子")
                Resource newResource = new Resource();
                newResource.setTitle(title);
                newResource.setDescription(description);
                // 关键：存储的是【带 UUID 的】相对路径！
                newResource.setFilePath(destinationPath.toString());
                newResource.setUploaderId(currentUser.getUserId());
                // uploadAt 让 DAO 自动生成 (V25.1 DAO 已修复)

                // 3.7 调用 DAO 添加数据库记录
                boolean dbSuccess = resourceDAO.addResource(newResource);

                // 3.8 在 JavaFX 线程更新 UI
                Platform.runLater(() -> {
                    if (dbSuccess) {
                        showAlert(Alert.AlertType.INFORMATION, "上传成功", "资源 '" + title + "' 已成功上传！");
                        stage.close(); // 关闭弹窗
                    } else {
                        messageLabel.setStyle("-fx-text-fill: red;");
                        messageLabel.setText("上传失败：无法保存到数据库！");
                        // (可选) 如果数据库失败，删除已复制的文件
                        try { Files.deleteIfExists(destinationPath); } catch (IOException ioex) { ioex.printStackTrace(); }
                    }
                });

            } catch (IOException e) {
                // 文件复制失败
                e.printStackTrace();
                Platform.runLater(() -> {
                    messageLabel.setStyle("-fx-text-fill: red;");
                    messageLabel.setText("上传失败：文件复制出错！");
                });
            } catch (Exception e) {
                // 其他未知错误
                e.printStackTrace();
                Platform.runLater(() -> {
                    messageLabel.setStyle("-fx-text-fill: red;");
                    messageLabel.setText("上传失败：发生未知错误！");
                });
            }
        }).start();
    }

    /**
     * (V10.0 不变) 辅助方法：检查上传目录是否存在
     */
    private void createUploadDirectoryIfNotExists() {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIRECTORY);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                System.out.println("创建上传目录: " + uploadPath.toAbsolutePath());
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "严重错误", "无法创建文件上传目录！");
        }
    }

    /**
     * (V10.0 不变) 显示弹窗的辅助方法
     */
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}