package com.competition.util;

import com.competition.model.Competition;
import org.jsoup.Jsoup; // <-- V20.0: Jsoup 核心库
import org.jsoup.nodes.Document; // <-- V20.0: 代表整个 HTML 文档
import org.jsoup.nodes.Element; // <-- V20.0: 代表 HTML 元素 (如 <div>, <a>)
import org.jsoup.select.Elements; // <-- V20.0: 代表多个元素的集合

import java.io.IOException;
import java.time.LocalDateTime; // <-- V20.0: 用于设置默认日期
import java.time.format.DateTimeFormatter; // <-- V20.0: (可选) 用于解析日期
import java.util.ArrayList;
import java.util.List;

/**
 * V20.0 新增: 网络爬虫工具类
 * 使用 Jsoup 库从指定 URL 爬取竞赛信息。
 */
public class WebCrawler {

    // (可选) 定义一个日期格式化器，尝试解析日期
    // 注意: 这需要根据目标网站的日期格式进行调整
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * V20.0 核心方法: 爬取指定 URL 的竞赛信息
     *
     * !!! 重要提示 !!!
     * 这个方法是一个【示例模板】。您需要根据【目标网站的实际 HTML 结构】
     * 来修改下面的【CSS 选择器】(例如 ".news-item", "h3 a", ".publish-date")。
     *
     * @param url 要爬取的网页地址
     * @return 爬取到的 Competition 对象列表 (可能包含不完整信息)
     */
    public List<Competition> scrapeCompetitions(String url) {
        List<Competition> scrapedList = new ArrayList<>();

        try {
            // 1. (V20.0) 使用 Jsoup 连接到 URL 并获取 HTML 文档
            //    .timeout(10000) 设置 10 秒超时
            //    .get() 发送 GET 请求并解析响应
            System.out.println("正在连接到: " + url); // 打印日志
            Document doc = Jsoup.connect(url).timeout(10000).get();
            System.out.println("连接成功，开始解析...");

            // 2. (V20.0) ***【!!!需要您修改!!!】***
            //    使用 CSS 选择器定位包含【每条竞赛信息】的【父元素】
            //    使用 CSS 选择器定位包含【每条竞赛信息】的【父元素】
            //    对应 HTML 中的 <div id=x>
            Elements competitionItems = doc.select("div#index div#x"); // <-- V20.0 修改: 选择 id=index 下的所有 id=x 的 div

            // 如果选择器错误，这里会是空的
            if (competitionItems.isEmpty()) {
                System.err.println("警告: 在 " + url + " 未找到任何匹配项 (选择器: div.news-item)。请检查选择器是否正确！");
                return scrapedList; // 返回空列表
            } else {
                System.out.println("找到 " + competitionItems.size() + " 个可能项目，开始提取...");
            }

            // 3. (V20.0) 遍历找到的每个父元素
            for (Element item : competitionItems) {
                Competition comp = new Competition();

                // 4. (V20.0) ***【!!!需要您修改!!!】***
                //    在【父元素内部】使用 CSS 选择器定位并提取【具体信息】

                // 提取【标题】
                try {
                    // V20.0 修改: 选择 id=z 下的第一个 a 标签
                    String title = item.selectFirst("div#z a").text(); // <-- V20.0 修改
                    comp.setTitle(title.trim());
                } catch (NullPointerException e) {
                    System.err.println("警告: 提取标题失败 (选择器: div#z a)。跳过此项。HTML 片段: " + item.html().substring(0, Math.min(item.html().length(), 100)));
                    continue;
                }

                // 提取【链接】
                try {
                    // V20.0 修改: 选择 id=z 下的第一个 a 标签
                    String link = item.selectFirst("div#z a").absUrl("href"); // <-- V20.0 修改
                    comp.setDescription("原文链接: " + link);
                } catch (NullPointerException e) {
                    System.err.println("提示: 提取链接失败 (选择器: div#z a)。");
                    comp.setDescription("原文链接: 未找到");
                }


                // 示例 c: 提取【发布日期】(假设日期在 <span class="publish-date"> 里)
                // 提取【发布日期】(用作临时截止日期)
                try {
                    // V20.0 修改: 选择 id=t 下的 span 标签
                    String dateSpanText = item.selectFirst("li#t span").text(); // <-- V20.0 修改

                    // V20.0 新增: 从 "来自：... MM-dd" 中提取 "MM-dd"
                    String dateStr = "";
                    int lastSpaceIndex = dateSpanText.lastIndexOf(" ");
                    if (lastSpaceIndex != -1 && lastSpaceIndex < dateSpanText.length() - 1) {
                        dateStr = dateSpanText.substring(lastSpaceIndex + 1); // 获取最后一个空格后的部分
                    }

                    // V20.0 新增: 假设年份是当前年份 (这是一个简化)
                    int currentYear = LocalDateTime.now().getYear();
                    LocalDateTime publishDate = LocalDateTime.parse(currentYear + "-" + dateStr + " 00:00:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                    // 假设截止日期是发布日期后 30 天
                    comp.setDeadline(publishDate.plusDays(30));

                } catch (Exception e) {
                    System.err.println("警告: 提取或解析发布日期失败 (选择器: li#t span)。将使用当前时间作为截止日期。原始文本: [" + (item.selectFirst("li#t span") != null ? item.selectFirst("li#t span").text() : "null") + "]");
                    comp.setDeadline(LocalDateTime.now().plusDays(7)); // 默认7天后截止
                }

                // 5. (V20.0) 设置【默认值】(因为很多信息爬虫难以直接获取)
                comp.setOrganizer("待补充");
                comp.setCategory("待分类"); // 我们之后可以在"竞赛管理"里手动修改
                comp.setLevel("待定级");

                // 6. (V20.0) 将这个 (可能不完整的) Competition 对象添加到列表
                System.out.println("提取成功: " + comp.getTitle());
                scrapedList.add(comp);
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("连接或读取 URL 时出错: " + url);
        } catch (Exception e) {
            // 捕获其他潜在错误 (例如选择器语法错误)
            e.printStackTrace();
            System.err.println("爬取过程中发生未知错误！");
        }

        System.out.println("爬取完成，共提取到 " + scrapedList.size() + " 条记录。");
        return scrapedList;
    }

    // (主方法，用于独立测试爬虫，可选)
    public static void main(String[] args) {
        WebCrawler crawler = new WebCrawler();
        // !!! 请替换为您要测试的目标网址 !!!
        String testUrl = "http://bisai.172xiaoyuan.com/"; // <-- V20.0 修改

        // !!! 请根据 testUrl 的 HTML 结构，修改 scrapeCompetitions 方法里的 CSS 选择器 !!!

        List<Competition> results = crawler.scrapeCompetitions(testUrl);

        if (results.isEmpty()) {
            System.out.println("未爬取到任何数据，请检查 URL 和 CSS 选择器。");
        } else {
            System.out.println("\n--- 爬取结果 ---");
            for (Competition c : results) {
                System.out.println("标题: " + c.getTitle());
                System.out.println("描述(链接): " + c.getDescription());
                System.out.println("估算截止日期: " + c.getDeadline());
                System.out.println("---");
            }
        }
    }
}