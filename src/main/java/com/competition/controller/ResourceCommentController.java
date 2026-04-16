package com.competition.controller;

import com.competition.db.ResourceDAO;
import com.competition.model.Resource;
import com.competition.model.ResourceComment;
import com.competition.model.User;
import com.competition.view.ResourceCommentView;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.util.List;

/**
 * 资源评论弹窗的控制器 (V24.0 新增)
 */
public class ResourceCommentController {

    private final Stage stage;
    private final ResourceCommentView view;
    private final ResourceDAO resourceDAO;
    private final Resource resource; // 正在评论的资源
    private final User user;         // 当前登录的用户

    public ResourceCommentController(Stage stage, ResourceCommentView view, ResourceDAO resourceDAO, Resource resource, User user) {
        this.stage = stage;
        this.view = view;
        this.resourceDAO = resourceDAO;
        this.resource = resource;
        this.user = user;

        // 绑定提交按钮
        this.view.getSubmitButton().setOnAction(e -> handleSubmit());

        // 初始化
        loadComments();
    }

    /**
     * (私有) 从 DAO 加载评论并显示在 View 中
     */
    private void loadComments() {
        // 在新线程中加载
        new Thread(() -> {
            List<ResourceComment> comments = resourceDAO.getCommentsByResourceId(resource.getResourceId());
            // 在 JavaFX 线程更新 UI
            Platform.runLater(() -> {
                view.refreshComments(comments);
            });
        }).start();
    }

    /**
     * (私有) 处理提交按钮点击
     */
    private void handleSubmit() {
        Integer rating = view.getRatingComboBox().getValue();
        String commentText = view.getCommentTextArea().getText().trim();

        // 校验 (必须至少有评分或评论)
        if (rating == null && commentText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "提交失败", "请至少输入评分或评论内容。");
            return;
        }

        // 禁用按钮，防止重复提交
        view.getSubmitButton().setDisable(true);
        view.getSubmitButton().setText("提交中...");

        // 在新线程中执行数据库操作
        new Thread(() -> {
            boolean success = resourceDAO.addCommentAndRating(
                    resource.getResourceId(),
                    user.getUserId(),
                    rating,
                    commentText
            );

            // 在 JavaFX 线程更新 UI
            Platform.runLater(() -> {
                // 恢复按钮
                view.getSubmitButton().setDisable(false);
                view.getSubmitButton().setText("提交评论");

                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "提交成功", "您的评论已发布！");
                    view.clearInputs(); // 清空输入框
                    loadComments();     // 重新加载评论列表
                    // (此时弹窗不关闭，用户可以继续看)
                } else {
                    showAlert(Alert.AlertType.ERROR, "提交失败", "数据库操作失败，请检查日志。");
                }
            });
        }).start();
    }

    /**
     * (私有) 显示弹窗
     */
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(stage); // 确保弹窗在最前
        alert.showAndWait();
    }
}