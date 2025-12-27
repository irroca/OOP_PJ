package com.recruitment.model.entity;

import com.recruitment.enums.ApplicationStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * 投递申请实体类
 * 对应类图中的核心业务-投递申请类
 * 包含状态机逻辑，对应状态图
 */
public class Application {
    private String applicationId;
    private String jobId;
    private String jobSeekerId;
    private LocalDateTime applyTime;
    private ApplicationStatus status;
    private float matchScore;
    private String aiEvaluationResult;
    private List<StatusUpdate> statusTimeline;
    private Resume attachedResume;
    private String feedback;

    /**
     * 状态更新记录 - 内部类
     */
    public static class StatusUpdate {
        private ApplicationStatus status;
        private LocalDateTime updateTime;
        private String remark;

        public StatusUpdate(ApplicationStatus status, String remark) {
            this.status = status;
            this.updateTime = LocalDateTime.now();
            this.remark = remark;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s - %s", updateTime, status.getDescription(), remark);
        }

        public ApplicationStatus getStatus() {
            return status;
        }

        public LocalDateTime getUpdateTime() {
            return updateTime;
        }

        public String getRemark() {
            return remark;
        }
    }

    public Application(String jobId, String jobSeekerId, Resume resume) {
        this.applicationId = UUID.randomUUID().toString();
        this.jobId = Objects.requireNonNull(jobId, "职位ID不能为空");
        this.jobSeekerId = Objects.requireNonNull(jobSeekerId, "求职者ID不能为空");
        this.attachedResume = Objects.requireNonNull(resume, "简历不能为空");
        this.status = ApplicationStatus.DRAFT;
        this.statusTimeline = new ArrayList<>();
        this.applyTime = LocalDateTime.now();
        
        addStatusUpdate("申请创建");
    }

    /**
     * 提交申请
     */
    public void submit() {
        if (status == ApplicationStatus.DRAFT) {
            this.status = ApplicationStatus.PENDING_REVIEW;
            this.applyTime = LocalDateTime.now();
            addStatusUpdate("申请已提交");
            System.out.println("申请已提交成功");
        } else {
            System.out.println("当前状态无法提交申请");
        }
    }

    /**
     * 更新申请状态 - 状态机核心逻辑
     */
    public void updateStatus(ApplicationStatus newStatus) {
        // 验证状态转换是否合法
        if (isValidTransition(this.status, newStatus)) {
            this.status = newStatus;
            addStatusUpdate("状态更新");
            System.out.println("申请状态已更新为: " + newStatus.getDescription());
        } else {
            System.out.println("无效的状态转换: " + this.status + " -> " + newStatus);
        }
    }

    /**
     * 验证状态转换是否合法
     * 基于状态图中定义的转换规则
     */
    private boolean isValidTransition(ApplicationStatus from, ApplicationStatus to) {
        return switch (from) {
            case DRAFT -> to == ApplicationStatus.PENDING_REVIEW;
            case PENDING_REVIEW -> to == ApplicationStatus.AI_SCREENING || 
                                   to == ApplicationStatus.MANUAL_REVIEW;
            case AI_SCREENING -> to == ApplicationStatus.AI_PASSED || 
                                 to == ApplicationStatus.AI_REJECTED;
            case AI_PASSED -> to == ApplicationStatus.INTERVIEW_SCHEDULING;
            case AI_REJECTED -> to == ApplicationStatus.REJECTED;
            case MANUAL_REVIEW -> to == ApplicationStatus.INTERVIEW_SCHEDULING || 
                                  to == ApplicationStatus.REJECTED;
            case INTERVIEW_SCHEDULING -> to == ApplicationStatus.INTERVIEWING;
            case INTERVIEWING -> to == ApplicationStatus.INTERVIEW_COMPLETED;
            case INTERVIEW_COMPLETED -> to == ApplicationStatus.PENDING_OFFER || 
                                        to == ApplicationStatus.REJECTED;
            case PENDING_OFFER -> to == ApplicationStatus.OFFERED || 
                                  to == ApplicationStatus.REJECTED;
            case OFFERED, REJECTED -> false; // 终态不能转换
            default -> false;
        };
    }

    /**
     * 获取匹配详情报告
     */
    public String getMatchReport() {
        StringBuilder report = new StringBuilder();
        report.append("========= 匹配分析报告 =========\n");
        report.append("申请ID: ").append(applicationId).append("\n");
        report.append("匹配分数: ").append(String.format("%.1f", matchScore)).append("\n");
        report.append("AI评估: ").append(aiEvaluationResult != null ? aiEvaluationResult : "暂无").append("\n");
        report.append("================================");
        return report.toString();
    }

    /**
     * 撤回申请
     */
    public boolean withdraw() {
        if (status.canWithdraw()) {
            this.status = ApplicationStatus.REJECTED;
            addStatusUpdate("申请已撤回");
            System.out.println("申请已撤回");
            return true;
        }
        System.out.println("当前状态无法撤回申请");
        return false;
    }

    /**
     * 添加反馈
     */
    public void addFeedback(String feedback) {
        this.feedback = feedback;
        addStatusUpdate("添加反馈: " + feedback);
    }

    /**
     * 添加状态更新记录
     */
    private void addStatusUpdate(String remark) {
        statusTimeline.add(new StatusUpdate(this.status, remark));
    }

    /**
     * 设置匹配分数
     */
    public void setMatchScore(float score) {
        this.matchScore = score;
    }

    /**
     * 设置AI评估结果
     */
    public void setAIEvaluationResult(String result) {
        this.aiEvaluationResult = result;
    }

    /**
     * 开始AI筛选
     */
    public void startAIScreening() {
        if (status == ApplicationStatus.PENDING_REVIEW) {
            updateStatus(ApplicationStatus.AI_SCREENING);
        }
    }

    /**
     * AI筛选完成
     */
    public void completeAIScreening(float score, boolean passed) {
        this.matchScore = score;
        if (passed) {
            updateStatus(ApplicationStatus.AI_PASSED);
        } else {
            updateStatus(ApplicationStatus.AI_REJECTED);
        }
    }

    // Getters
    public String getApplicationId() {
        return applicationId;
    }

    public String getJobId() {
        return jobId;
    }

    public String getJobSeekerId() {
        return jobSeekerId;
    }

    public LocalDateTime getApplyTime() {
        return applyTime;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public float getMatchScore() {
        return matchScore;
    }

    public String getAiEvaluationResult() {
        return aiEvaluationResult;
    }

    public List<StatusUpdate> getStatusTimeline() {
        return statusTimeline;
    }

    public Resume getAttachedResume() {
        return attachedResume;
    }

    public String getFeedback() {
        return feedback;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Application that = (Application) o;
        return Objects.equals(applicationId, that.applicationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(applicationId);
    }

    @Override
    public String toString() {
        return String.format("Application{id='%s', status=%s, score=%.1f, applyTime=%s}", 
            applicationId.substring(0, 8), status.getDescription(), matchScore, applyTime);
    }
}
