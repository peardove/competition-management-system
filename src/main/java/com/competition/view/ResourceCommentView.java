package com.competition.view;

import com.competition.model.ResourceComment;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*; // <-- 引入 Region, Priority, VBox, HBox, BorderPane 等
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.format.DateTimeFormatter; // <-- 引入 dtf 所需的类
import java.util.List; // <-- V24.2 确认添加
/**
 * 资源评论和评分弹窗视图 (V24.1 修正版)
 *
 * 修正:
 * 1. 补全所有 import 语句 (java.time.format.DateTimeFormatter, javafx.scene.layout.Region)
 */
public class ResourceCommentView {

    private final BorderPane root;
    private final ListView<ResourceComment> commentListView;
    private final ObservableList<ResourceComment> commentData;
    private final ComboBox<Integer> ratingComboBox;
    private final TextArea commentTextArea;
    private final Button submitButton;

    // 日期时间格式化器
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ResourceCommentView() {
        root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setPrefSize(500, 600);

        // --- 1. 顶部：标题 ---
        Label titleLabel = new Label("评分与评论");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        BorderPane.setAlignment(titleLabel, Pos.CENTER);
        root.setTop(titleLabel);

        // --- 2. 中心：评论列表 ---
        commentData = FXCollections.observableArrayList();
        commentListView = new ListView<>();
        commentListView.setItems(commentData);

        // 自定义 ListView 的单元格显示
        commentListView.setCellFactory(param -> new ListCell<ResourceComment>() {
            @Override
            protected void updateItem(ResourceComment item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    // (VBox) 单元格布局
                    VBox cellBox = new VBox(5);
                    cellBox.setPadding(new Insets(5));

                    // (HBox) 顶部：用户名, 评分, 时间
                    HBox topBox = new HBox(10);
                    Label userLabel = new Label(item.getUsername());
                    userLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

                    // 评分
                    String ratingStr = (item.getRating() != null) ? " " + item.getRating() + " 星" : " (未评分)";
                    Label ratingLabel = new Label(ratingStr);
                    ratingLabel.setStyle("-fx-text-fill: #E67E22;"); // 橙色

                    // 占位符，把时间推到右边
                    Region spacer = new Region(); // <-- 'Region' 之前无法解析
                    HBox.setHgrow(spacer, Priority.ALWAYS); // <-- 'Priority' 之前无法解析

                    Label timeLabel = new Label(item.getCreatedAt().format(dtf)); // <-- 'dtf' 之前无法解析
                    timeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");

                    topBox.getChildren().addAll(userLabel, ratingLabel, spacer, timeLabel);

                    // 底部：评论内容
                    Label commentLabel = new Label(item.getCommentText());
                    commentLabel.setWrapText(true); // 自动换行

                    cellBox.getChildren().addAll(topBox, commentLabel);
                    setGraphic(cellBox);
                }
            }
        });
        root.setCenter(commentListView);

        // --- 3. 底部：提交区域 ---
        VBox bottomBox = new VBox(10);
        bottomBox.setPadding(new Insets(15, 0, 0, 0));
        bottomBox.setStyle("-fx-border-width: 1 0 0 0; -fx-border-color: #cccccc;");

        // 评分 HBox
        HBox ratingBox = new HBox(10);
        ratingBox.setAlignment(Pos.CENTER_LEFT);
        Label ratingSelectLabel = new Label("您的评分:");
        ratingComboBox = new ComboBox<>();
        ratingComboBox.setItems(FXCollections.observableArrayList(null, 1, 2, 3, 4, 5));
        ratingComboBox.setPromptText("可选");

        // 自定义 ComboBox 显示 "星"
        ratingComboBox.setCellFactory(param -> new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "不评分" : item + " 星");
            }
        });
        ratingComboBox.setButtonCell(new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "不评分" : item + " 星");
            }
        });

        ratingBox.getChildren().addAll(ratingSelectLabel, ratingComboBox);

        // 评论输入
        commentTextArea = new TextArea();
        commentTextArea.setPromptText("输入您的评论...");
        commentTextArea.setPrefHeight(80);

        // 提交按钮
        submitButton = new Button("提交评论");
        submitButton.setMaxWidth(Double.MAX_VALUE);

        bottomBox.getChildren().addAll(ratingBox, commentTextArea, submitButton);
        root.setBottom(bottomBox);
    }

    public BorderPane getRoot() {
        return root;
    }

    // --- Getters ---
    public Button getSubmitButton() {
        return submitButton;
    }

    public ComboBox<Integer> getRatingComboBox() {
        return ratingComboBox;
    }

   public TextArea getCommentTextArea() {
        return commentTextArea;
    }

    // --- 方法 ---
    /**
     * 用新数据刷新评论列表
     */
    public void refreshComments(List<ResourceComment> comments) {
        commentData.setAll(comments);
    }

    /**
     * 清空输入框
     */
    public void clearInputs() {
        ratingComboBox.setValue(null);
        commentTextArea.clear();
    }
}