    package com.competition.controller;
    
    import com.competition.db.*; // 用 * 引入 db 包下的所有 DAO
    import com.competition.model.*; // 用 * 引入 model 包下的所有模型
    import com.competition.view.*; // Use * to import all view classes
    import com.competition.db.CompetitionDAO;
    import com.competition.db.RegistrationDAO;
    import com.competition.db.ResourceDAO;
    import com.competition.db.TeamDAO;
    import com.competition.model.Competition;
    import com.competition.model.Resource;
    import com.competition.model.Team;
    import com.competition.model.User;
    import com.competition.view.*; // Use * to import all view classes
    import javafx.application.Platform; // <-- V10.1 需要 Platform
    import javafx.scene.Scene;
    import javafx.scene.control.Alert;
    import javafx.scene.control.Label;
    import javafx.scene.layout.BorderPane;
    import javafx.scene.layout.GridPane;
    import javafx.scene.layout.VBox;
    import javafx.stage.FileChooser; // <-- V10.1 新增引荐
    import javafx.stage.Modality;
    import javafx.stage.Stage;
    import com.competition.model.Schedule; // 应该已经有了
    import com.competition.view.AddScheduleView; // <-- 新增
    import com.competition.controller.AddScheduleController; // <-- 新增
    
    import java.io.File;       // <-- V10.1 新增引荐
    import java.io.IOException;  // <-- V10.1 新增引荐
    import java.nio.file.Files;    // <-- V10.1 新增引荐
    import java.nio.file.Path;     // <-- V10.1 新增引荐
    import java.nio.file.Paths;    // <-- V10.1 新增引荐
    import java.nio.file.StandardCopyOption; // <-- V10.1 新增引荐
    import java.util.List;
    import java.util.Map; // <-- V13.0 新增 (用于接收统计结果)
    import com.competition.db.StatisticsDAO; // <-- V13.0 新增
    import com.competition.view.StatisticsView; // <-- V13.0 新增
    import com.competition.view.UserProfileView; // <-- V14.0 新增
    import com.competition.controller.UserProfileController; // <-- V14.0 新增
    import com.competition.db.UserDAO; // <-- V14.0 新增
    import com.competition.view.RegistrationSubmitView; // <-- V16.0 新增
    import com.competition.controller.RegistrationSubmitController; // <-- V16.0 新增
    import com.competition.view.ManageCompetitionView; // <-- V17.0 新增
    import com.competition.view.CompetitionFormView; // <-- V17.0 新增
    import java.util.Optional; // <-- V17.0 新增 (用于删除确认)
    import javafx.scene.control.ButtonType; // <-- V17.0 新增 (用于删除确认)
    import com.competition.util.WebCrawler; // <-- V20.0 新增
    import java.util.Optional; // (如果 V17.0 没加，请添加)
    import javafx.scene.control.ButtonType; // (如果 V17.0 没加，
    import com.competition.view.TeamDetailsView; // <-- V22.0 新增
    // ... (在 import com.competition.view.TeamDetailsView; 下面) ...
    import com.competition.view.ResourceCommentView;     // <-- V24.0 新增
    import com.competition.controller.ResourceCommentController; // <-- V24.0 新增
    import javafx.scene.input.Clipboard;     // <-- V26.0 新增
    import javafx.scene.input.ClipboardContent; // <-- V26.0 新增
    import com.competition.view.ManageResourceView;     // <-- V29.0 新增
    import com.competition.view.ResourceFormView;       // <-- V29.0 新增
    import com.competition.view.ManageRegistrationsView; // <-- V31.0c 新增
    import java.util.Map;                             // <-- V31.0c 新增
    import com.competition.view.MyRegistrationsView; // <-- V31.0d 新增
    import java.util.ArrayList; // <-- V31.0d 修正: 添加 ArrayList
    import java.io.FileWriter; // <-- V33.0 新增: 用于写入 CSV
    import java.io.IOException; // (如果之前没有，请添加)
    import java.io.Writer;    // <-- V33.0 新增: 用于写入 CSV
    import java.util.stream.Collectors; // <-- V33.0 新增: 用于 CSV 格式化
    import java.util.Arrays; // <-- V33.0 新增: 用于 CSV 格式化
    import java.time.format.DateTimeFormatter; // <-- V33.0 修正: 添加 DateTimeFormatter 导入
    import com.competition.view.AwardEditView;     // <-- V34.0 新增
    import com.competition.controller.AwardEditController; // <-- V34.0 新增
    import com.competition.db.NotificationDAO; // <-- V35.0b 新增
    import javafx.scene.control.Button;
    import com.competition.view.NotificationListView;     // <-- V35.0c 新增
    import com.competition.controller.NotificationListController; // <-- V35.0c 新增
    // ... (在 import com.competition.controller.NotificationListController; 下面)
    import com.competition.view.CompetitionDetailView; // <-- V36.0 新增
    import javafx.scene.control.ScrollPane; // <-- V42.0 新增
    import com.competition.app.MainApp; // <-- V47.0 新增
    /**
     * 主界面的控制器 (V10.1 - 集成下载资源 - 修复版)
     * <p>
     * 新增功能:
     * 1. 在 showResourcesView 中，实现下载资源按钮的逻辑
     */
    public class MainController {
    
        // --- 字段 (和 V9.0 一样) ---
        private final MainView mainView;
        private final User loggedInUser;
        private final BorderPane rootLayout;
        private final CompetitionDAO competitionDAO;
        private final RegistrationDAO registrationDAO;
        private final StatisticsDAO statisticsDAO;    // <-- V13.0 新增
        private final UserDAO userDAO;                // <-- V14.0 新增
        private final TeamDAO teamDAO;
        private final ResourceDAO resourceDAO;
        private final ScheduleDAO scheduleDAO;      // <-- V11.0 新增
        private final NotificationDAO notificationDAO; // <-- V35.0b 新增
        private final MainApp mainApp; // <-- V47.0 新增
    
        // --- 构造函数 (和 V9.0 一样) ---
        public MainController(MainApp mainApp, User user) { // <-- V47.0 修改
            this.mainApp = mainApp; // <-- V47.0 新增
            this.loggedInUser = user;
            this.mainView = new MainView(user);
            this.rootLayout = mainView.getRoot();
            this.competitionDAO = new CompetitionDAO();
            this.registrationDAO = new RegistrationDAO();
            this.teamDAO = new TeamDAO();
            this.resourceDAO = new ResourceDAO();
            this.scheduleDAO = new ScheduleDAO();
            this.statisticsDAO = new StatisticsDAO();// <-- V11.0 新增
            this.userDAO = new UserDAO();
            this.notificationDAO = new NotificationDAO(); // <-- V35.0b 新增: 初始化// <-- V14.0 新增
            bindNavButtons();
            updateNotificationBadge(); // <-- V35.0b 新增: 登录后立即更新角标
        }
    
    
        // ↓↓↓↓↓↓ 替换掉您现有的 bindNavButtons 方法 ↓↓↓↓↓↓
        /**
         * V31.0c 修正: 绑定所有导航按钮, 并加入权限检查
         */
        private void bindNavButtons() {
            // --- 绑定普通用户按钮 ---
            mainView.getNotificationButton().setOnAction(event -> showNotificationList()); // <-- V35.0b 新增绑定
            mainView.getBrowseCompetitionsButton().setOnAction(event -> showBrowseCompetitionsView());
            // ... (其他普通按钮绑定保持不变) ...
            mainView.getPersonalProfileButton().setOnAction(event -> showUserProfileView());
            // --- 条件性地绑定 Admin 按钮 ---
            // ... (Admin 按钮绑定保持不变) ...
            // --- 绑定普通用户按钮 (始终绑定) ---
            mainView.getBrowseCompetitionsButton().setOnAction(event -> showBrowseCompetitionsView());
            mainView.getMyRegistrationsButton().setOnAction(event -> showMyRegistrationsView());
            mainView.getMyTeamsButton().setOnAction(event -> showMyTeamsView());
            mainView.getMyScheduleButton().setOnAction(event -> showMyScheduleView());
            mainView.getResourcesButton().setOnAction(event -> showResourcesView());
            mainView.getStatisticsButton().setOnAction(event -> showStatisticsView());
            mainView.getPersonalProfileButton().setOnAction(event -> showUserProfileView());
    
            // --- V31.0c 修正: 条件性地绑定 Admin 按钮 ---
            // (检查 loggedInUser 是否为 null 是一个好习惯)
            if (loggedInUser != null && "admin".equals(loggedInUser.getRole())) {
                // 只有 Admin 用户才会绑定这些按钮的事件
                mainView.getManageCompetitionsButton().setOnAction(event -> showManageCompetitionView());
                mainView.getManageResourcesButton().setOnAction(event -> showManageResourceView());
                mainView.getManageRegistrationsButton().setOnAction(event -> showManageRegistrationsView()); // <-- V31.0c 新增绑定
            }
            // 对于非 Admin 用户，Admin 按钮的 setOnAction 将保持为 null (无响应)
        }
        // ↑↑↑↑↑↑ 替换掉您现有的 bindNavButtons 方法 ↑↑↑↑↑↑
    
        // --- “浏览竞赛”, “我的报名”, “我的团队” 逻辑 (和 V9.0 一样) ---
        // --- “浏览竞赛”, “我的报名”, “我的团队” 逻辑 (V15.0 升级) ---

        // ↓↓↓↓↓↓ 替换掉 V36.0 的 showBrowseCompetitionsView 方法 ↓↓↓↓↓↓
        /**
         * V39.0 升级:
         * 显示“浏览竞赛”界面 (支持筛选、搜索、个性化推荐、热门推荐)
         */
        private void showBrowseCompetitionsView() {
            // 1. (V18.0) 获取"为你推荐"的列表 (基于专业、偏好、年级)
            List<Competition> recommendedList = competitionDAO.getRecommendedCompetitions(loggedInUser);

            // 2. (V39.0 新增) 获取"热门竞赛"列表 (基于报名人数)
            // (我们从 V39.0 的 StatisticsDAO 中调用新方法)
            List<Competition> popularList = statisticsDAO.getPopularCompetitions(5); // 获取 Top 5

            // 3. (V15.0) 从 DAO 获取用于填充下拉框的数据
            List<String> categories = competitionDAO.getDistinctCategories();
            List<String> levels = competitionDAO.getDistinctLevels();

            // 4. (V15.0) 获取初始的"所有竞赛"列表 (不筛选)
            List<Competition> initialCompetitions = competitionDAO.getAllCompetitions(null, null, null);

            // 5. (V39.0 升级) 创建 View，传入三个列表和两个指令
            CompetitionListView competitionListView = new CompetitionListView(
                    initialCompetitions,
                    recommendedList,
                    popularList,              // <-- V39.0 新增
                    this::handleRegistration,
                    this::showCompetitionDetailDialog,
                    categories,
                    levels
            );

            // 6. (V15.0 - 不变) 绑定"搜索/筛选"按钮
            competitionListView.getFilterButton().setOnAction(event -> {
                String searchTerm = competitionListView.getSearchField().getText();
                String category = competitionListView.getCategoryFilter().getValue();
                String level = competitionListView.getLevelFilter().getValue();

                if ("所有类别".equals(category)) {
                    category = null;
                }
                if ("所有级别".equals(level)) {
                    level = null;
                }

                List<Competition> filteredCompetitions = competitionDAO.getAllCompetitions(searchTerm, category, level);
                competitionListView.updateCompetitionData(filteredCompetitions);
            });

            // 7. (不变) 将 View 设置到主界面的中心
            rootLayout.setCenter(competitionListView.getRoot());
        }
        // ↑↑↑↑↑↑ 替换掉 V36.0 的 showBrowseCompetitionsView 方法 ↑↑↑↑↑↑
    
    // ↓↓↓↓↓↓ 替换掉 V31.0d 的 showMyRegistrationsView 方法 ↓↓↓↓↓↓
        /**
         * V34.0 升级: 显示“我的报名”列表 (添加编辑奖项指令)
         */
        private void showMyRegistrationsView() {
            // 1. (V31.0d) 调用 DAO 获取报名详情 (包含状态和奖项)
            List<Map<String, Object>> myRegistrationDetails = registrationDAO.getRegistrationsDetailsByUserId(loggedInUser.getUserId());
    
            // 2. (V34.0 升级) 创建 MyRegistrationsView, 传入编辑指令
            MyRegistrationsView registrationListView = new MyRegistrationsView(
                    myRegistrationDetails,
                    this::handleEditAward // <-- V34.0 新增: 传递编辑奖项的方法引用
            );
    
            // 3. (不变) 设置到中心
            rootLayout.setCenter(registrationListView.getRoot());
        }
        // ↑↑↑↑↑↑ 替换掉 V31.0d 的 showMyRegistrationsView 方法 ↑↑↑↑↑↑
        private void showMyTeamsView() {
            List<Team> myTeams = teamDAO.getTeamsByUserId(loggedInUser.getUserId());
            List<Team> availableTeams = teamDAO.getAvailableTeams(loggedInUser.getUserId());
    // (V22.0 升级) 创建 TeamView，传入查看详情和退出队伍的指令
            TeamView teamView = new TeamView(
                    loggedInUser,
                    myTeams,
                    availableTeams,
                    this::handleApplyToTeam,    // 申请指令 (不变)
                    () -> { showCreateTeamDialog(); return null; }, // 创建指令 (不变)
                    this::handleManageTeam,     // 管理指令 (不变)
                    this::showTeamDetailsDialog, // <-- V22.0 新增: 查看详情指令
                    this::handleLeaveTeam        // <-- V22.0 新增: 退出队伍指令
            );
            rootLayout.setCenter(teamView.getRoot());
        }
    
        // ↓↓↓↓↓↓ 替换下面这个方法 ↓↓↓↓↓↓
        /**
         * V25.0 升级:
         * 显示“资源中心”界面。
         * 1. (V25.0) DAO 调用改为 getAllResources(null)
         * 2. (V25.0) 绑定搜索按钮和搜索框回车键
         */
        private void showResourcesView() {
            // 1. (V28.0 修改) DAO 调用现在需要传入 currentUserId
            List<Resource> resources = resourceDAO.getAllResources(null, loggedInUser.getUserId());
    
            // 2. (V28.0 升级) 创建 ResourceView，传入 5 个指令
            ResourceView resourceView = new ResourceView(resources,
                    this::handleDownloadResource, // "下载" 指令
                    () -> { // "上传" 指令
                        showUploadResourceDialog();
                        return null;
                    },
                    this::handleShowComments, // "评论" 指令
                    this::handleShareResource, // "分享" 指令
                    this::handleToggleFavorite // <-- V28.0 新增: "收藏" 指令
            );
    
            // --- 3. (V25.0) 绑定搜索功能 ---
            resourceView.getSearchButton().setOnAction(e -> {
                String searchTerm = resourceView.getSearchField().getText();
    
                // 3. (V28.0 修改) DAO 调用现在需要传入 currentUserId
                List<Resource> filteredResources = resourceDAO.getAllResources(searchTerm, loggedInUser.getUserId());
    
                resourceView.refreshTable(filteredResources);
            });
    
            resourceView.getSearchField().setOnAction(e -> {
                resourceView.getSearchButton().fire();
            });
    
            // 4. (不变) 将 ResourceView 设置到主界面的中心
            rootLayout.setCenter(resourceView.getRoot());
    
        }
    
        // ↑↑↑↑↑↑ 替换上面这个方法 ↑↑↑↑↑↑
        private void showMyScheduleView() {
            // 1. 调用 DAO 查询该用户的所有日程
            List<Schedule> schedules = scheduleDAO.getSchedulesByUserId(loggedInUser.getUserId());
    
            // 2. (V21.1 升级) 创建 ScheduleView，传入添加、编辑、删除的指令
            ScheduleView scheduleView = new ScheduleView(
                    schedules,
                    () -> { // 添加指令 (不变)
                        showAddScheduleDialog(); // 调用添加弹窗
                        return null;
                    },
                    this::handleEditSchedule,   // <-- V21.1 新增: 传递编辑方法引用
                    this::handleDeleteSchedule  // <-- V21.1 新增: 传递删除方法引用
            );
    
            // 3. 将 ScheduleView 设置到主界面的中心
            rootLayout.setCenter(scheduleView.getRoot());
        }
    
        /**
         * V10.1 新增:
         * 处理“下载”按钮点击事件
         * @param resource 用户点击的那一行的资源对象
         */
        private void handleDownloadResource(Resource resource) {
            // 1. 获取要下载的文件路径 (存储在数据库里的相对路径)
            Path sourcePath = Paths.get(resource.getFilePath());
    
            // 2. 检查源文件是否存在
            if (!Files.exists(sourcePath)) {
                showAlert(Alert.AlertType.ERROR, "下载失败", "错误：源文件不存在！\n路径: " + sourcePath.toAbsolutePath());
                return;
            }
    
            // 3. 弹出“另存为...”对话框
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("保存资源文件");
            // 设置默认的文件名 (从原始路径中提取)
            fileChooser.setInitialFileName(sourcePath.getFileName().toString());
    
            // 获取主窗口，用于显示文件选择器
            Stage currentStage = (Stage) rootLayout.getScene().getWindow();
            File destinationFile = fileChooser.showSaveDialog(currentStage);
    
            // 4. 如果用户选择了保存位置 (而不是取消)
            if (destinationFile != null) {
                // 5. 执行文件复制 (在新线程中)
                new Thread(() -> {
                    try {
                        // 复制文件！ (如果目标文件已存在，则替换)
                        Files.copy(sourcePath, destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    
                        // 6. 在 JavaFX 线程显示成功提示
                        Platform.runLater(() -> {
                            showAlert(Alert.AlertType.INFORMATION, "下载成功",
                                    "文件已成功保存到:\n" + destinationFile.getAbsolutePath());
                        });
    
                    } catch (IOException e) {
                        e.printStackTrace();
                        Platform.runLater(() -> {
                            showAlert(Alert.AlertType.ERROR, "下载失败", "文件复制时发生错误！");
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(() -> {
                            showAlert(Alert.AlertType.ERROR, "下载失败", "发生未知错误！");
                        });
                    }
                }).start();
            }
        }
    
        // --- “上传”, “管理团队”, “申请加入”, “创建团队”, “报名”, “弹窗” 逻辑 (和 V9.0 一样) ---
        private void showUploadResourceDialog() {
            UploadResourceView uploadView = new UploadResourceView();
            Stage uploadStage = new Stage();
            uploadStage.setTitle("上传新资源");
            uploadStage.initModality(Modality.WINDOW_MODAL);
            uploadStage.initOwner(rootLayout.getScene().getWindow());
            new UploadResourceController(uploadStage, uploadView, resourceDAO, loggedInUser);
            Scene scene = new Scene(uploadView.getRoot());
            uploadStage.setScene(scene);
            uploadStage.showAndWait();
            showResourcesView();
        }
        private void handleManageTeam(Team team) {
            ManageTeamController manageController = new ManageTeamController(null, teamDAO, team);
            Stage manageStage = new Stage();
            manageStage.setTitle("管理团队: " + team.getTeamName());
            manageStage.initModality(Modality.WINDOW_MODAL);
            manageStage.initOwner(rootLayout.getScene().getWindow());
            VBox manageRoot = manageController.getViewRoot();
            Scene scene = new Scene(manageRoot);
            manageStage.setScene(scene);
            manageStage.showAndWait();
            showMyTeamsView();
        }
        private void handleApplyToTeam(Team team) {
            int teamId = team.getTeamId();
            int userId = loggedInUser.getUserId();
            new Thread(() -> {
                boolean success = teamDAO.applyToTeam(teamId, userId);
                javafx.application.Platform.runLater(() -> {
                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "申请成功", "你已成功申请加入团队: " + team.getTeamName() + "\n请等待队长审核。");
                        showMyTeamsView();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "申请失败", "申请加入 " + team.getTeamName() + " 失败！\n可能原因：你已经申请过或已加入该团队。");
                    }
                });
            }).start();
        }
        private void showCreateTeamDialog() {
            // V15.1 修复: 调用 getAllCompetitions 时传入 3 个 null
            List<Competition> competitions = competitionDAO.getAllCompetitions(null, null, null);
    
            CreateTeamView createView = new CreateTeamView(competitions);
            Stage dialogStage = new Stage();
            dialogStage.setTitle("创建新团队");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(rootLayout.getScene().getWindow());
            new CreateTeamController(dialogStage, createView, teamDAO, loggedInUser);
            Scene scene = new Scene(createView.getRoot());
            dialogStage.setScene(scene);
            dialogStage.showAndWait();
            showMyTeamsView();
        }
        // ↑↑↑↑↑↑ 替换上面这个方法 ↑↑↑↑↑↑
    // ... ( showCreateTeamDialog() 方法在它上面 ... )
    
        // ↓↓↓↓↓↓ 替换掉旧的 handleRegistration 方法 ↓↓↓↓↓↓
        /**
         * V33.1 修正版:
         * 处理“报名”按钮点击事件。
         * (在创建 View 时传入 User)
         *
         * @param competition 用户点击“报名”的那一行的竞赛对象
         */
        private void handleRegistration(Competition competition) {
            // 1. (V33.1 修改) 创建“报名提交”的 View (骨架), 传入 competition 和 user
            RegistrationSubmitView submitView = new RegistrationSubmitView(competition, loggedInUser); // <-- 修改点
    
            // 2. (不变) 创建一个新的 Stage (弹窗)
            Stage dialogStage = new Stage();
            dialogStage.setTitle("提交报名材料");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(rootLayout.getScene().getWindow());
    
            // 3. (不变) 创建“报名提交”的 Controller (灵魂)
            //    (现在 submitView 已经是包含了用户信息的新版 View)
            new RegistrationSubmitController(
                    dialogStage,
                    submitView, // <-- 传入新创建的、包含用户信息的 View
                    registrationDAO,
                    scheduleDAO,
                    loggedInUser,
                    competition
            );
    
            // 4. (不变) 把 View 的骨架放到弹窗的场景里
            Scene scene = new Scene(submitView.getRoot());
            dialogStage.setScene(scene);
    
            // 5. (不变) 显示弹窗，并等待它关闭
            dialogStage.showAndWait();
    
            // 6. (不变)
        }
        // ↑↑↑↑↑↑ 替换掉旧的 handleRegistration 方法 ↑↑↑↑↑↑
        private void showAlert(Alert.AlertType alertType, String title, String content) {
            Alert alert = new Alert(alertType);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.showAndWait();
        }
        // --- 把这个完整的新方法，加到 showAlert 方法后面 ---
    
        // ↓↓↓↓↓↓ 替换掉旧的 showAddScheduleDialog 方法 ↓↓↓↓↓↓
        /**
         * (V31.0d 修正)
         * 显示“添加日程”的弹窗
         * 修正: 使用新的 DAO 方法 getRegistrationsDetailsByUserId
         */
        private void showAddScheduleDialog() {
            // 1. (V31.0d 修正) 调用【新】的 DAO 方法获取用户报名详情
            List<Map<String, Object>> registrationDetails = registrationDAO.getRegistrationsDetailsByUserId(loggedInUser.getUserId());
    
            // 1.1 (V31.0d 新增) 从 Map 列表中提取 Competition 对象列表
            List<Competition> competitions = new ArrayList<>();
            for (Map<String, Object> detail : registrationDetails) {
                competitions.add((Competition) detail.get("competition"));
            }
    
            // 2. (不变) 创建“添加日程”的 View (骨架), 传入 null 表示添加模式
            AddScheduleView addView = new AddScheduleView(competitions, null); // 传入提取出的 Competition 列表
    
            // 3. (不变) 创建一个新的 Stage (弹窗)
            Stage dialogStage = new Stage();
            dialogStage.setTitle("添加新日程");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(rootLayout.getScene().getWindow());
    
            // 4. (不变) 创建“添加日程”的 Controller (灵魂), 传入 null 表示添加模式
            new AddScheduleController(dialogStage, addView, scheduleDAO, loggedInUser, null);
    
            // 5. (不变) 把 View 的骨架放到弹窗的场景里
            Scene scene = new Scene(addView.getRoot());
            dialogStage.setScene(scene);
    
            // 6. (不变) 显示弹窗，并等待它关闭
            dialogStage.showAndWait();
    
            // 7. (不变) 弹窗关闭后，刷新“我的日程”界面
            showMyScheduleView();
        }
        // ↑↑↑↑↑↑ 替换掉旧的 showAddScheduleDialog 方法 ↑↑↑↑↑↑
        /**
         * V13.0 新增:
         * 显示“统计分析”界面
         */
        // ↓↓↓↓↓↓ 替换掉 V42.1 的 showStatisticsView 方法 ↓↓↓↓↓↓
        /**
         * V43.0 升级:
         * 显示“统计分析”界面 (添加个人统计数据)
         */
        private void showStatisticsView() {
            // --- 1. (V43.0) 获取所有统计数据 ---
            // (基础统计)
            Map<String, Integer> basicStats = statisticsDAO.getBasicStats();
            // (个人统计) - 需要传入 userId
            Map<String, Integer> personalStats = statisticsDAO.getPersonalStats(loggedInUser.getUserId()); // <-- V43.0 新增
            // (竞赛热度)
            Map<String, Integer> popularityMap = statisticsDAO.getCompetitionPopularity();
            // (类型分布)
            Map<String, Integer> typeDistributionMap = statisticsDAO.getCompetitionTypeDistribution();
            // (专业统计)
            Map<String, Integer> majorParticipationMap = statisticsDAO.getMajorParticipationStats();

            // --- 2. (V43.0 升级) 创建 StatisticsView，传入五个 Map ---
            StatisticsView statsView = new StatisticsView(
                    basicStats,
                    personalStats,          // <-- V43.0 新增
                    popularityMap,
                    typeDistributionMap,
                    majorParticipationMap
            );

            // --- 3. (V42.0 不变) 将 VBox 放入 ScrollPane ---
            ScrollPane scrollPane = new ScrollPane();
            scrollPane.setContent(statsView.getRoot());
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(false);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

            // --- 4. (V42.0 不变) 将 ScrollPane 设置到主界面的中心 ---
            rootLayout.setCenter(scrollPane);
        }
        // ↑↑↑↑↑↑ 替换掉 V42.1 的 showStatisticsView 方法 ↑↑↑↑↑↑
    // ... (在 showStatisticsView() 方法之后) ...
    
        /**
         * V14.1 升级: (替换 V14.0 的弹窗版)
         * 显示“个人中心”界面 (嵌入式)
         */
        private void showUserProfileView() {
            // 1. (V14.1) 获取所有竞赛类别，用于填充“专业”和“偏好”下拉框
            List<String> allCategories = competitionDAO.getDistinctCategories();
    
            // 2. (V14.1) 将类别列表传递给 View 的新构造函数
            UserProfileView profileView = new UserProfileView(loggedInUser, allCategories);
    
            // 2. 创建“个人中心”的 Controller (灵魂)
            // --- V47.0 升级: 创建 Controller 时传入 mainApp 实例 ---
            new UserProfileController(mainApp, profileView, userDAO, loggedInUser); // <-- V47.0 修改
    
            // 3. 将 View 的骨架设置到主界面的中心 (这和 "资源中心" 保持一致)
            rootLayout.setCenter(profileView.getRoot());
        }
        // ↓↓↓↓↓↓ 从这里开始复制 【V17.0 新增方法】 ↓↓↓↓↓↓
    
        /**
         * V17.0 新增:
         * 显示“竞赛管理”界面 (Admin)
         */
        private void showManageCompetitionView() {
            // 1. (V17.0) 获取所有竞赛数据 (不筛选)
            List<Competition> allCompetitions = competitionDAO.getAllCompetitions(null, null, null);
    
            // 2. (V17.0) 创建管理界面 View
            ManageCompetitionView manageView = new ManageCompetitionView(allCompetitions);
    
            // 3. (V17.0) 绑定 "添加" 按钮
            manageView.getAddButton().setOnAction(e -> {
                // 传入 null 表示 "添加" 模式
                showCompetitionFormDialog(null);
    
                // 弹窗关闭后，无论是否成功，都刷新表格
                List<Competition> updatedList = competitionDAO.getAllCompetitions(null, null, null);
                manageView.refreshTable(updatedList);
            });
    
            // 4. (V17.0) 绑定 "编辑" 按钮
            manageView.getEditButton().setOnAction(e -> {
                // 获取表格中当前选中的竞赛
                Competition selectedCompetition = manageView.getTableView().getSelectionModel().getSelectedItem();
    
                if (selectedCompetition != null) {
                    // 传入选中的对象，表示 "编辑" 模式
                    showCompetitionFormDialog(selectedCompetition);
    
                    // 弹窗关闭后，刷新表格
                    List<Competition> updatedList = competitionDAO.getAllCompetitions(null, null, null);
                    manageView.refreshTable(updatedList);
                }
            });
    
            // 5. (V17.0) 绑定 "删除" 按钮
            manageView.getDeleteButton().setOnAction(e -> {
                // 获取选中的竞赛
                Competition selectedCompetition = manageView.getTableView().getSelectionModel().getSelectedItem();
    
                if (selectedCompetition != null) {
                    // 调用删除辅助方法
                    handleDeleteCompetition(selectedCompetition, manageView);
                }
            });
            // --- V20.0 新增: 绑定 "爬取" 按钮 ---
            manageView.getScrapeButton().setOnAction(e -> {
                // 1. 获取用户输入的 URL
                String urlToScrape = manageView.getUrlField().getText();
                if (urlToScrape == null || urlToScrape.trim().isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "爬取失败", "请输入要爬取的网址！");
                    return;
                }
    
                // (可选) 简单的 URL 格式校验
                if (!urlToScrape.startsWith("http://") && !urlToScrape.startsWith("https://")) {
                    showAlert(Alert.AlertType.WARNING, "爬取失败", "请输入有效的 URL (以 http:// 或 https:// 开头)！");
                    return;
                }
    
                // 禁用按钮，显示提示
                manageView.getScrapeButton().setDisable(true);
                manageView.getScrapeButton().setText("正在爬取...");
    
                // 2. 在新线程中执行爬取和数据库操作
                new Thread(() -> {
                    WebCrawler crawler = new WebCrawler();
                    List<Competition> scrapedList = crawler.scrapeCompetitions(urlToScrape.trim());
                    int addedCount = 0;
    
                    if (!scrapedList.isEmpty()) {
                        // 3. 遍历爬取结果
                        for (Competition scrapedComp : scrapedList) {
                            // 4. (关键) 检查数据库中是否已存在同名竞赛
                            // (我们需要在 CompetitionDAO 中添加 findByTitle 方法)
                             Competition existingComp = competitionDAO.findByTitle(scrapedComp.getTitle());
                             if (existingComp == null) { // 如果不存在
                            // 5. 添加到数据库
                            if (competitionDAO.addCompetition(scrapedComp)) {
                                addedCount++;
                            }
                             } else {
                                System.out.println("跳过已存在的竞赛: " + scrapedComp.getTitle());
                             }
                        }
                    }
    
                    // 6. 操作完成后，在 JavaFX 线程更新 UI
                    final int finalAddedCount = addedCount; // Lambda 需要 final 变量
                    Platform.runLater(() -> {
                        // 重新启用按钮
                        manageView.getScrapeButton().setDisable(false);
                        manageView.getScrapeButton().setText("爬取新竞赛");
    
                        // 刷新表格
                        manageView.refreshTable(competitionDAO.getAllCompetitions(null, null, null));
    
                        // 显示结果
                        if (scrapedList.isEmpty()) {
                            showAlert(Alert.AlertType.WARNING, "爬取完成", "未找到任何可提取的竞赛信息。\n请检查 URL 和 WebCrawler 中的 CSS 选择器。");
                        } else {
                            showAlert(Alert.AlertType.INFORMATION, "爬取完成", "成功爬取并新增了 " + finalAddedCount + " 条竞赛信息。\n(已自动跳过同名竞赛)");
                        }
                    });
                }).start(); // 启动新线程
            });
            // --- V20.0 新增代码结束 ---
    
            // 6. (V17.0) 将新界面设置到中心
            rootLayout.setCenter(manageView.getRoot());
        }
    
    
        /**
         * V17.0 新增: (辅助方法)
         * 打开用于 "添加" 或 "编辑" 竞赛的弹窗
         * @param competition 要编辑的竞赛 (如果为 null, 则进入 "添加" 模式)
         */
        private void showCompetitionFormDialog(Competition competition) {
            boolean isEditMode = (competition != null);
    
            // 1. (V17.1 新增) 在打开表单前，先获取所有已存在的 类别/级别
            List<String> categories = competitionDAO.getDistinctCategories();
            List<String> levels = competitionDAO.getDistinctLevels();
    
            // 2. (V17.1 修改) 创建表单 View，传入类别和级别列表
            CompetitionFormView formView = new CompetitionFormView(competition, categories, levels);
            // 2. (V17.0) 创建弹窗 Stage
            Stage dialogStage = new Stage();
            dialogStage.setTitle(isEditMode ? "编辑竞赛" : "添加新竞赛");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(rootLayout.getScene().getWindow());
    
            // 3. (V17.0) 绑定 "保存" 按钮的逻辑
            formView.getSaveButton().setOnAction(e -> {
                // 3.1 从表单获取打包好的 Competition 对象
                Competition compFromForm = formView.getCompetitionFromForm();
    
                // 3.2 校验 (日期格式)
                if (compFromForm == null) {
                    formView.showDateError(); // View 自己会弹窗提示
                    return; // 停止执行
                }
    
                boolean success = false;
                // 3.3 根据模式，调用不同的 DAO 方法
                if (isEditMode) {
                    // "编辑" 模式：必须把 ID 传回去
                    compFromForm.setCompetitionId(competition.getCompetitionId());
                    success = competitionDAO.updateCompetition(compFromForm);
                } else {
                    // "添加" 模式
                    success = competitionDAO.addCompetition(compFromForm);
                }
    
                // 3.4 反馈
                if (success) {
                    dialogStage.close(); // 成功则关闭弹窗
                } else {
                    showAlert(Alert.AlertType.ERROR, "保存失败", "数据库操作失败，请检查控制台日志。");
                }
            });
    
            // 4. (V17.0) 显示弹窗并等待
            Scene scene = new Scene(formView.getRoot());
            dialogStage.setScene(scene);
            dialogStage.showAndWait(); // 阻塞，直到弹窗关闭
        }
    
    
        /**
         * V17.0 新增: (辅助方法)
         * 处理 "删除" 按钮逻辑 (带确认)
         * @param competition 要删除的竞赛
         * @param manageView 竞赛管理界面的引用 (用于刷新)
         */
        private void handleDeleteCompetition(Competition competition, ManageCompetitionView manageView) {
            // 1. (V17.0) 创建一个确认弹窗
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("删除确认");
            alert.setHeaderText("您确定要删除这场竞赛吗？");
            alert.setContentText("竞赛: " + competition.getTitle() + "\n\n(注意：如果已有学生报名此竞赛，删除可能会失败)");
            alert.initOwner(rootLayout.getScene().getWindow());
    
            // 2. (V17.0) 显示弹窗并获取用户的选择
            Optional<ButtonType> result = alert.showAndWait();
    
            // 3. (V17.0) 如果用户点击了 "OK"
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // 4. (V17.0) 调用 DAO 执行删除
                boolean success = competitionDAO.deleteCompetition(competition.getCompetitionId());
    
                // 5. (V17.0) 反馈并刷新表格
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "删除成功", "竞赛已删除。");
                    // 刷新表格
                    manageView.refreshTable(competitionDAO.getAllCompetitions(null, null, null));
                } else {
                    showAlert(Alert.AlertType.ERROR, "删除失败", "数据库删除失败。\n(可能原因：已有学生报名了此竞赛，存在外键约束)");
                }
            }
        }
        // ↑↑↑↑↑↑ 【V17.0 新增方法】 复制到这里结束 ↑↑↑↑↑↑
        // --- V21.1 新增方法 (开始) ---
    
        // ↓↓↓↓↓↓ 替换掉旧的 handleEditSchedule 方法 ↓↓↓↓↓↓
        /**
         * (V31.0d 修正)
         * 处理 "编辑日程" 按钮点击，打开编辑弹窗
         * 修正: 使用新的 DAO 方法 getRegistrationsDetailsByUserId
         * @param schedule 要编辑的日程对象
         */
        private void handleEditSchedule(Schedule schedule) {
            // 1. (V31.0d 修正) 调用【新】的 DAO 方法获取用户报名详情
            List<Map<String, Object>> registrationDetails = registrationDAO.getRegistrationsDetailsByUserId(loggedInUser.getUserId());
    
            // 1.1 (V31.0d 新增) 从 Map 列表中提取 Competition 对象列表
            List<Competition> competitions = new ArrayList<>(); // 需要 import java.util.ArrayList;
            for (Map<String, Object> detail : registrationDetails) {
                competitions.add((Competition) detail.get("competition"));
            }
    
            // 2. (不变) 创建表单 View，传入要编辑的 Schedule 对象 (激活编辑模式)
            AddScheduleView editView = new AddScheduleView(competitions, schedule); // 传入提取出的 Competition 列表
    
            // 3. (不变) 创建弹窗 Stage
            Stage dialogStage = new Stage();
            dialogStage.setTitle("编辑日程");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(rootLayout.getScene().getWindow());
    
            // 4. (不变) 创建表单 Controller，传入要编辑的 Schedule 对象
            new AddScheduleController(dialogStage, editView, scheduleDAO, loggedInUser, schedule);
    
            // 5. (不变) 显示弹窗
            Scene scene = new Scene(editView.getRoot());
            dialogStage.setScene(scene);
            dialogStage.showAndWait(); // 等待弹窗关闭
    
            // 6. (不变) 弹窗关闭后，刷新日程列表
            showMyScheduleView();
        }
        // ↑↑↑↑↑↑ 替换掉旧的 handleEditSchedule 方法 ↑↑↑↑↑↑
    
        /**
         * V21.1 新增: (辅助方法)
         * 处理 "删除日程" 按钮点击
         * @param schedule 要删除的日程对象
         */
        private void handleDeleteSchedule(Schedule schedule) {
            // 1. (V21.1) 创建确认弹窗 (类似 handleDeleteCompetition)
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("删除确认");
            alert.setHeaderText("您确定要删除这条日程吗？");
            alert.setContentText("事件: " + schedule.getEventName() + "\n时间: " + schedule.getEventTime());
            alert.initOwner(rootLayout.getScene().getWindow());
    
            // 2. (V21.1) 显示并获取结果
            Optional<ButtonType> result = alert.showAndWait();
    
            // 3. (V21.1) 如果用户确认
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // 4. (V21.1) 调用 DAO 删除
                boolean success = scheduleDAO.deleteSchedule(schedule.getScheduleId());
    
                // 5. (V21.1) 反馈并刷新
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "删除成功", "日程已删除。");
                    showMyScheduleView(); // 刷新列表
                } else {
                    showAlert(Alert.AlertType.ERROR, "删除失败", "数据库删除失败，请检查日志。");
                }
            }
        }
        // --- V21.1 新增方法 (结束) ---
        // --- V22.0 新增方法 (开始) ---
    
        /**
         * V22.0 新增: (辅助方法)
         * 显示团队详情弹窗
         * @param team 要查看详情的团队
         */
        private void showTeamDetailsDialog(Team team) {
            // 1. (V22.1 修改) 调用 DAO 获取成员列表及其状态 (返回值类型已更新)
            List<Map.Entry<User, String>> members = teamDAO.getTeamMembersWithStatus(team.getTeamId()); // <-- 修改变量类型
            // 2. (V22.0) 创建详情 View
            TeamDetailsView detailsView = new TeamDetailsView(team, members);
    
            // 3. (V22.0) 创建并显示弹窗 Stage
            Stage dialogStage = new Stage();
            dialogStage.setTitle("团队详情: " + team.getTeamName());
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(rootLayout.getScene().getWindow());
    
            Scene scene = new Scene(detailsView.getRoot());
            dialogStage.setScene(scene);
            dialogStage.showAndWait(); // 显示并等待关闭
    
            // (弹窗关闭后，暂时不需要刷新主界面)
        }
    
        // ↓↓↓↓↓↓ 替换掉 V22.0 的 handleLeaveTeam 方法 ↓↓↓↓↓↓
        /**
         * V35.0a 修正: (辅助方法) 处理 "退出队伍" 按钮点击 (调用新DAO)
         * @param team 要退出的团队
         */
        private void handleLeaveTeam(Team team) {
            // 1. (不变) 检查是否为队长
            if (team.getLeaderId() == loggedInUser.getUserId()) {
                showAlert(Alert.AlertType.WARNING, "无法退出", "您是该团队的队长，不能退出。\n请解散团队或先转交队长权限(功能暂未实现)。");
                return;
            }
    
            // 2. (不变) 创建确认弹窗
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("退出确认");
            alert.setHeaderText("您确定要退出团队 “" + team.getTeamName() + "” 吗？");
            alert.setContentText("退出后，您将无法再访问该团队信息。");
            alert.initOwner(rootLayout.getScene().getWindow());
    
            // 3. (不变) 显示并获取结果
            Optional<ButtonType> result = alert.showAndWait();
    
            // 4. (不变) 如果用户确认
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // 5. (V35.0a 修改) 调用【新签名】的 DAO 执行退出
                new Thread(() -> { // 移到新线程中执行
                    boolean success = teamDAO.leaveTeam(
                            team.getTeamId(),
                            loggedInUser.getUserId(),
                            team.getLeaderId(),      // <-- 新增: 队长 ID
                            team.getTeamName(),      // <-- 新增: 团队名称
                            loggedInUser.getUsername() // <-- 新增: 退出者用户名
                    );
    
                    // 6. (V35.0a 修改) 在 JavaFX 线程反馈并刷新
                    Platform.runLater(() -> {
                        if (success) {
                            showAlert(Alert.AlertType.INFORMATION, "退出成功", "您已成功退出团队。");
                            showMyTeamsView(); // 刷新“我的团队”列表
                        } else {
                            showAlert(Alert.AlertType.ERROR, "退出失败", "数据库操作失败，请检查日志。");
                        }
                    });
                }).start(); // 启动新线程
            }
        }
        // ↑↑↑↑↑↑ 替换掉 V22.0 的 handleLeaveTeam 方法 ↑↑↑↑↑↑
        // --- V24.0 新增方法 (开始) ---
    
        /**
         * V24.0 新增: (辅助方法)
         * 处理“查看/评论”按钮点击，打开评论弹窗
         *
         * @param resource 要评论的资源
         */
        private void handleShowComments(Resource resource) {
            // 1. 创建评论 View (骨架)
            ResourceCommentView commentView = new ResourceCommentView();
    
            // 2. 创建弹窗 Stage
            Stage dialogStage = new Stage();
            dialogStage.setTitle("评论: " + resource.getTitle());
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(rootLayout.getScene().getWindow());
    
            // 3. 创建评论 Controller (灵魂)
            // (MainController 持有 DAO 和 User)
            new ResourceCommentController(
                    dialogStage,
                    commentView,
                    resourceDAO,
                    resource,
                    loggedInUser
            );
    
            // 4. 显示弹窗
            Scene scene = new Scene(commentView.getRoot());
            dialogStage.setScene(scene);
    
            // 5. (重要!) 使用 showAndWait()
            // 这会阻塞 MainController，直到评论弹窗关闭。
            dialogStage.showAndWait();
    
            // 6. (重要!) 弹窗关闭后，用户可能已经提交了新评分。
            // 我们必须刷新主资源列表以显示最新的“平均分”。
            // (最简单的方法就是重新调用一次 showResourcesView)
            showResourcesView();
        }
    
    // --- V24.0 新增方法 (结束) ---
    
    
        // ... 这里应该是 public BorderPane getRootLayout() { ... } ...
        // --- V22.0 新增方法 (结束) ---
        // --- V26.0 新增方法 (开始) ---
    
        /**
         * V26.0 新增: (辅助方法)
         * 处理“分享”按钮点击，将“引导文本”复制到剪贴板
         *
         * @param resource 要分享的资源
         */
        private void handleShareResource(Resource resource) {
            // 1. 获取系统剪贴板
            final Clipboard clipboard = Clipboard.getSystemClipboard();
            final ClipboardContent content = new ClipboardContent();
    
            // 2. 构建我们商定的“引导式分享”文本
            String shareText = "我分享了一个竞赛资源给你：\n" +
                    "【标题】: " + resource.getTitle() + "\n" +
                    "【描述】: " + resource.getDescription() + "\n\n" +
                    "(请打开「大学生竞赛聚合系统」，在「资源中心」搜索此标题即可下载)";
    
            // 3. 将文本放入剪贴板内容
            content.putString(shareText);
    
            // 4. 将内容设置到系统剪贴板
            clipboard.setContent(content);
    
            // 5. 弹窗提示用户
            showAlert(Alert.AlertType.INFORMATION, "分享成功",
                    "资源信息已复制到剪贴板！\n\n您可以粘贴(Ctrl+V)分享给他人。");
        }
    
        // --- V26.0 新增方法 (结束) ---
        // --- V28.0 新增方法 (开始) ---
    
        /**
         * V28.0 新增: (辅助方法)
         * 处理“收藏”/“取消收藏”按钮点击
         *
         * @param resource 要切换收藏状态的资源
         */
        private void handleToggleFavorite(Resource resource) {
            int userId = loggedInUser.getUserId();
            int resourceId = resource.getResourceId();
            boolean success = false;
    
            // 在新线程中执行数据库操作
            new Thread(() -> {
                boolean currentStatus = resource.isFavorited();
                boolean operationSuccess;
    
                if (currentStatus) {
                    // 当前已收藏，执行 "取消收藏"
                    operationSuccess = resourceDAO.removeFavorite(userId, resourceId);
                } else {
                    // 当前未收藏，执行 "添加收藏"
                    operationSuccess = resourceDAO.addFavorite(userId, resourceId);
                }
    
                // 在 JavaFX 线程更新 UI
                Platform.runLater(() -> {
                    if (operationSuccess) {
                        // (V28.0 优化) 我们不调用 showResourcesView() (会丢失搜索词)
                        // 而是直接更新模型，并刷新表格
                        resource.setFavorited(!currentStatus);
                        // 我们需要获取 TableView 的引用来刷新...
                        // 算了，还是用最简单的方法刷新整个视图，
                        // 保证数据绝对一致性，这是 V28.0.1 的优化点。
                        // (V28.0 最终决定)
                        showResourcesView();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "操作失败", "数据库操作失败，请重试。");
                    }
                });
            }).start();
        }
        // --- V28.0 新增方法 (结束) ---
        // --- V29.0 新增方法 (开始) ---
    
        // ↓↓↓↓↓↓ 替换掉 V29.0 的占位方法 ↓↓↓↓↓↓
        /**
         * V29.0 正式版:
         * 显示“资源管理”界面 (Admin)
         */
        private void showManageResourceView() {
            // 1. (V29.0) 获取所有资源 (使用 V28.0 的 DAO 方法)
            // (Admin 界面我们不在乎收藏状态，但 getAllResources 需要这个参数)
            List<Resource> allResources = resourceDAO.getAllResources(null, loggedInUser.getUserId());
    
            // 2. (V29.0) 创建管理界面 View
            ManageResourceView manageView = new ManageResourceView(allResources);
    
            // 3. (V29.0) 绑定 "编辑" 按钮
            manageView.getEditButton().setOnAction(e -> {
                Resource selected = manageView.getTableView().getSelectionModel().getSelectedItem();
                if (selected != null) {
                    // 调用辅助方法，传入选中的资源和 View (用于刷新)
                    handleEditResource(selected, manageView);
                }
            });
    
    
            // 4. (V29.0) 绑定 "删除" 按钮
            manageView.getDeleteButton().setOnAction(e -> {
                Resource selected = manageView.getTableView().getSelectionModel().getSelectedItem();
                if (selected != null) {
                    // 调用辅助方法
                    handleDeleteResource(selected, manageView);
                }
            });
    
    
            // 5. (V29.0) 设置到中心
            rootLayout.setCenter(manageView.getRoot());
        }
        // ↑↑↑↑↑↑ 替换掉 V29.0 的占位方法 ↑↑↑↑↑↑
        // ... (在 V29.0 的最后一个方法之后) ...
        /**
         * V29.0 新增: (輔助方法)
         * 打開用於 "編輯" 資源的彈窗 (V49.0 添加最小尺寸)
         */
        private void handleEditResource(Resource resource, ManageResourceView manageView) {
            // 1. (V29.0) 創建表單 View (不變)
            ResourceFormView formView = new ResourceFormView(resource);

            // 2. (V29.0) 創建彈窗 Stage (不變)
            Stage dialogStage = new Stage();
            dialogStage.setTitle("编辑资源(Admin)");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(rootLayout.getScene().getWindow());

            // 3. (V29.0) 綁定 "保存" 按鈕 (不變)
            formView.getSaveButton().setOnAction(e -> {
                // ... (保存邏輯不變) ...
                Resource resFromForm = formView.getResourceFromForm();
                if (resFromForm == null) { return; }
                boolean success = resourceDAO.updateResourceMetadata(resFromForm);
                if (success) {
                    dialogStage.close();
                    List<Resource> updatedList = resourceDAO.getAllResources(null, loggedInUser.getUserId());
                    manageView.refreshTable(updatedList);
                } else {
                    showAlert(Alert.AlertType.ERROR, "保存失败", "数据库操作失败，请检查控制台日志。");
                }
            });

            // 4. (V29.0) 顯示彈窗並等待
            Scene scene = new Scene(formView.getRoot());
            dialogStage.setScene(scene);

            // ↓↓↓↓↓↓ V49.0 新增: 設置最小尺寸 ↓↓↓↓↓↓
            dialogStage.setMinWidth(470); // 比 View 的 PrefWidth 稍寬一點
            dialogStage.setMinHeight(300); // 給描述區域留足夠高度
            // ↑↑↑↑↑↑ V49.0 新增: 設置最小尺寸 ↑↑↑↑↑↑

            dialogStage.showAndWait();
        }
    
        /**
         * V29.0 新增: (辅助方法)
         * 处理 "删除" 按钮逻辑 (带确认)
         * (仿照 V17.0 handleDeleteCompetition)
         *
         * @param resource   要删除的资源
         * @param manageView Admin 界面的引用 (用于刷新)
         */
        private void handleDeleteResource(Resource resource, ManageResourceView manageView) {
            // 1. (V29.0) 创建一个确认弹窗
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("删除确认");
            alert.setHeaderText("您确定要删除这个资源吗？");
            alert.setContentText("资源: " + resource.getTitle() + "\n\n(注意：删除后，所有相关的用户评论和收藏记录将【全部丢失】)");
            alert.initOwner(rootLayout.getScene().getWindow());
    
            // 2. (V29.0) 显示弹窗并获取用户的选择
            Optional<ButtonType> result = alert.showAndWait();
    
            // 3. (V29.0) 如果用户点击了 "OK"
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // 4. (V29.0) 调用 DAO 执行删除
                boolean success = resourceDAO.deleteResource(resource.getResourceId());
    
                // 5. (V29.0) 反馈并刷新表格
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "删除成功", "资源已删除。");
                    // 刷新 Admin 表格
                    List<Resource> updatedList = resourceDAO.getAllResources(null, loggedInUser.getUserId());
                    manageView.refreshTable(updatedList);
                } else {
                    showAlert(Alert.AlertType.ERROR, "删除失败", "数据库删除失败。");
                }
            }
        }
        // --- V29.0 新增方法 (结束) ---
        // ↓↓↓↓↓↓ 替换掉 V31.0c 的 showManageRegistrationsView 方法 ↓↓↓↓↓↓
        /**
         * V33.0 升级版:
         * 显示“报名管理”界面 (Admin), 支持筛选和导出
         */
        private void showManageRegistrationsView() {
            // 1. (V33.0) 获取所有竞赛列表 (用于填充筛选下拉框)
            // (我们假设 getAllCompetitions 不需要 userId 参数)
            List<Competition> allCompetitions = competitionDAO.getAllCompetitions(null, null, null);
    
            // 2. (V33.0) 初始加载: 获取【未筛选】的报名详情
            List<Map<String, Object>> initialRegistrations = registrationDAO.getAllRegistrationsWithDetails(null, null);
    
            // 3. (V33.0) 创建管理界面 View, 传入竞赛列表
            ManageRegistrationsView manageView = new ManageRegistrationsView(
                    initialRegistrations,
                    allCompetitions, // <-- 传入竞赛列表
                    this::handleUpdateRegistrationStatus // 审核指令不变
            );
    
            // --- 4. (V33.0) 绑定筛选按钮 ---
            manageView.getFilterButton().setOnAction(e -> {
                // 4.1 获取筛选条件
                Competition selectedCompetition = manageView.getCompetitionFilter().getValue();
                Integer competitionIdFilter = (selectedCompetition == null) ? null : selectedCompetition.getCompetitionId();
                String userSearchTerm = manageView.getUserSearchField().getText();
    
                // 4.2 调用 DAO 获取【筛选后】的数据
                List<Map<String, Object>> filteredRegistrations = registrationDAO.getAllRegistrationsWithDetails(
                        competitionIdFilter,
                        userSearchTerm
                );
    
                // 4.3 刷新表格
                manageView.refreshTable(filteredRegistrations);
            });
            // (可选) 绑定用户搜索框回车键
            manageView.getUserSearchField().setOnAction(e -> manageView.getFilterButton().fire());
    
            // --- 5. (V33.0) 绑定导出按钮 ---
            manageView.getExportButton().setOnAction(e -> {
                // 调用新的辅助方法处理导出逻辑
                handleExportRegistrations(manageView);
            });
    
            // 6. (不变) 设置到中心
            rootLayout.setCenter(manageView.getRoot());
        }
        // ↑↑↑↑↑↑ 替换掉 V31.0c 的 showManageRegistrationsView 方法 ↑↑↑↑↑↑
        // ↑↑↑↑↑↑ 替换掉 V31.0c 的占位方法 ↑↑↑↑↑↑
    // ↓↓↓↓↓↓ 替换掉 V31.0c 的 handleUpdateRegistrationStatus 方法 ↓↓↓↓↓↓
        /**
         * V35.0a 修正: (辅助方法) 处理 Admin 点击 "批准" / "拒绝" 按钮 (调用新DAO)
         *
         * @param registrationDetail 包含报名及相关信息的 Map 对象 (来自 ManageRegistrationsView)
         * @param newStatus          目标状态 ("已通过" 或 "未通过")
         */
        private void handleUpdateRegistrationStatus(Map<String, Object> registrationDetail, String newStatus) {
            // V35.0a: 从 Map 中提取所需信息
            Registration registration = (Registration) registrationDetail.get("registration");
            Competition competition = (Competition) registrationDetail.get("competition");
            User user = (User) registrationDetail.get("user"); // 获取申请者信息
    
            // 安全检查
            if (registration == null || competition == null || user == null) {
                showAlert(Alert.AlertType.ERROR, "审核失败", "无法获取完整的报名信息！");
                return;
            }
    
            int registrationId = registration.getRegistrationId();
            int userId = user.getUserId(); // 获取申请者的 User ID
            String competitionTitle = competition.getTitle();
    
            // 在新线程中执行数据库操作
            new Thread(() -> {
                // V35.0a: 调用【新签名】的 DAO 方法
                boolean success = registrationDAO.updateRegistrationStatus(registrationId, newStatus, userId, competitionTitle);
    
                // 在 JavaFX 线程更新 UI
                Platform.runLater(() -> {
                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "审核成功", "报名状态已更新为: " + newStatus);
                        // 刷新 Admin 报名管理界面
                        showManageRegistrationsView(); // 刷新逻辑不变
                    } else {
                        showAlert(Alert.AlertType.ERROR, "审核失败", "数据库操作失败，请重试。");
                    }
                });
            }).start();
        }
        // ↑↑↑↑↑↑ 替换掉 V31.0c 的 handleUpdateRegistrationStatus 方法 ↑↑↑↑↑↑
        // --- V33.0 新增方法 (开始) ---
    
        /**
         * V33.0 新增: (辅助方法)
         * 处理 Admin 点击 "导出为 CSV..." 按钮
         *
         * @param manageView 当前 Admin 界面的引用 (用于获取筛选条件)
         */
        private void handleExportRegistrations(ManageRegistrationsView manageView) {
            // 1. 获取当前的筛选条件 (与 filterButton 逻辑一致)
            Competition selectedCompetition = manageView.getCompetitionFilter().getValue();
            Integer competitionIdFilter = (selectedCompetition == null) ? null : selectedCompetition.getCompetitionId();
            String userSearchTerm = manageView.getUserSearchField().getText();
    
            // 2. 再次调用 DAO 获取【准确的、筛选后的】数据用于导出
            List<Map<String, Object>> dataToExport = registrationDAO.getAllRegistrationsWithDetails(
                    competitionIdFilter,
                    userSearchTerm
            );
    
            if (dataToExport.isEmpty()) {
                showAlert(Alert.AlertType.INFORMATION, "导出", "当前筛选条件下没有报名记录可导出。");
                return;
            }
    
            // 3. 弹出文件保存对话框
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("导出报名记录为 CSV");
            // 设置默认文件名
            String defaultFileName = "报名记录";
            if (selectedCompetition != null) defaultFileName += "_" + selectedCompetition.getTitle();
            if (userSearchTerm != null && !userSearchTerm.isEmpty()) defaultFileName += "_搜索" + userSearchTerm;
            defaultFileName += ".csv";
            fileChooser.setInitialFileName(defaultFileName);
            // 设置文件类型过滤器
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV 文件 (*.csv)", "*.csv"));
    
            Stage currentStage = (Stage) rootLayout.getScene().getWindow();
            File file = fileChooser.showSaveDialog(currentStage);
    
            // 4. 如果用户选择了文件路径
            if (file != null) {
                // 5. 在新线程中执行 CSV 生成和写入
                new Thread(() -> {
                    try (Writer writer = new FileWriter(file)) {
                        // 5.1 写入 CSV 头部 (注意包含中文可能需要 UTF-8 with BOM)
                        // 为了简单起见，我们先用标准 UTF-8
                        writer.write("报名ID,竞赛名称,申请人用户名,学号,专业,报名状态,提交时间\n");
    
                        // 5.2 遍历数据，格式化并写入每一行
                        for (Map<String, Object> record : dataToExport) {
                            Registration reg = (Registration) record.get("registration");
                            Competition comp = (Competition) record.get("competition");
                            User user = (User) record.get("user");
    
                            String[] line = {
                                    String.valueOf(reg.getRegistrationId()),
                                    escapeCsvField(comp.getTitle()),
                                    escapeCsvField(user.getUsername()),
                                    escapeCsvField(user.getStudentId()),
                                    escapeCsvField(user.getMajor()),
                                    escapeCsvField(reg.getStatus()),
                                    reg.getSubmittedAt() != null ? reg.getSubmittedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "" // 使用标准格式
                            };
                            writer.write(String.join(",", line) + "\n");
                        }
    
                        // 6. 在 JavaFX 线程显示成功消息
                        Platform.runLater(() -> {
                            showAlert(Alert.AlertType.INFORMATION, "导出成功", "报名记录已成功导出到:\n" + file.getAbsolutePath());
                        });
    
                    } catch (IOException e) {
                        e.printStackTrace();
                        Platform.runLater(() -> {
                            showAlert(Alert.AlertType.ERROR, "导出失败", "写入文件时发生错误！");
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(() -> {
                            showAlert(Alert.AlertType.ERROR, "导出失败", "发生未知错误！");
                        });
                    }
                }).start();
            }
        }
    
        /**
         * V33.0 新增: (辅助方法)
         * 为 CSV 字段添加必要的转义 (双引号)
         * 如果字段包含逗号、双引号或换行符，则需要用双引号括起来，并将字段内的双引号替换为两个双引号。
         */
        private String escapeCsvField(String field) {
            if (field == null) return "";
            if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
                return "\"" + field.replace("\"", "\"\"") + "\"";
            } else {
                return field;
            }
        }
    
        // --- V33.0 新增方法 (结束) ---
        // --- V31.0c 新增方法 (结束) ---
        // --- V34.0 新增方法 (开始) ---
    
        /**
         * V34.0 新增: (辅助方法)
         * 处理用户点击 "编辑奖项" 按钮，弹出编辑窗口
         *
         * @param registrationDetail 包含报名信息、竞赛信息等的 Map 对象 (来自 DAO)
         */
        private void handleEditAward(Map<String, Object> registrationDetail) {
            // 1. 从 Map 中提取需要的信息
            // (我们需要确保 DAO 返回了 registration_id, registration_award 和 competition)
            Integer registrationId = (Integer) registrationDetail.get("registration_id");
            String currentAward = (String) registrationDetail.get("registration_award");
            Competition competition = (Competition) registrationDetail.get("competition");
    
            // 安全检查
            if (registrationId == null || competition == null) {
                showAlert(Alert.AlertType.ERROR, "错误", "无法获取报名记录ID或竞赛信息！");
                return;
            }
    
            // 2. 创建编辑 View (骨架)
            AwardEditView editView = new AwardEditView(competition.getTitle(), currentAward);
    
            // 3. 创建弹窗 Stage
            Stage dialogStage = new Stage();
            dialogStage.setTitle("编辑获奖情况");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(rootLayout.getScene().getWindow());
    
            // 4. 创建编辑 Controller (灵魂)
            new AwardEditController(
                    dialogStage,
                    editView,
                    registrationDAO, // MainController 持有 DAO
                    registrationId   // 传入要更新的报名 ID
            );
    
            // 5. 显示弹窗
            Scene scene = new Scene(editView.getRoot());
            dialogStage.setScene(scene);
            dialogStage.showAndWait(); // 等待弹窗关闭
    
            // 6. 弹窗关闭后，刷新“我的报名”列表以显示更新后的奖项
            showMyRegistrationsView();
        }
    
        // --- V34.0 新增方法 (结束) ---
        // --- V35.0b 新增方法 (开始) ---
    
        /**
         * V35.0b 新增: 查询未读通知数量并更新按钮角标
         */
        private void updateNotificationBadge() {
            // 在后台线程查询数量
            new Thread(() -> {
                int unreadCount = notificationDAO.countUnreadNotifications(loggedInUser.getUserId());
    
                // 在 JavaFX 线程更新 UI
                Platform.runLater(() -> {
                    Button notificationBtn = mainView.getNotificationButton();
                    if (unreadCount >= 0) { // 检查 DAO 调用是否成功
                        notificationBtn.setText("🔔 通知 (" + unreadCount + ")");
                        // 如果有未读消息，可以改变样式强调，例如加粗或变色
                        if (unreadCount > 0) {
                            notificationBtn.setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;"); // 红色粗体
                        } else {
                            notificationBtn.setStyle("-fx-text-fill: #007bff; -fx-font-weight: bold;"); // 恢复蓝色
                        }
                        notificationBtn.setDisable(false); // 启用按钮
                    } else {
                        // DAO 查询失败
                        notificationBtn.setText("🔔 通知 (错误)");
                        notificationBtn.setStyle("-fx-text-fill: grey;"); // 灰色表示异常
                        notificationBtn.setDisable(true); // 禁用按钮
                        System.err.println("错误：无法获取未读通知数量！");
                    }
                });
            }).start();
        }
        // ↓↓↓↓↓↓ 替换掉 V35.0b 的占位方法 ↓↓↓↓↓↓
        // ↓↓↓↓↓↓ 替换掉 V35.0d 的 showNotificationList 方法 ↓↓↓↓↓↓
        /**
         * V35.0e 修正版: 显示通知列表弹窗
         * 修正: 正确设置 Controller 对 View 的引用
         */
        private void showNotificationList() {
            // 1. (不变) 先从 DAO 获取【所有】通知
            new Thread(() -> {
                List<Notification> initialNotifications = notificationDAO.getAllNotificationsByUserId(loggedInUser.getUserId());

                Platform.runLater(() -> {
                    // 2. 创建弹窗 Stage (不变)
                    Stage notificationStage = new Stage();

                    // 3. 创建 Controller 实例 (V35.0e 修改: 不再传入 null for view)
                    NotificationListController notificationController = new NotificationListController(
                            notificationStage,
                            // null, // <-- V35.0e 移除
                            notificationDAO,
                            loggedInUser,
                            this::updateNotificationBadge // 回调不变
                    );

                    // 4. 创建 View (骨架) (不变)
                    NotificationListView notificationView = new NotificationListView(
                            initialNotifications,
                            notificationController::handleMarkOneRead,
                            notificationController::handleMarkAllRead
                    );

                    // --- 5. V35.0e 新增: 将 View 设置回 Controller ---
                    notificationController.setView(notificationView); // <-- 关键修正！

                    // 6. 设置弹窗属性 (不变)
                    notificationStage.setTitle("我的通知");
                    notificationStage.initModality(Modality.WINDOW_MODAL);
                    notificationStage.initOwner(rootLayout.getScene().getWindow());
                    notificationStage.setResizable(false);

                    // 7. 显示弹窗 (不变)
                    Scene scene = new Scene(notificationView.getRoot());
                    notificationStage.setScene(scene);
                    notificationStage.showAndWait();

                });
            }).start();
        }
        // ↑↑↑↑↑↑ 替换掉 V35.0d 的 showNotificationList 方法 ↑↑↑↑↑↑
        // ↓↓↓↓↓↓ 替换掉 V36.0 的 showCompetitionDetailDialog 方法 ↓↓↓↓↓↓
        /**
         * V38.0 升级: (辅助方法)
         * 显示竞赛详情弹窗 (包含"相似竞赛"推荐)
         * @param competition 要查看详情的竞赛
         */
        private void showCompetitionDetailDialog(Competition competition) {

            // --- 1. (V38.0 新增) 调用 DAO 获取"相似"列表 ---
            // (我们的"取巧"方案: "相似" = "同类别")
            List<Competition> similarList = competitionDAO.getSimilarCompetitions(
                    competition.getCategory(),      // 传入类别
                    competition.getCompetitionId()  // 传入 ID (用于排除自己)
            );

            // --- 2. (V38.0 升级) 创建详情 View, 传入"相似"列表 ---
            // (这里调用的是 V38.0 的新构造函数)
            CompetitionDetailView detailView = new CompetitionDetailView(competition, similarList);

            // --- 3. (不变) 创建弹窗 Stage ---
            Stage dialogStage = new Stage();
            dialogStage.setTitle("竞赛详情: " + competition.getTitle());
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(rootLayout.getScene().getWindow());

            // --- 4. (不变) 显示弹窗 ---
            Scene scene = new Scene(detailView.getRoot());
            dialogStage.setScene(scene);

            // (不变) 为弹窗设置最小尺寸
            dialogStage.setMinWidth(520);
            dialogStage.setMinHeight(450);

            dialogStage.showAndWait(); // 显示并等待关闭
        }
        // ↑↑↑↑↑↑ 替换掉 V36.0 的 showCompetitionDetailDialog 方法 ↑↑↑↑↑↑



        // --- V35.0c 新增方法 (结束) ---
        public BorderPane getRootLayout() {
            return rootLayout;
        }
    }// <-- 这是 MainController 类的最后一个 }，确保 getRootLayout() 在它上面