package com.competition.view;

import com.competition.model.Resource;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 资源中心界面的视图 (View)
 * <p>
 * V55.0 升级:
 * 1. (V55.0) 移除 CONSTRAINED_RESIZE_POLICY。
 * 2. (V55.0) 使用 setMinWidth 确保列宽不被挤压。
 */
public class ResourceView {

    private final VBox root;
    private final TableView<Resource> resourceTable;
    private final ObservableList<Resource> resourceData;
    private final Button uploadButton;

    // --- V25.0 控件 ---
    private final TextField searchField;
    private final Button searchButton;

    /**
     * (V55.0 构造函数升级)
     */
    public ResourceView(List<Resource> resources,
                        Consumer<Resource> downloadHandler,
                        Supplier<Void> uploadHandler,
                        Consumer<Resource> commentHandler,
                        Consumer<Resource> shareHandler,
                        Consumer<Resource> favoriteHandler) {

        root = new VBox(10);
        root.setPadding(new Insets(15));

        // --- 1. (V25.0) 标题、搜索、上传 (不变) ---
        Label titleLabel = new Label("资源中心");
        titleLabel.setFont(Font.font("Arial", 20));

        uploadButton = new Button("上传新资源");
        uploadButton.setOnAction(event -> uploadHandler.get());

        searchField = new TextField();
        searchField.setPromptText("搜标题/描述/上传者");
        searchField.setPrefWidth(200);
        searchButton = new Button("搜索");

        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        Label spacer = new Label();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        headerBox.getChildren().addAll(titleLabel, searchField, searchButton, spacer, uploadButton);

        // --- 2. 资源表格 (V55.0 升级: 移除策略) ---
        resourceData = FXCollections.observableArrayList(resources);
        resourceTable = new TableView<>();
        resourceTable.setItems(resourceData);
        resourceTable.setPrefHeight(400);

        // ↓↓↓↓↓↓ V55.0 移除 CONSTRAINED_RESIZE_POLICY ↓↓↓↓↓↓
        // resourceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        // ↑↑↑↑↑↑ V55.0 移除 CONSTRAINED_RESIZE_POLICY ↑↑↑↑↑↑

        // --- 表格列 (V55.0 升级: 使用 MinWidth) ---
        TableColumn<Resource, String> titleCol = new TableColumn<>("标题");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setMinWidth(150); // V55.0: 使用 MinWidth

        TableColumn<Resource, String> descriptionCol = new TableColumn<>("描述");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descriptionCol.setMinWidth(150); // V55.0: 使用 MinWidth

        TableColumn<Resource, String> uploaderCol = new TableColumn<>("上传者");
        uploaderCol.setCellValueFactory(new PropertyValueFactory<>("uploaderName"));
        uploaderCol.setMinWidth(80); // V55.0: 使用 MinWidth

        TableColumn<Resource, Double> ratingAvgCol = new TableColumn<>("平均分");
        ratingAvgCol.setCellValueFactory(new PropertyValueFactory<>("ratingAvg"));
        ratingAvgCol.setMinWidth(80); // V55.0: 使用 MinWidth
        ratingAvgCol.setCellFactory(col -> new TableCell<Resource, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else {
                    if (item == null || item == 0.0) {
                        setText("N/A");
                    } else {
                        setText(String.format("%.2f", item));
                    }
                }
            }
        });

        TableColumn<Resource, Integer> ratingCountCol = new TableColumn<>("评分人数");
        ratingCountCol.setCellValueFactory(new PropertyValueFactory<>("ratingCount"));
        ratingCountCol.setMinWidth(80); // V55.0: 使用 MinWidth
        ratingCountCol.setCellFactory(col -> new TableCell<Resource, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else {
                    if (item == null) {
                        setText("0 人");
                    } else {
                        setText(item + " 人");
                    }
                }
            }
        });

        TableColumn<Resource, LocalDateTime> uploadTimeCol = new TableColumn<>("上传时间");
        uploadTimeCol.setCellValueFactory(new PropertyValueFactory<>("uploadAt"));
        uploadTimeCol.setMinWidth(140); // V55.0: 使用 MinWidth

        // --- V28.0 修改: 操作列 (不变) ---
        TableColumn<Resource, Void> actionCol = new TableColumn<>("操作");
        actionCol.setMinWidth(320); // V55.0: 使用 MinWidth，留出足够的空间
        actionCol.setCellFactory(param -> new TableCell<>() {
            // ... (按钮创建和事件绑定不变) ...
            private final Button downloadBtn = new Button("下载");
            private final Button commentBtn = new Button("查看/评论");
            private final Button shareBtn = new Button("分享");
            private final Button favoriteBtn = new Button("收藏");
            private final HBox btnBox = new HBox(5, downloadBtn, commentBtn, shareBtn, favoriteBtn);

            {
                downloadBtn.setOnAction(event -> {
                    Resource resource = getTableView().getItems().get(getIndex());
                    downloadHandler.accept(resource);
                });
                commentBtn.setOnAction(event -> {
                    Resource resource = getTableView().getItems().get(getIndex());
                    commentHandler.accept(resource);
                });
                shareBtn.setOnAction(event -> {
                    Resource resource = getTableView().getItems().get(getIndex());
                    shareHandler.accept(resource);
                });
                favoriteBtn.setOnAction(event -> {
                    Resource resource = getTableView().getItems().get(getIndex());
                    favoriteHandler.accept(resource);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Resource resource = getTableView().getItems().get(getIndex());
                    if (resource.isFavorited()) {
                        favoriteBtn.setText("取消收藏");
                    } else {
                        favoriteBtn.setText("收藏");
                    }
                    setGraphic(btnBox);
                }
            }
        });

        resourceTable.getColumns().addAll(
                titleCol, descriptionCol,
                ratingAvgCol, ratingCountCol,
                uploaderCol, uploadTimeCol, actionCol
        );

        // --- 3. 将所有控件添加到根布局 (不变) ---
        root.getChildren().addAll(headerBox, resourceTable);
    }

    public VBox getRoot() {
        return root;
    }

    public void refreshTable(List<Resource> updatedResources) {
        resourceData.setAll(updatedResources);
    }

    public TextField getSearchField() {
        return searchField;
    }

    public Button getSearchButton() {
        return searchButton;
    }
}