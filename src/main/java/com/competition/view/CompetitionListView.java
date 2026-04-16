package com.competition.view;

import com.competition.model.Competition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Callback;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Consumer;

/**
 * 竞赛列表视图 (V55.0 - 修复列宽拥挤/自适应)
 * <p>
 * 升级:
 * 1. (V55.0) 移除 CONSTRAINED_RESIZE_POLICY。
 * 2. (V55.0) 使用 setMinWidth 确保列宽不被挤压，并允许水平滚动条出现。
 */
public class CompetitionListView {

    private final VBox root;
    private final TableView<Competition> tableView;
    private final ObservableList<Competition> competitionData;

    private TableView<Competition> recommendationTableView;
    private ObservableList<Competition> recommendationData;

    private TableView<Competition> popularTableView;
    private ObservableList<Competition> popularData;

    private TextField searchField;
    private ComboBox<String> categoryFilter;
    private ComboBox<String> levelFilter;
    private Button filterButton;

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * (V55.0) 构造函数
     */
    public CompetitionListView(List<Competition> initialCompetitions,
                               List<Competition> recommendedCompetitions,
                               List<Competition> popularCompetitions,
                               Consumer<Competition> registrationHandler,
                               Consumer<Competition> detailViewHandler,
                               List<String> categories,
                               List<String> levels) {

        root = new VBox(10);
        root.setPadding(new Insets(10));

        // --- 1. 推荐板块 ---
        if (recommendedCompetitions != null && !recommendedCompetitions.isEmpty()) {
            recommendationData = FXCollections.observableArrayList(recommendedCompetitions);
            recommendationTableView = new TableView<>();
            recommendationTableView.setItems(recommendationData);
            recommendationTableView.setPrefHeight(150);

            // ↓↓↓↓↓↓ V55.0 移除 CONSTRAINED_RESIZE_POLICY ↓↓↓↓↓↓
            // recommendationTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            // ↑↑↑↑↑↑ V55.0 移除 CONSTRAINED_RESIZE_POLICY ↑↑↑↑↑↑

            TableColumn<Competition, String> recTitleCol = new TableColumn<>("竞赛标题");
            recTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
            recTitleCol.setMinWidth(250); // V55.0: 使用 MinWidth

            TableColumn<Competition, String> recCategoryCol = new TableColumn<>("类别");
            recCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
            recCategoryCol.setMinWidth(80); // V55.0: 使用 MinWidth

            TableColumn<Competition, LocalDateTime> recDeadlineCol = new TableColumn<>("截止日期");
            recDeadlineCol.setCellValueFactory(new PropertyValueFactory<>("deadline"));
            recDeadlineCol.setMinWidth(140); // V55.0: 使用 MinWidth
            recDeadlineCol.setCellFactory(createDeadlineHighlightCellFactory());

            TableColumn<Competition, Void> recActionCol = createActionColumn(registrationHandler, detailViewHandler);
            recActionCol.setMinWidth(150); // V55.0: 使用 MinWidth

            recommendationTableView.getColumns().addAll(recTitleCol, recCategoryCol, recDeadlineCol, recActionCol);

            TitledPane recommendationPane = new TitledPane("为你推荐 (基于你的专业和偏好)", recommendationTableView);
            recommendationPane.setCollapsible(true);
            recommendationPane.setExpanded(true);

            root.getChildren().add(recommendationPane);
        }

        // --- 2. 热门竞赛板块 ---
        if (popularCompetitions != null && !popularCompetitions.isEmpty()) {
            popularData = FXCollections.observableArrayList(popularCompetitions);
            popularTableView = new TableView<>();
            popularTableView.setItems(popularData);
            popularTableView.setPrefHeight(150);

            // ↓↓↓↓↓↓ V55.0 移除 CONSTRAINED_RESIZE_POLICY ↓↓↓↓↓↓
            // popularTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            // ↑↑↑↑↑↑ V55.0 移除 CONSTRAINED_RESIZE_POLICY ↑↑↑↑↑↑

            TableColumn<Competition, String> popTitleCol = new TableColumn<>("竞赛标题");
            popTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
            popTitleCol.setMinWidth(250); // V55.0: 使用 MinWidth

            TableColumn<Competition, String> popCategoryCol = new TableColumn<>("类别");
            popCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
            popCategoryCol.setMinWidth(80); // V55.0: 使用 MinWidth

            TableColumn<Competition, LocalDateTime> popDeadlineCol = new TableColumn<>("截止日期");
            popDeadlineCol.setCellValueFactory(new PropertyValueFactory<>("deadline"));
            popDeadlineCol.setMinWidth(140); // V55.0: 使用 MinWidth
            popDeadlineCol.setCellFactory(createDeadlineHighlightCellFactory());

            TableColumn<Competition, Void> popActionCol = createActionColumn(registrationHandler, detailViewHandler);
            popActionCol.setMinWidth(150); // V55.0: 使用 MinWidth

            popularTableView.getColumns().addAll(popTitleCol, popCategoryCol, popDeadlineCol, popActionCol);

            TitledPane popularPane = new TitledPane("热门竞赛 (按报名人数排行)", popularTableView);
            popularPane.setCollapsible(true);
            popularPane.setExpanded(true);

            root.getChildren().add(popularPane);
        }

        // --- 3. 添加分割线 ---
        if ((recommendedCompetitions != null && !recommendedCompetitions.isEmpty()) ||
                (popularCompetitions != null && !popularCompetitions.isEmpty())) {
            root.getChildren().add(new Separator());
        }

        // --- 4. "所有竞赛列表" 标题 (不变) ---
        Label titleLabel = new Label("所有竞赛列表");
        titleLabel.setFont(Font.font("Arial", 20));
        root.getChildren().add(titleLabel);

        // --- 5. 筛选/搜索 面板 (不变) ---
        if (categories != null && levels != null) {
            GridPane filterPane = new GridPane();
            // ... (GridPane 内容不变) ...
            filterPane.setHgap(10);
            filterPane.setVgap(10);
            filterPane.setAlignment(Pos.CENTER_LEFT);

            searchField = new TextField();
            searchField.setPromptText("按竞赛标题搜索...");
            searchField.setMinWidth(300);

            categoryFilter = new ComboBox<>();
            categoryFilter.setPromptText("所有类别");
            categoryFilter.getItems().add("所有类别");
            categoryFilter.getItems().addAll(categories);
            categoryFilter.getSelectionModel().selectFirst();

            levelFilter = new ComboBox<>();
            levelFilter.setPromptText("所有级别");
            levelFilter.getItems().add("所有级别");
            levelFilter.getItems().addAll(levels);
            levelFilter.getSelectionModel().selectFirst();

            filterButton = new Button("搜索 / 筛选");
            filterButton.setStyle("-fx-font-weight: bold;");

            filterPane.add(new Label("搜索:"), 0, 0);
            filterPane.add(searchField, 1, 0);
            filterPane.add(new Label("类别:"), 2, 0);
            filterPane.add(categoryFilter, 3, 0);
            filterPane.add(new Label("级别:"), 4, 0);
            filterPane.add(levelFilter, 5, 0);
            filterPane.add(filterButton, 6, 0);

            root.getChildren().add(filterPane);
        }

        // --- 6. "所有竞赛" 主表格 ---
        competitionData = FXCollections.observableArrayList(initialCompetitions);
        tableView = new TableView<>();
        tableView.setItems(competitionData);

        // ↓↓↓↓↓↓ V55.0 移除 CONSTRAINED_RESIZE_POLICY ↓↓↓↓↓↓
        // tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        // ↑↑↑↑↑↑ V55.0 移除 CONSTRAINED_RESIZE_POLICY ↑↑↑↑↑↑

        TableColumn<Competition, String> titleCol = new TableColumn<>("竞赛标题");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setMinWidth(250); // V55.0: 使用 MinWidth

        TableColumn<Competition, String> categoryCol = new TableColumn<>("类别");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryCol.setMinWidth(80); // V55.0: 使用 MinWidth

        TableColumn<Competition, String> levelCol = new TableColumn<>("级别");
        levelCol.setCellValueFactory(new PropertyValueFactory<>("level"));
        levelCol.setMinWidth(80); // V55.0: 使用 MinWidth

        TableColumn<Competition, String> organizerCol = new TableColumn<>("主办方");
        organizerCol.setCellValueFactory(new PropertyValueFactory<>("organizer"));
        organizerCol.setMinWidth(150); // V55.0: 使用 MinWidth

        TableColumn<Competition, LocalDateTime> deadlineCol = new TableColumn<>("截止日期");
        deadlineCol.setCellValueFactory(new PropertyValueFactory<>("deadline"));
        deadlineCol.setMinWidth(140); // V55.0: 使用 MinWidth
        deadlineCol.setCellFactory(createDeadlineHighlightCellFactory());

        TableColumn<Competition, Void> actionCol = createActionColumn(registrationHandler, detailViewHandler);
        actionCol.setMinWidth(150); // V55.0: 使用 MinWidth

        tableView.getColumns().addAll(titleCol, categoryCol, levelCol, organizerCol, deadlineCol, actionCol);

        root.getChildren().add(tableView);
    }

    public VBox getRoot() {
        return root;
    }

    /**
     * V36.0 升级: (不变)
     */
    private TableColumn<Competition, Void> createActionColumn(
            Consumer<Competition> registrationHandler,
            Consumer<Competition> detailViewHandler) {

        TableColumn<Competition, Void> actionCol = new TableColumn<>("操作");
        actionCol.setPrefWidth(150); // V55.0: 保留 PrefWidth

        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button detailButton = new Button("详情");
            private final Button registerButton = new Button("报名");
            private final HBox buttonBox = new HBox(5);

            {
                buttonBox.getChildren().addAll(detailButton, registerButton);
                buttonBox.setAlignment(Pos.CENTER);

                detailButton.setOnAction(event -> {
                    Competition competition = getTableView().getItems().get(getIndex());
                    if (competition != null) {
                        detailViewHandler.accept(competition);
                    }
                });

                registerButton.setOnAction(event -> {
                    Competition competition = getTableView().getItems().get(getIndex());
                    if (competition != null) {
                        registrationHandler.accept(competition);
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
        return actionCol;
    }


    /**
     * V32.1 辅助方法 (不变)
     */
    private Callback<TableColumn<Competition, LocalDateTime>, TableCell<Competition, LocalDateTime>> createDeadlineHighlightCellFactory() {
        // ... (方法体不变) ...
        return column -> {
            return new TableCell<Competition, LocalDateTime>() {
                @Override
                protected void updateItem(LocalDateTime item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item.format(dtf));
                        LocalDateTime now = LocalDateTime.now();
                        if (item.isAfter(now) && ChronoUnit.DAYS.between(now, item) < 7) {
                            setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                        } else {
                            setStyle("");
                        }
                    }
                }
            };
        };
    }

    // --- Getters 和 数据更新方法 (不变) ---
    public TextField getSearchField() { return searchField; }
    public ComboBox<String> getCategoryFilter() { return categoryFilter; }
    public ComboBox<String> getLevelFilter() { return levelFilter; }
    public Button getFilterButton() { return filterButton; }

    public void updateCompetitionData(List<Competition> newCompetitions) {
        competitionData.clear();
        competitionData.addAll(newCompetitions);
    }
}