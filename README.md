# 大学生竞赛信息聚合与报名系统

一个基于 JavaFX 的桌面端课程项目，面向“竞赛信息聚合 + 在线报名 + 组队协作 + 资源共享”场景。

## 技术栈

- Java 17
- JavaFX 17
- Maven
- MySQL 8
- Jsoup

## 核心功能

- 用户注册登录与个人信息管理
- 竞赛浏览、搜索筛选、推荐展示
- 在线报名与报名材料上传
- 组队创建、申请加入、团队管理
- 日程管理与时间冲突检测
- 资源中心（上传、下载、评论、评分、收藏）
- 通知中心与未读角标
- 管理端功能（竞赛/资源/报名审核）
- 统计分析与基础可视化
- 爬虫采集竞赛信息并入库

## 项目结构

- `src/main/java/com/competition/app`：程序入口
- `src/main/java/com/competition/controller`：业务控制层
- `src/main/java/com/competition/db`：数据访问层（DAO）
- `src/main/java/com/competition/model`：实体模型
- `src/main/java/com/competition/view`：JavaFX 界面层
- `src/main/resources`：样式、图片、配置文件

## 快速启动

1. 安装 Java 17 和 MySQL 8。
2. 创建项目所需数据库及数据表。
3. 复制配置模板：
   - 复制 `src/main/resources/config.example.properties`
   - 新建 `src/main/resources/config.properties`
4. 在 `config.properties` 中填写本地数据库账号和密码。
5. 运行项目：
   - `mvn clean javafx:run`

## 注意事项

- `config.properties` 已被 Git 忽略，避免数据库凭据泄露。
- 运行时上传目录和编译产物已通过 `.gitignore` 过滤，不会默认提交。


