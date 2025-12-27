package com.recruitment;

import com.recruitment.model.entity.*;
import com.recruitment.model.valueobject.*;
import com.recruitment.service.RecruitmentService;
import com.recruitment.service.ai.AIService;
import com.recruitment.pattern.observer.*;
import com.recruitment.pattern.factory.*;
import com.recruitment.pattern.strategy.*;
import com.recruitment.util.*;
import com.recruitment.persistence.*;
import com.recruitment.config.*;
import com.recruitment.enums.UserType;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * 智能招聘系统主程序
 * 演示系统的核心功能流程和设计模式
 */
public class Main {
    private static RecruitmentService recruitmentService;
    private static Scanner scanner;
    private static EventManager eventManager;
    private static SystemConfig config;

    public static void main(String[] args) {
        ConsoleUI.printTitle("智能招聘系统 - Smart Recruitment System");
        System.out.println(ConsoleUI.centerText("面向对象技术课程项目", 50));
        System.out.println();

        // 初始化系统
        initializeSystem();
        
        // 运行演示
        runDemo();
        
        // 交互式菜单
        showMenu();
    }

    /**
     * 初始化系统组件
     */
    private static void initializeSystem() {
        ConsoleUI.printInfo("正在初始化系统...");
        
        // 加载配置（单例模式）
        config = SystemConfig.getInstance();
        ConsoleUI.printSuccess("配置加载完成: " + config.getConfigSummary());
        
        // 初始化服务（单例模式）
        recruitmentService = RecruitmentService.getInstance();
        ConsoleUI.printSuccess("招聘服务初始化完成");
        
        // 初始化观察者模式的事件管理器（单例）
        eventManager = EventManager.getInstance();
        
        // 获取通知服务（单例，会自动订阅事件）
        NotificationService.getInstance();
        ConsoleUI.printSuccess("通知服务已注册");
        
        scanner = new Scanner(System.in);
        System.out.println();
    }

    /**
     * 运行完整的业务流程演示
     */
    private static void runDemo() {
        ConsoleUI.printSeparator("开始系统演示");
        System.out.println();

        // 1. 使用工厂模式创建用户
        ConsoleUI.printSeparator("步骤1: 工厂模式创建用户");
        
        // 使用工厂创建求职者
        UserFactory seekerFactory = UserFactoryManager.getFactory(UserType.JOB_SEEKER);
        JobSeeker jobSeeker = (JobSeeker) seekerFactory.createUser(
            "zhangsan", "password123", "zhangsan@email.com", "13800138000"
        );
        recruitmentService.registerUser(jobSeeker);
        jobSeeker.activate();
        
        // 使用工厂创建招聘者
        UserFactory recruiterFactory = UserFactoryManager.getFactory(
            UserType.RECRUITER, "科技有限公司", "人力资源部", "招聘经理"
        );
        Recruiter recruiter = (Recruiter) recruiterFactory.createUser(
            "hr_wang", "password456", "hr@techcorp.com", "13900139000"
        );
        recruitmentService.registerUser(recruiter);
        recruiter.activate();
        
        // 触发事件通知（观察者模式）
        eventManager.notify(EventManager.EVENT_USER_REGISTERED, 
            "新用户注册: " + jobSeeker.getUsername() + " (求职者)", jobSeeker);
        eventManager.notify(EventManager.EVENT_USER_REGISTERED, 
            "新用户注册: " + recruiter.getUsername() + " (招聘者)", recruiter);
        
        System.out.println();

        // 2. 创建简历演示
        ConsoleUI.printSeparator("步骤2: 求职者创建简历");
        
        Resume resume = jobSeeker.createResume("张三 | 软件工程师 | 3年经验 | 北京");
        
        // 添加教育背景
        resume.addEducation(new Education(
            "北京大学", "本科", "计算机科学与技术",
            LocalDate.of(2016, 9, 1), LocalDate.of(2020, 7, 1)
        ));
        
        // 添加工作经历
        resume.addWorkExperience(new WorkExperience(
            "ABC科技公司", "Java开发工程师",
            LocalDate.of(2020, 7, 15), LocalDate.of(2023, 6, 30),
            "负责后端系统开发，使用Spring Boot框架"
        ));
        
        // 添加技能
        jobSeeker.addSkill(new Skill("Java", 4, 3));
        jobSeeker.addSkill(new Skill("Spring Boot", 4, 2));
        jobSeeker.addSkill(new Skill("MySQL", 3, 3));
        jobSeeker.addSkill(new Skill("Redis", 3, 1));
        
        // 添加项目经验
        resume.addProjectExperience(new ProjectExperience(
            "电商平台后端系统", "核心开发",
            "负责订单模块和支付模块的设计与开发",
            "Spring Boot, MyBatis, MySQL, Redis",
            "系统日均处理订单10万+"
        ));
        
        // 添加证书
        resume.addCertificate("Oracle Certified Java Programmer");
        
        ConsoleUI.printColorProgressBar("简历完整度", resume.getCompletenessScore(), 30);
        System.out.println();

        // 3. AI简历分析
        ConsoleUI.printSeparator("步骤3: AI简历分析");
        
        AIService.ResumeAnalysis analysis = recruitmentService.analyzeResume(resume);
        System.out.println(analysis);
        System.out.println();

        // 4. 招聘者发布职位
        ConsoleUI.printSeparator("步骤4: 招聘者发布职位");
        
        List<String> requirements = Arrays.asList(
            "3年以上Java开发经验",
            "熟悉Spring Boot框架",
            "熟悉MySQL数据库",
            "有分布式系统开发经验优先"
        );
        
        Job job = recruitmentService.publishJob(
            recruiter,
            "高级Java开发工程师",
            "负责公司核心业务系统的设计与开发，参与技术架构决策",
            requirements,
            25000, 40000,
            "北京"
        );
        
        eventManager.notify(EventManager.EVENT_JOB_PUBLISHED, 
            "新职位发布: " + job.getTitle() + " @ " + job.getCompanyName(), job);
        
        System.out.println("发布的职位: " + job);
        System.out.println();

        // 5. 策略模式演示 - 不同的匹配算法
        ConsoleUI.printSeparator("步骤5: 策略模式 - 智能匹配");
        
        MatchContext matchContext = new MatchContext();
        
        // 技能匹配策略
        matchContext.setStrategy(new SkillMatchStrategy());
        float skillScore = matchContext.executeMatch(resume, job);
        ConsoleUI.printColorProgressBar("技能匹配", skillScore, 30);
        
        // 经验匹配策略
        matchContext.setStrategy(new ExperienceMatchStrategy());
        float expScore = matchContext.executeMatch(resume, job);
        ConsoleUI.printColorProgressBar("经验匹配", expScore, 30);
        
        // 综合匹配策略
        matchContext.setStrategy(new ComprehensiveMatchStrategy());
        float totalScore = matchContext.executeMatch(resume, job);
        ConsoleUI.printColorProgressBar("综合匹配", totalScore, 30);
        
        System.out.println();

        // 6. 投递申请
        ConsoleUI.printSeparator("步骤6: 投递申请与AI筛选");
        
        Application application = recruitmentService.applyForJob(jobSeeker, job);
        if (application != null) {
            eventManager.notify(EventManager.EVENT_APPLICATION_SUBMITTED, 
                "新申请: " + jobSeeker.getUsername() + " 投递 " + job.getTitle(), application);
            
            System.out.println("申请状态: " + application.getStatus().getDescription());
            ConsoleUI.printColorProgressBar("匹配分数", application.getMatchScore(), 30);
        }
        System.out.println();

        // 7. 查看申请状态时间线
        ConsoleUI.printSeparator("步骤7: 申请状态时间线");
        
        for (Application.StatusUpdate update : application.getStatusTimeline()) {
            System.out.println("  " + update);
        }
        System.out.println();

        // 8. AI模拟面试
        ConsoleUI.printSeparator("步骤8: AI模拟面试");
        
        List<AIService.InterviewQuestion> questions = recruitmentService.startAIInterview(jobSeeker, job);
        System.out.println("生成的面试问题（部分展示）:");
        for (int i = 0; i < Math.min(5, questions.size()); i++) {
            System.out.println("  Q" + (i+1) + ": " + questions.get(i));
        }
        
        // 模拟回答
        List<String> answers = Arrays.asList(
            "我是一名有3年经验的Java开发工程师，擅长后端系统开发",
            "我对这个职位感兴趣是因为贵公司的技术栈和我的技能非常匹配",
            "我在上一个项目中使用Spring Boot开发了一个高并发的订单系统",
            "我通过学习源码和实践项目来提升MySQL的使用能力"
        );
        
        System.out.println("\n面试评估结果:");
        AIService.InterviewEvaluation evaluation = recruitmentService.evaluateInterviewAnswers(answers);
        ConsoleUI.printColorProgressBar("面试得分", evaluation.getAverageScore(), 30);
        System.out.println("  反馈: " + evaluation.getFeedback());
        System.out.println();

        // 9. 系统统计
        ConsoleUI.printSeparator("步骤9: 系统统计");
        
        String[] statsLabels = {"用户", "职位", "申请"};
        float[] statsValues = {
            recruitmentService.getAllUsers().size(), 
            recruitmentService.getAllJobs().size(),
            recruitmentService.getAllApplications().size()
        };
        ConsoleUI.printBarChart(statsLabels, statsValues, 10);
        
        System.out.println();

        // 10. 展示所有设计模式
        ConsoleUI.printSeparator("步骤10: 设计模式总结");
        
        String[] headers = {"设计模式", "应用场景", "相关类"};
        String[][] patternData = {
            {"单例模式", "确保唯一实例", "AIService, RecruitmentService"},
            {"工厂模式", "创建用户对象", "UserFactory, UserFactoryManager"},
            {"策略模式", "匹配算法", "MatchStrategy, MatchContext"},
            {"观察者模式", "事件通知", "EventManager, Observer"},
            {"模板方法", "登录流程", "User.login()"},
            {"外观模式", "统一接口", "RecruitmentService"},
            {"状态模式", "申请状态", "Application"}
        };
        ConsoleUI.printTable(headers, patternData);
        
        System.out.println();
        ConsoleUI.printSeparator("演示结束");
        System.out.println();
    }

    /**
     * 显示交互式菜单
     */
    private static void showMenu() {
        while (true) {
            System.out.println();
            ConsoleUI.printTitle("功能菜单");
            System.out.println("  1. 注册求职者");
            System.out.println("  2. 注册招聘者");
            System.out.println("  3. 发布职位");
            System.out.println("  4. 搜索职位");
            System.out.println("  5. 查看所有职位");
            System.out.println("  6. 查看系统报告");
            System.out.println("  7. 展示简历模板");
            System.out.println("  8. 展示OOP设计特性");
            System.out.println("  9. 生成HTML报告");
            System.out.println(" 10. 保存数据到文件");
            System.out.println("  0. 退出系统");
            ConsoleUI.printSeparator(40);
            System.out.print("请选择功能 (0-10): ");

            String choice = scanner.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1" -> registerJobSeekerInteractive();
                case "2" -> registerRecruiterInteractive();
                case "3" -> publishJobInteractive();
                case "4" -> searchJobsInteractive();
                case "5" -> showAllJobs();
                case "6" -> System.out.println(recruitmentService.generateSystemReport());
                case "7" -> showResumeTemplate();
                case "8" -> showOOPFeatures();
                case "9" -> generateHtmlReport();
                case "10" -> saveDataToFile();
                case "0" -> {
                    ConsoleUI.printSuccess("感谢使用智能招聘系统，再见！");
                    return;
                }
                default -> ConsoleUI.printWarning("无效的选择，请重新输入");
            }
        }
    }

    private static void registerJobSeekerInteractive() {
        ConsoleUI.printSeparator("注册求职者");
        System.out.print("用户名: ");
        String username = scanner.nextLine();
        System.out.print("密码: ");
        String password = scanner.nextLine();
        System.out.print("邮箱: ");
        String email = scanner.nextLine();
        System.out.print("手机: ");
        String phone = scanner.nextLine();
        
        // 使用工厂模式创建用户
        UserFactory factory = UserFactoryManager.getFactory(UserType.JOB_SEEKER);
        JobSeeker jobSeeker = (JobSeeker) factory.createUser(username, password, email, phone);
        recruitmentService.registerUser(jobSeeker);
        jobSeeker.activate();
        
        eventManager.notify(EventManager.EVENT_USER_REGISTERED, 
            "新用户注册: " + username + " (求职者)", jobSeeker);
        ConsoleUI.printSuccess("求职者注册成功！");
    }

    private static void registerRecruiterInteractive() {
        ConsoleUI.printSeparator("注册招聘者");
        System.out.print("用户名: ");
        String username = scanner.nextLine();
        System.out.print("密码: ");
        String password = scanner.nextLine();
        System.out.print("邮箱: ");
        String email = scanner.nextLine();
        System.out.print("手机: ");
        String phone = scanner.nextLine();
        System.out.print("公司: ");
        String company = scanner.nextLine();
        System.out.print("部门: ");
        String department = scanner.nextLine();
        System.out.print("职位: ");
        String title = scanner.nextLine();
        
        // 使用工厂模式创建用户
        UserFactory factory = UserFactoryManager.getFactory(UserType.RECRUITER, company, department, title);
        Recruiter recruiter = (Recruiter) factory.createUser(username, password, email, phone);
        recruitmentService.registerUser(recruiter);
        recruiter.activate();
        
        eventManager.notify(EventManager.EVENT_USER_REGISTERED, 
            "新用户注册: " + username + " (招聘者)", recruiter);
        ConsoleUI.printSuccess("招聘者注册成功！");
    }

    private static void publishJobInteractive() {
        ConsoleUI.printSeparator("发布职位");
        System.out.println("（此功能需要先登录招聘者账号，演示使用默认招聘者）");
        System.out.print("职位名称: ");
        String title = scanner.nextLine();
        System.out.print("职位描述: ");
        String description = scanner.nextLine();
        System.out.print("最低薪资: ");
        double minSalary = Double.parseDouble(scanner.nextLine());
        System.out.print("最高薪资: ");
        double maxSalary = Double.parseDouble(scanner.nextLine());
        System.out.print("工作地点: ");
        String location = scanner.nextLine();
        
        // 使用演示中创建的招聘者
        for (User user : recruitmentService.getAllUsers()) {
            if (user instanceof Recruiter recruiter) {
                Job job = recruitmentService.publishJob(
                    recruiter, title, description,
                    Arrays.asList("相关经验", "专业技能"),
                    minSalary, maxSalary, location
                );
                if (job != null) {
                    eventManager.notify(EventManager.EVENT_JOB_PUBLISHED, 
                        "新职位发布: " + title, job);
                    ConsoleUI.printSuccess("职位发布成功: " + job);
                }
                return;
            }
        }
        ConsoleUI.printWarning("请先注册招聘者账号");
    }

    private static void searchJobsInteractive() {
        ConsoleUI.printSeparator("搜索职位");
        System.out.print("搜索关键词: ");
        String keyword = scanner.nextLine();
        List<Job> results = recruitmentService.searchJobs(keyword);
        
        if (results.isEmpty()) {
            ConsoleUI.printWarning("未找到匹配的职位");
        } else {
            ConsoleUI.printSuccess("找到 " + results.size() + " 个职位:");
            for (Job job : results) {
                ConsoleUI.printListItem("-", job.toString());
            }
        }
    }

    private static void showAllJobs() {
        ConsoleUI.printSeparator("所有职位");
        var jobs = recruitmentService.getAllJobs();
        if (jobs.isEmpty()) {
            ConsoleUI.printWarning("暂无发布的职位");
        } else {
            System.out.println("职位列表:");
            for (Job job : jobs) {
                ConsoleUI.printListItem("-", job.toString());
            }
        }
    }

    private static void showResumeTemplate() {
        ConsoleUI.printSeparator("简历模板示例");
        Resume template = new Resume("demo", "姓名 | 职位 | 经验 | 城市");
        template.addEducation(new Education(
            "XX大学", "本科", "计算机科学", 
            LocalDate.of(2018, 9, 1), LocalDate.of(2022, 7, 1)
        ));
        template.addWorkExperience(new WorkExperience(
            "XX公司", "软件工程师",
            LocalDate.of(2022, 7, 15), null,
            "负责xxx系统开发"
        ));
        template.addSkill(new Skill("Java", 4, 2));
        template.addSkill(new Skill("Python", 3, 1));
        System.out.println(template.exportToText());
    }

    /**
     * 生成HTML可视化报告
     */
    private static void generateHtmlReport() {
        ConsoleUI.printSeparator("生成HTML报告");
        try {
            String reportPath = HtmlReportGenerator.generateAndSave(
                recruitmentService, 
                config.getReportDirectory()
            );
            ConsoleUI.printSuccess("HTML报告已生成: " + reportPath);
            ConsoleUI.printInfo("可以在浏览器中打开查看");
        } catch (IOException e) {
            ConsoleUI.printError("报告生成失败: " + e.getMessage());
        }
    }

    /**
     * 保存数据到文件
     */
    private static void saveDataToFile() {
        ConsoleUI.printSeparator("保存数据");
        try {
            DataPersistenceManager persistence = new DataPersistenceManager(config.getDataDirectory());
            persistence.saveAll(
                recruitmentService.getAllUsers(),
                recruitmentService.getAllJobs(),
                recruitmentService.getAllApplications()
            );
            
            // 打印数据摘要
            System.out.println();
            System.out.println(persistence.exportSummary(
                recruitmentService.getAllUsers(),
                recruitmentService.getAllJobs(),
                recruitmentService.getAllApplications()
            ));
            
            ConsoleUI.printSuccess("数据已保存到: " + config.getDataDirectory());
        } catch (IOException e) {
            ConsoleUI.printError("数据保存失败: " + e.getMessage());
        }
    }

    private static void showOOPFeatures() {
        ConsoleUI.printTitle("本项目体现的OOP设计特性");
        
        ConsoleUI.printInfoBox("1. 封装 (Encapsulation)",
            "- 所有实体类使用private属性 + public方法",
            "- User类的password字段仅通过verifyPassword访问",
            "- 内部实现细节对外隐藏"
        );
        
        ConsoleUI.printInfoBox("2. 继承 (Inheritance)",
            "- User(抽象基类) -> JobSeeker, Recruiter, SystemAdmin",
            "- 子类继承父类属性和方法，并可重写",
            "- 代码复用，层次清晰"
        );
        
        ConsoleUI.printInfoBox("3. 多态 (Polymorphism)",
            "- getProfile()方法在不同子类有不同实现",
            "- onLoginSuccess()钩子方法可被子类重写",
            "- 策略模式中的不同匹配算法"
        );
        
        ConsoleUI.printInfoBox("4. 抽象 (Abstraction)",
            "- User是抽象类，定义用户的通用行为",
            "- getProfile()是抽象方法",
            "- Observer接口定义观察者契约"
        );
        
        System.out.println();
        ConsoleUI.printSeparator("设计模式应用");
        
        String[] headers = {"模式", "类型", "实现", "作用"};
        String[][] data = {
            {"单例", "创建型", "AIService", "确保全局唯一实例"},
            {"工厂", "创建型", "UserFactory", "封装对象创建逻辑"},
            {"策略", "行为型", "MatchStrategy", "算法可互换"},
            {"观察者", "行为型", "EventManager", "松耦合事件通知"},
            {"模板方法", "行为型", "User.login()", "定义算法骨架"},
            {"外观", "结构型", "RecruitmentService", "简化子系统接口"},
            {"状态", "行为型", "Application", "状态驱动行为"}
        };
        ConsoleUI.printTable(headers, data);
        
        System.out.println();
        ConsoleUI.printInfoBox("5. 值对象 (Value Object)",
            "- SalaryRange, Education, Skill等",
            "- 不可变对象，通过值比较相等性",
            "- 使用Java Record实现"
        );
        
        ConsoleUI.printInfoBox("6. 其他特性",
            "- 使用枚举定义状态和类型",
            "- Collections.unmodifiableList保护集合",
            "- 合理使用内部类组织相关代码",
            "- 泛型提高代码复用性"
        );
    }
}
