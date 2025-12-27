package com.recruitment.model.entity;

import com.recruitment.enums.UserType;
import com.recruitment.model.valueobject.Education;
import com.recruitment.model.valueobject.Skill;

import java.util.*;

/**
 * 求职者类 - 继承自User基类
 * 体现OOP的继承和多态特性
 */
public class JobSeeker extends User {
    private Resume resume;
    private List<Application> applicationRecords;
    private Set<Skill> skills;
    private List<Education> educationList;
    private String searchPreference;

    public JobSeeker(String username, String password, String email, String phone) {
        super(username, password, email, phone, UserType.JOB_SEEKER);
        this.applicationRecords = new ArrayList<>();
        this.skills = new HashSet<>();
        this.educationList = new ArrayList<>();
    }

    /**
     * 创建简历
     */
    public Resume createResume(String personalInfo) {
        this.resume = new Resume(this.userId, personalInfo);
        // 同步技能和教育背景到简历
        if (!skills.isEmpty()) {
            skills.forEach(resume::addSkill);
        }
        if (!educationList.isEmpty()) {
            educationList.forEach(resume::addEducation);
        }
        System.out.println("简历创建成功");
        return this.resume;
    }

    /**
     * 搜索职位 - 返回符合条件的职位列表
     * 实际应用中这里应该调用搜索服务
     */
    public List<Job> searchJobs(String keyword, List<Job> allJobs) {
        List<Job> result = new ArrayList<>();
        for (Job job : allJobs) {
            if (job.getStatus().canAcceptApplication() && 
                (job.getTitle().contains(keyword) || job.getDescription().contains(keyword))) {
                result.add(job);
            }
        }
        System.out.println("找到 " + result.size() + " 个相关职位");
        return result;
    }

    /**
     * 投递职位
     */
    public Application applyJob(Job job) {
        // 检查是否已有简历
        if (resume == null) {
            System.out.println("请先创建简历");
            return null;
        }
        
        // 检查职位状态
        if (!job.getStatus().canAcceptApplication()) {
            System.out.println("该职位当前不接受申请");
            return null;
        }
        
        // 检查是否已投递过
        for (Application app : applicationRecords) {
            if (app.getJobId().equals(job.getJobId())) {
                System.out.println("您已投递过该职位");
                return null;
            }
        }
        
        // 创建申请
        Application application = new Application(job.getJobId(), this.userId, this.resume);
        applicationRecords.add(application);
        System.out.println("成功投递职位: " + job.getTitle());
        return application;
    }

    /**
     * 跟踪申请状态
     */
    public void trackApplicationStatus() {
        if (applicationRecords.isEmpty()) {
            System.out.println("暂无投递记录");
            return;
        }
        System.out.println("========= 投递记录 =========");
        for (Application app : applicationRecords) {
            System.out.println(app);
        }
        System.out.println("============================");
    }

    /**
     * 回复面试邀请
     */
    public void respondToInterview(Interview interview, boolean accept) {
        if (accept) {
            System.out.println("已接受面试邀请，面试时间: " + interview.getInterviewTime());
        } else {
            System.out.println("已拒绝面试邀请");
        }
    }

    /**
     * 添加技能
     */
    public void addSkill(Skill skill) {
        skills.add(skill);
        if (resume != null) {
            resume.addSkill(skill);
        }
    }

    /**
     * 添加教育背景
     */
    public void addEducation(Education education) {
        educationList.add(education);
        if (resume != null) {
            resume.addEducation(education);
        }
    }

    @Override
    public String getProfile() {
        StringBuilder sb = new StringBuilder();
        sb.append("========= 求职者档案 =========\n");
        sb.append("用户名: ").append(username).append("\n");
        sb.append("邮箱: ").append(email).append("\n");
        sb.append("手机: ").append(phone).append("\n");
        sb.append("技能: ").append(skills).append("\n");
        sb.append("投递记录数: ").append(applicationRecords.size()).append("\n");
        sb.append("简历状态: ").append(resume != null ? "已创建" : "未创建").append("\n");
        sb.append("=============================");
        return sb.toString();
    }

    @Override
    protected void onLoginSuccess() {
        super.onLoginSuccess();
        System.out.println("您有 " + applicationRecords.size() + " 条投递记录");
    }

    // Getters
    public Resume getResume() {
        return resume;
    }

    public List<Application> getApplicationRecords() {
        return Collections.unmodifiableList(applicationRecords);
    }

    public Set<Skill> getSkills() {
        return Collections.unmodifiableSet(skills);
    }

    public List<Education> getEducationList() {
        return Collections.unmodifiableList(educationList);
    }
}
