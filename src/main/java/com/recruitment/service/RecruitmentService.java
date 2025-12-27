package com.recruitment.service;

import com.recruitment.enums.ApplicationStatus;
import com.recruitment.model.entity.*;
import com.recruitment.service.ai.AIService;

import java.util.*;

/**
 * 招聘服务类
 * 业务服务层，协调各实体类和AI服务完成核心业务流程
 * 体现了外观模式(Facade Pattern)
 */
public class RecruitmentService {
    private Map<String, User> userRepository;
    private Map<String, Job> jobRepository;
    private Map<String, Application> applicationRepository;
    private AIService aiService;

    // 单例模式
    private static RecruitmentService instance;

    private RecruitmentService() {
        this.userRepository = new HashMap<>();
        this.jobRepository = new HashMap<>();
        this.applicationRepository = new HashMap<>();
        this.aiService = AIService.getInstance();
    }

    public static synchronized RecruitmentService getInstance() {
        if (instance == null) {
            instance = new RecruitmentService();
        }
        return instance;
    }

    // ========== 用户管理服务 ==========

    /**
     * 注册用户（通用方法，支持工厂模式创建的用户）
     */
    public void registerUser(User user) {
        if (user == null) return;
        
        // 检查用户名是否已存在
        for (User existingUser : userRepository.values()) {
            if (existingUser.getUsername().equals(user.getUsername())) {
                System.out.println("用户名已存在: " + user.getUsername());
                return;
            }
        }
        
        userRepository.put(user.getUserId(), user);
        System.out.println(user.getUserType().getDescription() + "注册成功: " + user.getUsername());
    }

    /**
     * 注册求职者
     */
    public JobSeeker registerJobSeeker(String username, String password, String email, String phone) {
        // 检查用户名是否已存在
        for (User user : userRepository.values()) {
            if (user.getUsername().equals(username)) {
                System.out.println("用户名已存在");
                return null;
            }
        }
        
        JobSeeker jobSeeker = new JobSeeker(username, password, email, phone);
        userRepository.put(jobSeeker.getUserId(), jobSeeker);
        System.out.println("求职者注册成功: " + username);
        return jobSeeker;
    }

    /**
     * 注册招聘者
     */
    public Recruiter registerRecruiter(String username, String password, String email, String phone,
                                       String company, String department, String title) {
        for (User user : userRepository.values()) {
            if (user.getUsername().equals(username)) {
                System.out.println("用户名已存在");
                return null;
            }
        }
        
        Recruiter recruiter = new Recruiter(username, password, email, phone, company, department, title);
        userRepository.put(recruiter.getUserId(), recruiter);
        System.out.println("招聘者注册成功: " + username);
        return recruiter;
    }

    /**
     * 用户登录
     */
    public User login(String username, String password) {
        for (User user : userRepository.values()) {
            if (user.getUsername().equals(username)) {
                if (user.login(password)) {
                    return user;
                }
                return null;
            }
        }
        System.out.println("用户不存在");
        return null;
    }

    // ========== 职位管理服务 ==========

    /**
     * 发布职位（完整流程）
     */
    public Job publishJob(Recruiter recruiter, String title, String description,
                          List<String> requirements, double minSalary, double maxSalary,
                          String location) {
        Job job = recruiter.publishJob(title, description, requirements, minSalary, maxSalary, location);
        if (job.publish()) {
            job.startRecruiting();
            jobRepository.put(job.getJobId(), job);
            return job;
        }
        return null;
    }

    /**
     * 搜索职位
     */
    public List<Job> searchJobs(String keyword) {
        List<Job> results = new ArrayList<>();
        for (Job job : jobRepository.values()) {
            if (job.getStatus().canAcceptApplication()) {
                if (keyword == null || keyword.isEmpty() ||
                    job.getTitle().contains(keyword) ||
                    job.getDescription().contains(keyword) ||
                    job.getCompanyName().contains(keyword)) {
                    results.add(job);
                }
            }
        }
        return results;
    }

    /**
     * 获取所有招聘中的职位
     */
    public List<Job> getAllActiveJobs() {
        List<Job> activeJobs = new ArrayList<>();
        for (Job job : jobRepository.values()) {
            if (job.getStatus().canAcceptApplication()) {
                activeJobs.add(job);
            }
        }
        return activeJobs;
    }

    // ========== 申请投递服务 ==========

    /**
     * 投递申请（完整流程，包含AI筛选）
     */
    public Application applyForJob(JobSeeker jobSeeker, Job job) {
        // 1. 创建申请
        Application application = jobSeeker.applyJob(job);
        if (application == null) {
            return null;
        }
        
        // 2. 提交申请
        application.submit();
        
        // 3. AI筛选
        application.startAIScreening();
        AIService.MatchResult matchResult = aiService.calculateMatch(jobSeeker.getResume(), job);
        
        // 4. 根据匹配分数决定是否通过
        float threshold = 60.0f; // AI筛选阈值
        boolean passed = matchResult.getOverallScore() >= threshold;
        application.completeAIScreening(matchResult.getOverallScore(), passed);
        
        // 5. 添加到职位的申请列表
        job.addApplication(application);
        applicationRepository.put(application.getApplicationId(), application);
        
        System.out.println("申请处理完成，匹配分数: " + matchResult.getOverallScore() + 
                          "，筛选结果: " + (passed ? "通过" : "未通过"));
        
        return application;
    }

    /**
     * 招聘者审核申请
     */
    public void reviewApplication(Recruiter recruiter, Application application, boolean approve, String feedback) {
        if (application.getStatus() == ApplicationStatus.AI_PASSED ||
            application.getStatus() == ApplicationStatus.MANUAL_REVIEW) {
            if (approve) {
                recruiter.approveApplication(application);
            } else {
                recruiter.rejectApplication(application, feedback);
            }
        } else {
            System.out.println("当前申请状态无法审核");
        }
    }

    // ========== AI服务集成 ==========

    /**
     * 分析简历
     */
    public AIService.ResumeAnalysis analyzeResume(Resume resume) {
        return aiService.analyzeResume(resume);
    }

    /**
     * 计算匹配度
     */
    public AIService.MatchResult calculateMatch(Resume resume, Job job) {
        return aiService.calculateMatch(resume, job);
    }

    /**
     * 开始AI模拟面试
     */
    public List<AIService.InterviewQuestion> startAIInterview(JobSeeker jobSeeker, Job job) {
        if (jobSeeker.getResume() == null) {
            System.out.println("请先创建简历");
            return new ArrayList<>();
        }
        return aiService.generateInterviewQuestions(jobSeeker.getResume(), job);
    }

    /**
     * 评估面试回答
     */
    public AIService.InterviewEvaluation evaluateInterviewAnswers(List<String> answers) {
        return aiService.evaluateInterview(answers);
    }

    // ========== 统计报表服务 ==========

    /**
     * 生成系统统计报告
     */
    public String generateSystemReport() {
        StringBuilder report = new StringBuilder();
        report.append("============ 系统统计报告 ============\n");
        report.append("注册用户数: ").append(userRepository.size()).append("\n");
        report.append("发布职位数: ").append(jobRepository.size()).append("\n");
        report.append("投递申请数: ").append(applicationRepository.size()).append("\n");
        
        // 统计各状态申请数量
        Map<ApplicationStatus, Integer> statusCount = new HashMap<>();
        for (Application app : applicationRepository.values()) {
            statusCount.merge(app.getStatus(), 1, Integer::sum);
        }
        report.append("\n申请状态分布:\n");
        for (Map.Entry<ApplicationStatus, Integer> entry : statusCount.entrySet()) {
            report.append("  ").append(entry.getKey().getDescription())
                  .append(": ").append(entry.getValue()).append("\n");
        }
        
        report.append("=====================================\n");
        return report.toString();
    }

    // ========== 数据访问方法 ==========

    public User getUserById(String userId) {
        return userRepository.get(userId);
    }

    public Job getJobById(String jobId) {
        return jobRepository.get(jobId);
    }

    public Application getApplicationById(String applicationId) {
        return applicationRepository.get(applicationId);
    }

    public Collection<User> getAllUsers() {
        return userRepository.values();
    }

    public Collection<Job> getAllJobs() {
        return jobRepository.values();
    }

    public Collection<Application> getAllApplications() {
        return applicationRepository.values();
    }

    /**
     * 清空数据（用于测试）
     */
    public void clearAll() {
        userRepository.clear();
        jobRepository.clear();
        applicationRepository.clear();
    }
}
