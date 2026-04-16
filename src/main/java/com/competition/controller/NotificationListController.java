package com.competition.controller;

import com.competition.db.NotificationDAO;
import com.competition.model.Notification;
import com.competition.model.User;
import com.competition.view.NotificationListView;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.util.List;
import java.lang.Runnable;

/**
 * (V35.0e 修正版)
 * 通知列表弹窗 (Controller)
 * 修正:
 * 1. 添加 setView() 方法
 * 2. 构造函数不再接收 View
 * 3. refreshNotificationList 添加 null 检查
 */
public class NotificationListController {

    private final Stage stage;
    // V35.0e 修正: view 不再是 final，将在外部设置
    private NotificationListView view;
    private final NotificationDAO notificationDAO;
    private final User user;
    private final Runnable onListUpdatedCallback;

    /**
     * V35.0e 构造函数修正
     */
    public NotificationListController(Stage stage,
                                      // NotificationListView view, // <-- V35.0e 移除
                                      NotificationDAO notificationDAO,
                                      User user,
                                      Runnable onListUpdatedCallback) {
        this.stage = stage;
        // this.view = view; // <-- V35.0e 移除
        this.notificationDAO = notificationDAO;
        this.user = user;
        this.onListUpdatedCallback = onListUpdatedCallback;

        this.stage.setOnHidden(e -> {
            if (this.onListUpdatedCallback != null) {
                this.onListUpdatedCallback.run();
            }
        });
    }

    // --- V35.0e 新增: Setter 方法 ---
    /**
     * V35.0e 新增: 用于 MainController 设置 View 引用
     */
    public void setView(NotificationListView view) {
        this.view = view;
    }
    // --- V35.0e 新增结束 ---


    /**
     * (供 View 调用) 处理“标记单个已读”
     */
    public void handleMarkOneRead(Notification notification) {
        new Thread(() -> {
            boolean success = notificationDAO.markNotificationAsRead(notification.getNotificationId());
            if (success) {
                Platform.runLater(this::refreshNotificationList);
            }
        }).start();
    }

    /**
     * (供 View 调用) 处理“全部标记已读”
     */
    public Void handleMarkAllRead() {
        new Thread(() -> {
            int updatedCount = notificationDAO.markAllNotificationsAsRead(user.getUserId());
            if (updatedCount >= 0) {
                Platform.runLater(this::refreshNotificationList);
            }
        }).start();
        return null;
    }

    /**
     * (私有) 重新从 DAO 加载【所有】通知并更新 View
     */
    private void refreshNotificationList() {
        // V35.0e 修正: 添加 null 检查
        if (view == null) {
            System.err.println("错误: NotificationListController 中的 view 引用为 null，无法刷新列表！");
            return;
        }

        new Thread(() -> {
            List<Notification> allNotifications = notificationDAO.getAllNotificationsByUserId(user.getUserId());
            Platform.runLater(() -> {
                // V35.0e 修正: 再次检查 view 是否为 null (理论上不会，但更安全)
                if (view != null) {
                    view.refreshNotifications(allNotifications); // <-- 现在 view 不应为 null
                    // (触发回调不变)
                    if (onListUpdatedCallback != null) {
                        onListUpdatedCallback.run();
                    }
                }
            });
        }).start();
    }
}