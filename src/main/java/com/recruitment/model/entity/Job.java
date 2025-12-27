package com.recruitment.model.entity;

import com.recruitment.enums.JobStatus;
import com.recruitment.model.valueobject.SalaryRange;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 职位实体类
 * 对应类图中的核心业务-职位类
 */
public class Job {
    private String jobId;
    private String title;
    private String description;
    private List<String> requirements;
    private SalaryRange salaryRange;
    private String location;
    private String category;
    private JobStatus status;
    private LocalDateTime publishTime;
    private LocalDateTime deadline;
    private String recruiterId;
    private String companyName;
    private List<Application> applications;
    private int viewCount;

    public Job(String title, String description, List<String> requirements,
               double minSalary, double maxSalary, String location,
               String recruiterId, String companyName) {
        this.jobId = UUID.randomUUID().toString();
        this.title = Objects.requireNonNull(title, "职位名称不能为空");
        this.description = description;
        this.requirements = requirements != null ? new ArrayList<>(requirements) : new ArrayList<>();
        this.salaryRange = new SalaryRange(minSalary, maxSalary);
        this.location = location;
        this.status = JobStatus.CREATING;
        this.recruiterId = recruiterId;
        this.companyName = companyName;
        this.applications = new ArrayList<>();
        this.viewCount = 0;
    }

    /**
     * 验证职位信息完整性
     */
    public boolean validateCompleteness() {
        boolean isComplete = title != null && !title.isEmpty() &&
                            description != null && !description.isEmpty() &&
                            !requirements.isEmpty() &&
                            salaryRange != null && salaryRange.isValid() &&
                            location != null && !location.isEmpty();
        
        if (isComplete && status == JobStatus.CREATING) {
            this.status = JobStatus.PENDING_PUBLISH;
        }
        return isComplete;
    }

    /**
     * 发布职位
     */
    public boolean publish() {
        if (status == JobStatus.PENDING_PUBLISH || status == JobStatus.CREATING) {
            if (validateCompleteness()) {
                this.status = JobStatus.PUBLISHED;
                this.publishTime = LocalDateTime.now();
                // 默认30天后截止
                this.deadline = publishTime.plusDays(30);
                System.out.println("职位已发布: " + title);
                return true;
            }
        }
        System.out.println("职位信息不完整，无法发布");
        return false;
    }

    /**
     * 开始招聘（接收简历）
     */
    public void startRecruiting() {
        if (status == JobStatus.PUBLISHED) {
            this.status = JobStatus.RECRUITING;
            System.out.println("职位开始招聘: " + title);
        }
    }

    /**
     * 暂停招聘
     */
    public void pauseRecruiting() {
        if (status == JobStatus.RECRUITING) {
            this.status = JobStatus.PAUSED;
            System.out.println("职位已暂停招聘: " + title);
        }
    }

    /**
     * 恢复招聘
     */
    public void resumeRecruiting() {
        if (status == JobStatus.PAUSED) {
            this.status = JobStatus.RECRUITING;
            System.out.println("职位已恢复招聘: " + title);
        }
    }

    /**
     * 完成招聘
     */
    public void completeRecruiting() {
        if (status == JobStatus.RECRUITING || status == JobStatus.PAUSED) {
            this.status = JobStatus.COMPLETED;
            System.out.println("职位招聘完成: " + title);
        }
    }

    /**
     * 下架职位
     */
    public void remove() {
        this.status = JobStatus.REMOVED;
        System.out.println("职位已下架: " + title);
    }

    /**
     * 归档职位
     */
    public void archive() {
        if (status == JobStatus.COMPLETED || status == JobStatus.EXPIRED || 
            status == JobStatus.REMOVED) {
            this.status = JobStatus.ARCHIVED;
            System.out.println("职位已归档: " + title);
        }
    }

    /**
     * 延长截止时间
     */
    public void extendDeadline(int days) {
        if (deadline != null) {
            this.deadline = deadline.plusDays(days);
            System.out.println("截止时间已延长至: " + deadline);
        }
    }

    /**
     * 计算简历匹配度（委托给AIService实际计算）
     * 这里返回一个简单的模拟值
     */
    public float calculateMatchScore(Resume resume) {
        // 简单模拟：根据技能匹配数量计算
        if (resume == null || resume.getSkillList().isEmpty()) {
            return 0.0f;
        }
        
        int matchCount = 0;
        for (var skill : resume.getSkillList()) {
            for (String req : requirements) {
                if (req.toLowerCase().contains(skill.getName().toLowerCase())) {
                    matchCount++;
                    break;
                }
            }
        }
        
        return Math.min(100.0f, (matchCount * 20.0f) + 40.0f);
    }

    /**
     * 更新职位状态
     */
    public void updateStatus(JobStatus newStatus) {
        this.status = newStatus;
    }

    /**
     * 获取申请统计
     */
    public Map<String, Integer> getApplicationStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("总申请数", applications.size());
        
        int pending = 0, passed = 0, rejected = 0, offered = 0;
        for (Application app : applications) {
            switch (app.getStatus()) {
                case PENDING_REVIEW, AI_SCREENING -> pending++;
                case AI_PASSED, MANUAL_REVIEW, INTERVIEW_SCHEDULING, 
                     INTERVIEWING, INTERVIEW_COMPLETED, PENDING_OFFER -> passed++;
                case REJECTED, AI_REJECTED -> rejected++;
                case OFFERED -> offered++;
                default -> {}
            }
        }
        
        stats.put("待处理", pending);
        stats.put("筛选通过", passed);
        stats.put("已拒绝", rejected);
        stats.put("已录用", offered);
        
        return stats;
    }

    /**
     * 添加申请
     */
    public void addApplication(Application application) {
        applications.add(application);
    }

    /**
     * 增加浏览次数
     */
    public void incrementViewCount() {
        this.viewCount++;
    }

    // Getters and Setters
    public String getJobId() {
        return jobId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getRequirements() {
        return Collections.unmodifiableList(requirements);
    }

    public void addRequirement(String requirement) {
        this.requirements.add(requirement);
    }

    public SalaryRange getSalaryRange() {
        return salaryRange;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public JobStatus getStatus() {
        return status;
    }

    public LocalDateTime getPublishTime() {
        return publishTime;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public String getRecruiterId() {
        return recruiterId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public List<Application> getApplications() {
        return Collections.unmodifiableList(applications);
    }

    public int getViewCount() {
        return viewCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Job job = (Job) o;
        return Objects.equals(jobId, job.jobId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(jobId);
    }

    @Override
    public String toString() {
        return String.format("Job{title='%s', company='%s', salary=%s, location='%s', status=%s}", 
            title, companyName, salaryRange, location, status.getDescription());
    }
}
