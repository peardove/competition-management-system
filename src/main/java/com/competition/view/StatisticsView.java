package com.competition.view;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.Map;

/**
 * V43.0 升级: 统计分析界面的视图 (个人统计版)
 * <p>
 * 升级:
 * 1. (V43.0) 构造函数接收 personalStats Map
 * 2. (V43.0) 新增 createPersonalStatsGrid() 辅助方法
 * 3. (V43.0) 在基础统计下方添加个人统计 GridPane
 */
public class StatisticsView {

    private final VBox root;

    /**
     * V43.0 升级: 构造函数
     * @param basicStats          基础统计
     * @param personalStats       个人统计
     * @param popularityMap       竞赛热度 (用于柱状图)
     * @param typeDistributionMap 类型分布 (用于饼图)
     * @param majorParticipationMap 专业统计 (用于柱状图)
     */
    public StatisticsView(Map<String, Integer> basicStats,
                          Map<String, Integer> personalStats,
                          Map<String, Integer> popularityMap,
                          Map<String, Integer> typeDistributionMap,
                          Map<String, Integer> majorParticipationMap) {

        root = new VBox(20);
        root.setPadding(new Insets(25));

        // --- 1. 基础统计数据 ---
        GridPane basicStatsGrid = createBasicStatsGrid(basicStats);
        root.getChildren().add(basicStatsGrid);

        // --- 2. V43.0 新增: 个人参赛统计 ---
        GridPane personalStatsGrid = createPersonalStatsGrid(personalStats);
        root.getChildren().add(personalStatsGrid);

        // --- 3. 分割线 ---
        root.getChildren().add(new Separator());

        // --- 4. 图表容器 (HBox - 竞赛热度 + 类型分布) ---
        HBox chartBox = new HBox(20);
        VBox.setVgrow(chartBox, Priority.SOMETIMES);

        VBox barChartContainer = createBarChart(popularityMap);
        HBox.setHgrow(barChartContainer, Priority.ALWAYS);

        VBox pieChartContainer = createPieChart(typeDistributionMap);
        HBox.setHgrow(pieChartContainer, Priority.ALWAYS);

        chartBox.getChildren().addAll(barChartContainer, pieChartContainer);
        root.getChildren().add(chartBox); // 添加第一个HBox

        // --- 5. 各专业参赛统计 ---
        if (majorParticipationMap != null && !majorParticipationMap.isEmpty()) {
            root.getChildren().add(new Separator());
            VBox majorChartContainer = createMajorParticipationChart(majorParticipationMap);
            root.getChildren().add(majorChartContainer);
        }
    }

    /**
     * V19.0 辅助方法
     */
    private GridPane createBasicStatsGrid(Map<String, Integer> stats) {
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(javafx.geometry.Pos.TOP_LEFT);
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Text sceneTitle = new Text("基础统计数据");
        sceneTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
        gridPane.add(sceneTitle, 0, 0, 2, 1);

        Label userLabel = new Label("注册用户总数:");
        userLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label userValue = new Label(String.valueOf(stats.getOrDefault("totalUsers", 0)));
        userValue.setFont(Font.font("Arial", 14));
        gridPane.add(userLabel, 0, 1);
        gridPane.add(userValue, 1, 1);

        Label compLabel = new Label("已发布竞赛总数:");
        compLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label compValue = new Label(String.valueOf(stats.getOrDefault("totalCompetitions", 0)));
        compValue.setFont(Font.font("Arial", 14));
        gridPane.add(compLabel, 0, 2);
        gridPane.add(compValue, 1, 2);

        Label teamLabel = new Label("已创建团队总数:");
        teamLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label teamValue = new Label(String.valueOf(stats.getOrDefault("totalTeams", 0)));
        teamValue.setFont(Font.font("Arial", 14));
        gridPane.add(teamLabel, 0, 3);
        gridPane.add(teamValue, 1, 3);

        Label resourceLabel = new Label("已上传资源总数:");
        resourceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label resourceValue = new Label(String.valueOf(stats.getOrDefault("totalResources", 0)));
        resourceValue.setFont(Font.font("Arial", 14));
        gridPane.add(resourceLabel, 0, 4);
        gridPane.add(resourceValue, 1, 4);

        return gridPane;
    }

    /**
     * V43.0 新增: 辅助方法，创建个人参赛统计 GridPane
     * @param personalStats 个人统计数据 Map
     * @return 一个 GridPane
     */
    private GridPane createPersonalStatsGrid(Map<String, Integer> personalStats) {
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.TOP_LEFT);
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Text sceneTitle = new Text("我的参赛统计");
        sceneTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
        gridPane.add(sceneTitle, 0, 0, 2, 1);

        // 总报名次数
        Label totalRegLabel = new Label("总报名次数:");
        totalRegLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label totalRegValue = new Label(String.valueOf(personalStats.getOrDefault("totalRegistrations", 0)));
        totalRegValue.setFont(Font.font("Arial", 14));
        gridPane.add(totalRegLabel, 0, 1);
        gridPane.add(totalRegValue, 1, 1);

        // 成功参赛次数 (已通过)
        Label approvedRegLabel = new Label("成功参赛次数:");
        approvedRegLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label approvedRegValue = new Label(String.valueOf(personalStats.getOrDefault("approvedRegistrations", 0)));
        approvedRegValue.setFont(Font.font("Arial", 14));
        gridPane.add(approvedRegLabel, 0, 2);
        gridPane.add(approvedRegValue, 1, 2);

        // 总获奖次数
        Label awardsLabel = new Label("总获奖次数:");
        awardsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Label awardsValue = new Label(String.valueOf(personalStats.getOrDefault("totalAwards", 0)));
        awardsValue.setFont(Font.font("Arial", 14));
        gridPane.add(awardsLabel, 0, 3);
        gridPane.add(awardsValue, 1, 3);

        return gridPane;
    }


    /**
     * V40.0 辅助方法 (V41.0 标签修改)
     */
    private VBox createBarChart(Map<String, Integer> popularityMap) {
        VBox container = new VBox(10);
        VBox.setVgrow(container, Priority.ALWAYS);

        Text chartTitle = new Text("竞赛热度统计 (按报名人数)");
        chartTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("竞赛 (Top 15)");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("报名人数");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("");
        barChart.setLegendVisible(false);
        VBox.setVgrow(barChart, Priority.ALWAYS);

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        if (popularityMap != null) {
            for (Map.Entry<String, Integer> entry : popularityMap.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
        }

        barChart.getData().add(series);

        container.getChildren().addAll(chartTitle, barChart);
        return container;
    }


    /**
     * V40.0 辅助方法
     */
    private VBox createPieChart(Map<String, Integer> typeDistributionMap) {
        VBox container = new VBox(10);
        VBox.setVgrow(container, Priority.ALWAYS);

        Text chartTitle = new Text("竞赛类型分布统计");
        chartTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));

        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        if (typeDistributionMap != null && !typeDistributionMap.isEmpty()) {
            for (Map.Entry<String, Integer> entry : typeDistributionMap.entrySet()) {
                String sliceName = String.format("%s (%d)", entry.getKey(), entry.getValue());
                pieChartData.add(new PieChart.Data(sliceName, entry.getValue()));
            }
        } else {
            pieChartData.add(new PieChart.Data("无数据", 1));
        }

        PieChart pieChart = new PieChart(pieChartData);
        pieChart.setTitle("");
        pieChart.setLegendVisible(true);
        pieChart.setLabelLineLength(20);
        VBox.setVgrow(pieChart, Priority.ALWAYS);

        container.getChildren().addAll(chartTitle, pieChart);
        return container;
    }


    /**
     * V41.0 升级
     */
    private VBox createMajorParticipationChart(Map<String, Integer> majorParticipationMap) {
        VBox container = new VBox(10);
        container.setAlignment(Pos.CENTER);

        Text chartTitle = new Text("各专业参赛热度 (按报名人次)");
        chartTitle.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("专业");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("总报名人次");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("");
        barChart.setLegendVisible(false);

        barChart.setMaxWidth(600.0);

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        if (majorParticipationMap != null) {
            for (Map.Entry<String, Integer> entry : majorParticipationMap.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
        }

        barChart.getData().add(series);

        container.getChildren().addAll(chartTitle, barChart);
        return container;
    }


    /**
     * V19.0 升级: 返回根布局 (VBox)
     */
    public VBox getRoot() {
        return root;
    }
}