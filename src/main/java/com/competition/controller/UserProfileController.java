package com.competition.controller;

import com.competition.app.MainApp;
import com.competition.db.ResourceDAO;
import com.competition.db.UserDAO;
import com.competition.model.Resource;
import com.competition.model.User;
import com.competition.view.UserProfileView;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List; // V48.0: 确保 List 被导入

/**
 * V48.1 升级: 个人中心控制器 (修复收藏列获取)
 * <p>
 * 升级:
 * 1. (V48.1) initializeFavorites() 使用 view.getFavoritesActionColumn() 获取列。
 */
public class UserProfileController {

    private final UserProfileView view;
    private final UserDAO userDAO;
    private final ResourceDAO resourceDAO;
    private final User loggedInUser;
    private final MainApp mainApp;

    /**
     * V47.1 构造函数 (不变)
     */
    public UserProfileController(MainApp mainApp, UserProfileView view, UserDAO userDAO, User loggedInUser) {
        this.mainApp = mainApp;
        this.view = view;
        this.userDAO = userDAO;
        this.resourceDAO = new ResourceDAO();
        this.loggedInUser = loggedInUser;

        // 绑定按钮
        this.view.getSaveProfileButton().setOnAction(e -> handleSaveProfile());
        this.view.getChangePasswordButton().setOnAction(e -> handleChangePassword());
        this.view.getLogoutButton().setOnAction(e -> handleLogout());

        initializeFavorites();
    }

    // ↓↓↓↓↓↓ V48.1 升级: 修改 initializeFavorites 方法 ↓↓↓↓↓↓
    /**
     * V48.1 升级: 初始化"我的收藏"表格数据和按钮 (使用 Getter 获取列)
     */
    private void initializeFavorites() {
        // 1. 获取收藏列表数据 (不变)
        List<Resource> favorites = resourceDAO.getFavoriteResources(loggedInUser.getUserId());
        view.getFavoritesData().setAll(favorites);

        // 2. (V48.1 升级) 获取操作列 (使用 View 提供的 Getter)
        TableColumn<Resource, Void> actionCol = view.getFavoritesActionColumn(); // <-- V48.1 修改

        // 3. 设置 CellFactory 来创建按钮 (不变)
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button downloadButton = new Button("下载");
            private final Button unfavoriteButton = new Button("取消收藏");
            private final HBox buttonBox = new HBox(5, downloadButton, unfavoriteButton);

            {
                buttonBox.setAlignment(Pos.CENTER);
                unfavoriteButton.setStyle("-fx-text-fill: red;");

                downloadButton.setOnAction(event -> {
                    Resource resource = getTableView().getItems().get(getIndex());
                    if (resource != null) {
                        handleDownloadFavorite(resource);
                    }
                });

                unfavoriteButton.setOnAction(event -> {
                    Resource resource = getTableView().getItems().get(getIndex());
                    if (resource != null) {
                        handleUnfavorite(resource);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttonBox);
                }
            }
        });
    }
    // ↑↑↑↑↑↑ V48.1 升级: 修改 initializeFavorites 方法 ↑↑↑↑↑↑


    /**
     * V14.1 升级: 处理“保存个人信息”按钮点击事件 (不变)
     */
    private void handleSaveProfile() {
        // ... (方法体不变) ...
        String studentId = view.getStudentIdField().getText();
        String major = view.getMajorCombo().getValue();
        String preferences = view.getPreferencesCombo().getValue();
        String grade = view.getGradeField().getText();
        String history = view.getHistoryArea().getText();
        if ("未设置".equals(major)) { major = null; }
        if ("未设置".equals(preferences)) { preferences = null; }
        loggedInUser.setStudentId(studentId);
        loggedInUser.setMajor(major);
        loggedInUser.setGrade(grade);
        loggedInUser.setPreferences(preferences);
        loggedInUser.setHistory(history);
        boolean success = userDAO.updateUser(loggedInUser);
        if (success) { showAlert(Alert.AlertType.INFORMATION, "保存成功", "您的个人信息已更新。"); }
        else { showAlert(Alert.AlertType.ERROR, "保存失败", "更新数据库时发生错误，请重试。"); }
    }

    /**
     * 处理“确认修改密码”按钮点击事件 (不变)
     */
    private void handleChangePassword() {
        // ... (方法体不变) ...
        Label statusLabel = view.getPasswordStatusLabel();
        String oldPass = view.getOldPasswordField().getText();
        String newPass = view.getNewPasswordField().getText();
        String confirmPass = view.getConfirmPasswordField().getText();
        statusLabel.setStyle("-fx-text-fill: red;");
        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) { statusLabel.setText("错误：所有字段均不能为空！"); return; }
        if (!loggedInUser.getPassword().equals(oldPass)) { statusLabel.setText("错误：旧密码不正确！"); return; }
        if (!newPass.equals(confirmPass)) { statusLabel.setText("错误：新密码两次输入不一致！"); return; }
        if (newPass.equals(oldPass)) { statusLabel.setText("提示：新密码不能与旧密码相同。"); return; }
        boolean success = userDAO.updatePassword(loggedInUser.getUserId(), newPass);
        if (success) {
            loggedInUser.setPassword(newPass);
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("密码修改成功！");
            view.getOldPasswordField().clear();
            view.getNewPasswordField().clear();
            view.getConfirmPasswordField().clear();
        } else {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("错误：数据库更新失败！");
        }
    }

    /**
     * V47.0 新增: 处理“退出登录”按钮点击事件 (不变)
     */
    private void handleLogout() {
        // ... (方法体不变) ...
        mainApp.showLoginScreen();
    }

    /**
     * V48.0 新增: 处理"我的收藏"中的"下载"按钮点击事件 (不变)
     */
    private void handleDownloadFavorite(Resource resource) {
        // ... (方法体不变) ...
        Path sourcePath = Paths.get(resource.getFilePath());
        if (!Files.exists(sourcePath)) {
            showAlert(Alert.AlertType.ERROR, "下载失败", "错误：源文件不存在！\n路径: " + sourcePath.toAbsolutePath());
            return;
        }
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("保存资源文件");
        fileChooser.setInitialFileName(sourcePath.getFileName().toString());
        Stage currentStage = (Stage) view.getRoot().getScene().getWindow();
        File destinationFile = fileChooser.showSaveDialog(currentStage);
        if (destinationFile != null) {
            new Thread(() -> {
                try {
                    Files.copy(sourcePath, destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    Platform.runLater(() -> {
                        showAlert(Alert.AlertType.INFORMATION, "下载成功",
                                "文件已成功保存到:\n" + destinationFile.getAbsolutePath());
                    });
                } catch (IOException e) {
                    e.printStackTrace();
                    Platform.runLater(() -> showAlert(Alert.AlertType.ERROR, "下载失败", "文件复制时发生错误！"));
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> showAlert(Alert.AlertType.ERROR, "下载失败", "发生未知错误！"));
                }
            }).start();
        }
    }

    /**
     * V48.0 新增: 处理"我的收藏"中的"取消收藏"按钮点击事件 (不变)
     */
    private void handleUnfavorite(Resource resource) {
        // ... (方法体不变) ...
        int userId = loggedInUser.getUserId();
        int resourceId = resource.getResourceId();
        new Thread(() -> {
            boolean success = resourceDAO.removeFavorite(userId, resourceId);
            Platform.runLater(() -> {
                if (success) {
                    view.getFavoritesData().remove(resource);
                    showAlert(Alert.AlertType.INFORMATION, "成功", "已取消收藏: " + resource.getTitle());
                } else {
                    showAlert(Alert.AlertType.ERROR, "失败", "取消收藏失败，请重试。");
                }
            });
        }).start();
    }

    /**
     * V14.1 升级: 辅助方法：显示弹窗 (不变)
     */
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        // ... (方法体不变) ...
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        if (view.getRoot().getScene() != null) {
            alert.initOwner(view.getRoot().getScene().getWindow());
        }
        alert.showAndWait();
    }
}