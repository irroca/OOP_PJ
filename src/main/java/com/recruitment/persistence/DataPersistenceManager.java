package com.recruitment.persistence;

import com.recruitment.model.entity.*;
import com.recruitment.model.valueobject.*;
import com.recruitment.enums.*;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * JSON数据持久化管理器
 * 使用简单的JSON格式保存和加载数据
 * 展示序列化/反序列化概念
 */
public class DataPersistenceManager {

    private static final DateTimeFormatter DATE_FORMATTER = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    
    private final String dataDirectory;

    public DataPersistenceManager(String dataDirectory) {
        this.dataDirectory = dataDirectory;
        ensureDirectoryExists();
    }

    /**
     * 确保数据目录存在
     */
    private void ensureDirectoryExists() {
        File dir = new File(dataDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * 保存用户数据
     */
    public void saveUsers(Collection<User> users) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("[\n");
        
        Iterator<User> it = users.iterator();
        while (it.hasNext()) {
            User user = it.next();
            json.append(userToJson(user));
            if (it.hasNext()) json.append(",");
            json.append("\n");
        }
        
        json.append("]");
        
        writeFile("users.json", json.toString());
    }

    /**
     * 保存职位数据
     */
    public void saveJobs(Collection<Job> jobs) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("[\n");
        
        Iterator<Job> it = jobs.iterator();
        while (it.hasNext()) {
            Job job = it.next();
            json.append(jobToJson(job));
            if (it.hasNext()) json.append(",");
            json.append("\n");
        }
        
        json.append("]");
        
        writeFile("jobs.json", json.toString());
    }

    /**
     * 保存申请数据
     */
    public void saveApplications(Collection<Application> applications) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("[\n");
        
        Iterator<Application> it = applications.iterator();
        while (it.hasNext()) {
            Application app = it.next();
            json.append(applicationToJson(app));
            if (it.hasNext()) json.append(",");
            json.append("\n");
        }
        
        json.append("]");
        
        writeFile("applications.json", json.toString());
    }

    /**
     * 保存所有数据
     */
    public void saveAll(Collection<User> users, Collection<Job> jobs, 
                        Collection<Application> applications) throws IOException {
        saveUsers(users);
        saveJobs(jobs);
        saveApplications(applications);
        System.out.println("所有数据已保存到目录: " + dataDirectory);
    }

    /**
     * 将User对象转换为JSON字符串
     */
    private String userToJson(User user) {
        StringBuilder json = new StringBuilder();
        json.append("  {\n");
        json.append(String.format("    \"userId\": \"%s\",\n", escapeJson(user.getUserId())));
        json.append(String.format("    \"username\": \"%s\",\n", escapeJson(user.getUsername())));
        json.append(String.format("    \"email\": \"%s\",\n", escapeJson(user.getEmail())));
        json.append(String.format("    \"phone\": \"%s\",\n", escapeJson(user.getPhone())));
        json.append(String.format("    \"userType\": \"%s\",\n", user.getUserType().name()));
        json.append(String.format("    \"status\": \"%s\",\n", user.getStatus().name()));
        json.append(String.format("    \"lastLoginTime\": \"%s\"", 
                user.getLastLoginTime() != null ? user.getLastLoginTime().format(DATE_FORMATTER) : ""));
        
        // 根据用户类型添加特定字段
        if (user instanceof JobSeeker seeker) {
            json.append(",\n");
            json.append(String.format("    \"realName\": \"%s\"", 
                    escapeJson(seeker.getUsername())));
        } else if (user instanceof Recruiter recruiter) {
            json.append(",\n");
            json.append(String.format("    \"company\": \"%s\"", 
                    escapeJson(recruiter.getUsername())));
        }
        
        json.append("\n  }");
        return json.toString();
    }

    /**
     * 将Job对象转换为JSON字符串
     */
    private String jobToJson(Job job) {
        StringBuilder json = new StringBuilder();
        json.append("  {\n");
        json.append(String.format("    \"jobId\": \"%s\",\n", escapeJson(job.getJobId())));
        json.append(String.format("    \"title\": \"%s\",\n", escapeJson(job.getTitle())));
        json.append(String.format("    \"companyName\": \"%s\",\n", escapeJson(job.getCompanyName())));
        json.append(String.format("    \"location\": \"%s\",\n", escapeJson(job.getLocation())));
        json.append(String.format("    \"description\": \"%s\",\n", escapeJson(job.getDescription())));
        json.append(String.format("    \"requirements\": \"%s\",\n", 
                escapeJson(String.join("; ", job.getRequirements()))));
        json.append(String.format("    \"status\": \"%s\",\n", job.getStatus().name()));
        json.append(String.format("    \"publishTime\": \"%s\",\n", 
                job.getPublishTime() != null ? job.getPublishTime().format(DATE_FORMATTER) : ""));
        json.append(String.format("    \"applicationCount\": %d,\n", job.getApplications().size()));
        
        // 薪资范围
        if (job.getSalaryRange() != null) {
            json.append(String.format("    \"salaryMin\": %.0f,\n", job.getSalaryRange().getMinSalary()));
            json.append(String.format("    \"salaryMax\": %.0f,\n", job.getSalaryRange().getMaxSalary()));
            json.append(String.format("    \"salaryCurrency\": \"%s\"\n", job.getSalaryRange().getCurrency()));
        }
        
        json.append("  }");
        return json.toString();
    }

    /**
     * 将Application对象转换为JSON字符串
     */
    private String applicationToJson(Application app) {
        StringBuilder json = new StringBuilder();
        json.append("  {\n");
        json.append(String.format("    \"applicationId\": \"%s\",\n", escapeJson(app.getApplicationId())));
        json.append(String.format("    \"status\": \"%s\",\n", app.getStatus().name()));
        json.append(String.format("    \"matchScore\": %.2f,\n", app.getMatchScore()));
        json.append(String.format("    \"applyTime\": \"%s\"\n", 
                app.getApplyTime().format(DATE_FORMATTER)));
        json.append("  }");
        return json.toString();
    }

    /**
     * 转义JSON特殊字符
     */
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }

    /**
     * 写入文件
     */
    private void writeFile(String fileName, String content) throws IOException {
        String filePath = dataDirectory + File.separator + fileName;
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), "UTF-8"))) {
            writer.write(content);
        }
    }

    /**
     * 读取文件内容
     */
    private String readFile(String fileName) throws IOException {
        String filePath = dataDirectory + File.separator + fileName;
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    /**
     * 检查数据文件是否存在
     */
    public boolean hasExistingData() {
        File usersFile = new File(dataDirectory + File.separator + "users.json");
        return usersFile.exists();
    }

    /**
     * 导出数据摘要
     */
    public String exportSummary(Collection<User> users, Collection<Job> jobs, 
                                Collection<Application> applications) {
        StringBuilder summary = new StringBuilder();
        summary.append("========================================\n");
        summary.append("        智能招聘系统数据摘要\n");
        summary.append("========================================\n");
        summary.append(String.format("导出时间: %s\n", LocalDateTime.now().format(DATE_FORMATTER)));
        summary.append("----------------------------------------\n");
        summary.append(String.format("用户总数: %d\n", users.size()));
        
        long seekerCount = users.stream()
                .filter(u -> u.getUserType() == UserType.JOB_SEEKER).count();
        long recruiterCount = users.stream()
                .filter(u -> u.getUserType() == UserType.RECRUITER).count();
        long adminCount = users.stream()
                .filter(u -> u.getUserType() == UserType.ADMIN).count();
        
        summary.append(String.format("  - 求职者: %d\n", seekerCount));
        summary.append(String.format("  - 招聘者: %d\n", recruiterCount));
        summary.append(String.format("  - 管理员: %d\n", adminCount));
        summary.append("----------------------------------------\n");
        summary.append(String.format("职位总数: %d\n", jobs.size()));
        
        long recruitingJobs = jobs.stream()
                .filter(j -> j.getStatus() == JobStatus.RECRUITING).count();
        long publishedJobs = jobs.stream()
                .filter(j -> j.getStatus() == JobStatus.PUBLISHED).count();
        
        summary.append(String.format("  - 招聘中: %d\n", recruitingJobs));
        summary.append(String.format("  - 已发布: %d\n", publishedJobs));
        summary.append("----------------------------------------\n");
        summary.append(String.format("申请总数: %d\n", applications.size()));
        
        Map<ApplicationStatus, Long> statusCounts = new HashMap<>();
        for (Application app : applications) {
            statusCounts.merge(app.getStatus(), 1L, Long::sum);
        }
        for (Map.Entry<ApplicationStatus, Long> entry : statusCounts.entrySet()) {
            summary.append(String.format("  - %s: %d\n", 
                    entry.getKey().getDescription(), entry.getValue()));
        }
        
        summary.append("========================================\n");
        
        return summary.toString();
    }
}
