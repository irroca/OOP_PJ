package com.recruitment.util;

import com.recruitment.model.entity.*;
import com.recruitment.service.RecruitmentService;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * HTML报告生成器
 * 生成可视化的招聘数据报告
 */
public class HtmlReportGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 生成完整的系统报告
     */
    public static String generateSystemReport(RecruitmentService service) {
        StringBuilder html = new StringBuilder();
        
        // HTML头部
        html.append(generateHtmlHead("智能招聘系统 - 数据报告"));
        
        html.append("<body>\n");
        html.append("<div class='container'>\n");
        
        // 标题
        html.append("<h1>🏢 智能招聘系统数据报告</h1>\n");
        html.append("<p class='timestamp'>生成时间: ")
            .append(LocalDateTime.now().format(DATE_FORMATTER))
            .append("</p>\n");
        
        // 统计概览卡片
        html.append(generateOverviewCards(service));
        
        // 用户列表
        html.append(generateUserSection(service));
        
        // 职位列表
        html.append(generateJobSection(service));
        
        // 申请列表
        html.append(generateApplicationSection(service));
        
        // 页脚
        html.append("<footer>\n");
        html.append("<p>智能招聘系统 - 面向对象技术课程项目</p>\n");
        html.append("</footer>\n");
        
        html.append("</div>\n");
        html.append("</body>\n</html>");
        
        return html.toString();
    }

    /**
     * 生成HTML头部样式
     */
    private static String generateHtmlHead(String title) {
        return """
            <!DOCTYPE html>
            <html lang="zh-CN">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>%s</title>
                <style>
                    * { margin: 0; padding: 0; box-sizing: border-box; }
                    body {
                        font-family: 'Segoe UI', 'Microsoft YaHei', sans-serif;
                        background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                        min-height: 100vh;
                        padding: 20px;
                    }
                    .container {
                        max-width: 1200px;
                        margin: 0 auto;
                        background: white;
                        border-radius: 20px;
                        padding: 30px;
                        box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                    }
                    h1 {
                        color: #333;
                        text-align: center;
                        margin-bottom: 10px;
                        font-size: 2.5em;
                    }
                    h2 {
                        color: #667eea;
                        border-bottom: 3px solid #667eea;
                        padding-bottom: 10px;
                        margin: 30px 0 20px;
                    }
                    .timestamp {
                        text-align: center;
                        color: #888;
                        margin-bottom: 30px;
                    }
                    .cards {
                        display: grid;
                        grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
                        gap: 20px;
                        margin-bottom: 30px;
                    }
                    .card {
                        background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                        color: white;
                        padding: 25px;
                        border-radius: 15px;
                        text-align: center;
                        box-shadow: 0 10px 30px rgba(102,126,234,0.3);
                        transition: transform 0.3s;
                    }
                    .card:hover { transform: translateY(-5px); }
                    .card .number {
                        font-size: 3em;
                        font-weight: bold;
                        display: block;
                    }
                    .card .label {
                        font-size: 1.1em;
                        opacity: 0.9;
                    }
                    table {
                        width: 100%%;
                        border-collapse: collapse;
                        margin-top: 15px;
                        background: white;
                        border-radius: 10px;
                        overflow: hidden;
                        box-shadow: 0 5px 20px rgba(0,0,0,0.1);
                    }
                    th {
                        background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                        color: white;
                        padding: 15px;
                        text-align: left;
                    }
                    td {
                        padding: 12px 15px;
                        border-bottom: 1px solid #eee;
                    }
                    tr:hover { background: #f8f9ff; }
                    .status {
                        padding: 5px 12px;
                        border-radius: 20px;
                        font-size: 0.85em;
                        font-weight: bold;
                    }
                    .status-success { background: #d4edda; color: #155724; }
                    .status-warning { background: #fff3cd; color: #856404; }
                    .status-danger { background: #f8d7da; color: #721c24; }
                    .status-info { background: #d1ecf1; color: #0c5460; }
                    .progress-bar {
                        background: #e9ecef;
                        border-radius: 10px;
                        height: 20px;
                        overflow: hidden;
                    }
                    .progress-fill {
                        height: 100%%;
                        background: linear-gradient(90deg, #667eea, #764ba2);
                        transition: width 0.5s;
                    }
                    footer {
                        text-align: center;
                        margin-top: 40px;
                        padding-top: 20px;
                        border-top: 1px solid #eee;
                        color: #888;
                    }
                    .empty-state {
                        text-align: center;
                        padding: 40px;
                        color: #888;
                    }
                </style>
            </head>
            """.formatted(title);
    }

    /**
     * 生成统计概览卡片
     */
    private static String generateOverviewCards(RecruitmentService service) {
        int userCount = service.getAllUsers().size();
        int jobCount = service.getAllJobs().size();
        int appCount = service.getAllApplications().size();
        
        // 计算录用率
        long offeredCount = service.getAllApplications().stream()
                .filter(a -> a.getStatus().name().equals("OFFERED"))
                .count();
        String offerRate = appCount > 0 ? 
                String.format("%.1f%%", (float) offeredCount / appCount * 100) : "0%";
        
        return """
            <div class="cards">
                <div class="card">
                    <span class="number">%d</span>
                    <span class="label">👥 注册用户</span>
                </div>
                <div class="card">
                    <span class="number">%d</span>
                    <span class="label">📋 发布职位</span>
                </div>
                <div class="card">
                    <span class="number">%d</span>
                    <span class="label">📤 投递申请</span>
                </div>
                <div class="card">
                    <span class="number">%s</span>
                    <span class="label">🎯 录用率</span>
                </div>
            </div>
            """.formatted(userCount, jobCount, appCount, offerRate);
    }

    /**
     * 生成用户部分
     */
    private static String generateUserSection(RecruitmentService service) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>👥 用户列表</h2>\n");
        
        Collection<User> users = service.getAllUsers();
        if (users.isEmpty()) {
            sb.append("<div class='empty-state'>暂无用户数据</div>\n");
            return sb.toString();
        }
        
        sb.append("<table>\n");
        sb.append("<tr><th>用户名</th><th>类型</th><th>邮箱</th><th>状态</th></tr>\n");
        
        for (User user : users) {
            String statusClass = user.getStatus().name().contains("ACTIVE") ? 
                    "status-success" : "status-warning";
            sb.append(String.format(
                "<tr><td>%s</td><td>%s</td><td>%s</td><td><span class='status %s'>%s</span></td></tr>\n",
                user.getUsername(),
                user.getUserType().getDescription(),
                user.getEmail() != null ? user.getEmail() : "-",
                statusClass,
                user.getStatus().getDescription()
            ));
        }
        
        sb.append("</table>\n");
        return sb.toString();
    }

    /**
     * 生成职位部分
     */
    private static String generateJobSection(RecruitmentService service) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>📋 职位列表</h2>\n");
        
        Collection<Job> jobs = service.getAllJobs();
        if (jobs.isEmpty()) {
            sb.append("<div class='empty-state'>暂无职位数据</div>\n");
            return sb.toString();
        }
        
        sb.append("<table>\n");
        sb.append("<tr><th>职位名称</th><th>公司</th><th>薪资</th><th>地点</th><th>状态</th><th>申请数</th></tr>\n");
        
        for (Job job : jobs) {
            String statusClass = job.getStatus().canAcceptApplication() ? 
                    "status-success" : "status-info";
            sb.append(String.format(
                "<tr><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td><span class='status %s'>%s</span></td><td>%d</td></tr>\n",
                job.getTitle(),
                job.getCompanyName(),
                job.getSalaryRange().toString(),
                job.getLocation(),
                statusClass,
                job.getStatus().getDescription(),
                job.getApplications().size()
            ));
        }
        
        sb.append("</table>\n");
        return sb.toString();
    }

    /**
     * 生成申请部分
     */
    private static String generateApplicationSection(RecruitmentService service) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h2>📤 申请记录</h2>\n");
        
        Collection<Application> applications = service.getAllApplications();
        if (applications.isEmpty()) {
            sb.append("<div class='empty-state'>暂无申请数据</div>\n");
            return sb.toString();
        }
        
        sb.append("<table>\n");
        sb.append("<tr><th>申请ID</th><th>状态</th><th>匹配分数</th><th>申请时间</th></tr>\n");
        
        for (Application app : applications) {
            String statusClass = switch (app.getStatus().name()) {
                case "OFFERED" -> "status-success";
                case "REJECTED", "AI_REJECTED" -> "status-danger";
                case "AI_PASSED", "INTERVIEW_COMPLETED" -> "status-info";
                default -> "status-warning";
            };
            
            sb.append(String.format(
                "<tr><td>%s</td><td><span class='status %s'>%s</span></td>" +
                "<td><div class='progress-bar'><div class='progress-fill' style='width:%.0f%%'></div></div>%.1f%%</td>" +
                "<td>%s</td></tr>\n",
                app.getApplicationId().substring(0, 8) + "...",
                statusClass,
                app.getStatus().getDescription(),
                app.getMatchScore(),
                app.getMatchScore(),
                app.getApplyTime().format(DATE_FORMATTER)
            ));
        }
        
        sb.append("</table>\n");
        return sb.toString();
    }

    /**
     * 保存报告到文件
     */
    public static void saveReport(String html, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), "UTF-8"))) {
            writer.write(html);
        }
        System.out.println("报告已保存到: " + filePath);
    }

    /**
     * 生成并保存报告
     */
    public static String generateAndSave(RecruitmentService service, String directory) 
            throws IOException {
        String html = generateSystemReport(service);
        String fileName = "recruitment_report_" + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + 
                ".html";
        String filePath = directory + File.separator + fileName;
        saveReport(html, filePath);
        return filePath;
    }
}
