package com.recruitment.model.entity;

import com.recruitment.enums.ApplicationStatus;
import com.recruitment.enums.UserType;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 招聘者类 - 继承自User基类
 * 体现OOP的继承和多态特性
 */
public class Recruiter extends User {
    private String company;
    private String department;
    private String title;
    private List<Job> publishedJobs;
    private Map<String, Interview> interviewSchedule;

    public Recruiter(String username, String password, String email, String phone,
                     String company, String department, String title) {
        super(username, password, email, phone, UserType.RECRUITER);
        this.company = Objects.requireNonNull(company, "公司名称不能为空");
        this.department = department;
        this.title = title;
        this.publishedJobs = new ArrayList<>();
        this.interviewSchedule = new HashMap<>();
    }

    /**
     * 发布新职位
     */
    public Job publishJob(String title, String description, List<String> requirements,
                          double minSalary, double maxSalary, String location) {
        Job job = new Job(title, description, requirements, minSalary, maxSalary, 
                         location, this.userId, this.company);
        publishedJobs.add(job);
        System.out.println("职位发布成功: " + title);
        return job;
    }

    /**
     * 筛选候选人 - 根据匹配分数筛选
     */
    public List<Application> screenCandidates(Job job, double minScore) {
        List<Application> qualified = new ArrayList<>();
        for (Application app : job.getApplications()) {
            if (app.getMatchScore() >= minScore && 
                app.getStatus() == ApplicationStatus.AI_PASSED) {
                qualified.add(app);
            }
        }
        System.out.println("筛选出 " + qualified.size() + " 名符合条件的候选人");
        return qualified;
    }

    /**
     * 安排面试
     */
    public Interview scheduleInterview(Application application, LocalDateTime interviewTime,
                                       String interviewType, String interviewer) {
        Interview interview = new Interview(application.getApplicationId(), 
                                           interviewTime, interviewType, interviewer);
        
        // 更新申请状态
        application.updateStatus(ApplicationStatus.INTERVIEW_SCHEDULING);
        
        // 添加到面试安排表
        interviewSchedule.put(interview.getInterviewId(), interview);
        
        System.out.println("面试安排成功，时间: " + interviewTime);
        return interview;
    }

    /**
     * 审核申请 - 通过
     */
    public void approveApplication(Application application) {
        application.updateStatus(ApplicationStatus.INTERVIEW_SCHEDULING);
        System.out.println("申请已通过审核，进入面试安排阶段");
    }

    /**
     * 审核申请 - 拒绝
     */
    public void rejectApplication(Application application, String reason) {
        application.updateStatus(ApplicationStatus.REJECTED);
        application.addFeedback("拒绝原因: " + reason);
        System.out.println("申请已被拒绝");
    }

    /**
     * 发送录用通知
     */
    public void sendOffer(Application application) {
        if (application.getStatus() == ApplicationStatus.PENDING_OFFER) {
            application.updateStatus(ApplicationStatus.OFFERED);
            System.out.println("录用通知已发送");
        } else {
            System.out.println("当前状态无法发送录用通知");
        }
    }

    /**
     * 生成招聘报告
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("========= 招聘报告 =========\n");
        report.append("招聘者: ").append(username).append("\n");
        report.append("公司: ").append(company).append("\n");
        report.append("发布职位数: ").append(publishedJobs.size()).append("\n");
        report.append("安排面试数: ").append(interviewSchedule.size()).append("\n");
        
        int totalApplications = 0;
        int totalOffered = 0;
        for (Job job : publishedJobs) {
            totalApplications += job.getApplications().size();
            for (Application app : job.getApplications()) {
                if (app.getStatus() == ApplicationStatus.OFFERED) {
                    totalOffered++;
                }
            }
        }
        report.append("收到申请总数: ").append(totalApplications).append("\n");
        report.append("录用人数: ").append(totalOffered).append("\n");
        report.append("============================");
        
        return report.toString();
    }

    /**
     * 职位管理操作 - 暂停招聘
     */
    public void pauseJob(Job job) {
        job.pauseRecruiting();
    }

    /**
     * 职位管理操作 - 恢复招聘
     */
    public void resumeJob(Job job) {
        job.resumeRecruiting();
    }

    @Override
    public String getProfile() {
        StringBuilder sb = new StringBuilder();
        sb.append("========= 招聘者档案 =========\n");
        sb.append("用户名: ").append(username).append("\n");
        sb.append("公司: ").append(company).append("\n");
        sb.append("部门: ").append(department).append("\n");
        sb.append("职位: ").append(title).append("\n");
        sb.append("邮箱: ").append(email).append("\n");
        sb.append("发布职位数: ").append(publishedJobs.size()).append("\n");
        sb.append("==============================");
        return sb.toString();
    }

    @Override
    protected void onLoginSuccess() {
        super.onLoginSuccess();
        // 统计待处理的申请数
        int pendingCount = 0;
        for (Job job : publishedJobs) {
            for (Application app : job.getApplications()) {
                if (app.getStatus() == ApplicationStatus.PENDING_REVIEW ||
                    app.getStatus() == ApplicationStatus.AI_PASSED) {
                    pendingCount++;
                }
            }
        }
        if (pendingCount > 0) {
            System.out.println("您有 " + pendingCount + " 份待处理的申请");
        }
    }

    // Getters
    public String getCompany() {
        return company;
    }

    public String getDepartment() {
        return department;
    }

    public String getTitle() {
        return title;
    }

    public List<Job> getPublishedJobs() {
        return Collections.unmodifiableList(publishedJobs);
    }

    public Map<String, Interview> getInterviewSchedule() {
        return Collections.unmodifiableMap(interviewSchedule);
    }
}
