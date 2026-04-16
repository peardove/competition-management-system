package com.competition.view;

import com.competition.model.Notification;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer; // 用于 "标记已读" 指令
import java.util.function.Supplier; // 用于 "全部已读" 指令
import javafx.scene.layout.Region;

/**
 * (V35.0c 新增)
 * 通知列表弹窗 (View)
 */
public class NotificationListView {

    private final BorderPane root;
    private final ListView<Notification> notificationListView;
    private final ObservableList<Notification> notificationData;
    private final Button markAllReadButton;

    // 日期时间格式化器
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * 构造函数
     * @param initialNotifications 初始加载的通知列表
     * @param markOneReadHandler   处理“标记单个已读”的指令 (接收 Notification 对象)
     * @param markAllReadHandler   处理“全部标记已读”的指令 (返回 Void)
     */
    public NotificationListView(List<Notification> initialNotifications,
                                Consumer<Notification> markOneReadHandler,
                                Supplier<Void> markAllReadHandler) {
        root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setPrefSize(550, 450); // 弹窗大小

        // --- 1. 顶部：标题 和 "全部已读" 按钮 ---
        Label titleLabel = new Label("我的通知");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        markAllReadButton = new Button("全部标记已读");
        markAllReadButton.setOnAction(e -> markAllReadHandler.get()); // 绑定指令

        HBox topBox = new HBox(10);
        topBox.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region(); // 占位符
        HBox.setHgrow(spacer, Priority.ALWAYS); // 推开按钮
        topBox.getChildren().addAll(titleLabel, spacer, markAllReadButton);
        root.setTop(topBox);
        BorderPane.setMargin(topBox, new Insets(0, 0, 10, 0)); // 加点下边距

        // --- 2. 中心：通知列表 ---
        notificationData = FXCollections.observableArrayList(initialNotifications);
        notificationListView = new ListView<>();
        notificationListView.setItems(notificationData);

        // 自定义 ListView 单元格显示
        notificationListView.setCellFactory(param -> new ListCell<Notification>() {
            private final Button markReadButton = new Button("标记已读");
            {
                markReadButton.setOnAction(event -> {
                    Notification notification = getItem();
                    if (notification != null && !notification.isRead()) {
                        markOneReadHandler.accept(notification); // 执行指令
                    }
                });
            }

            @Override
            protected void updateItem(Notification item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle(""); // 清空样式
                } else {
                    // (VBox) 单元格布局
                    VBox cellBox = new VBox(5);
                    cellBox.setPadding(new Insets(8));

                    // (HBox) 顶部：消息内容, 时间, 标记已读按钮
                    HBox topContentBox = new HBox(10);
                    Label messageLabel = new Label(item.getMessage());
                    messageLabel.setWrapText(true);
                    HBox.setHgrow(messageLabel, Priority.ALWAYS); // 让消息占据主要空间

                    Label timeLabel = new Label(item.getCreatedAt().format(dtf));
                    timeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");
                    timeLabel.setMinWidth(Control.USE_PREF_SIZE); // 防止时间被压缩

                    topContentBox.getChildren().addAll(messageLabel, timeLabel);

                    // 如果未读，显示"标记已读"按钮
                    if (!item.isRead()) {
                        topContentBox.getChildren().add(markReadButton);
                        // (可选) 给未读消息加粗或其他样式
                        setStyle("-fx-font-weight: bold;");
                    } else {
                        // (可选) 给已读消息降低透明度或改变背景色
                        setStyle("-fx-opacity: 0.7;");
                        // setStyle("-fx-background-color: #f8f9fa;"); // 浅灰色背景
                    }

                    cellBox.getChildren().add(topContentBox);
                    setGraphic(cellBox);
                }
            }
        });
        root.setCenter(notificationListView);
    }

    public BorderPane getRoot() {
        return root;
    }

    /**
     * 用新数据刷新通知列表
     */
    public void refreshNotifications(List<Notification> notifications) {
        notificationData.setAll(notifications);
        // (可选) 根据新列表判断是否禁用 "全部已读" 按钮
        boolean hasUnread = notifications.stream().anyMatch(n -> !n.isRead());
        markAllReadButton.setDisable(!hasUnread);
    }

    // 不需要提供按钮的 Getter，因为逻辑在 Controller
}