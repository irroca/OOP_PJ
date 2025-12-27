package com.recruitment.model.entity;

import com.recruitment.enums.InterviewType;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * 面试实体类
 * 对应类图中的核心业务-面试类
 */
public class Interview {
    private String interviewId;
    private String applicationId;
    private LocalDateTime interviewTime;
    private InterviewType interviewType;
    private String interviewer;
    private String result;
    private String feedback;
    private boolean completed;

    public Interview(String applicationId, LocalDateTime interviewTime, 
                     String interviewType, String interviewer) {
        this.interviewId = UUID.randomUUID().toString();
        this.applicationId = Objects.requireNonNull(applicationId, "申请ID不能为空");
        this.interviewTime = interviewTime;
        this.interviewType = parseInterviewType(interviewType);
        this.interviewer = interviewer;
        this.completed = false;
    }

    /**
     * 解析面试类型
     */
    private InterviewType parseInterviewType(String type) {
        if (type == null) return InterviewType.ONSITE_INTERVIEW;
        return switch (type.toLowerCase()) {
            case "ai", "ai面试", "ai模拟面试" -> InterviewType.AI_INTERVIEW;
            case "phone", "电话", "电话面试" -> InterviewType.PHONE_INTERVIEW;
            case "video", "视频", "视频面试" -> InterviewType.VIDEO_INTERVIEW;
            default -> InterviewType.ONSITE_INTERVIEW;
        };
    }

    /**
     * 安排面试
     */
    public void schedule(LocalDateTime time) {
        this.interviewTime = time;
        System.out.println("面试已安排，时间: " + time);
    }

    /**
     * 更新面试结果
     */
    public void updateResult(String result) {
        this.result = result;
        this.completed = true;
        System.out.println("面试结果已更新: " + result);
    }

    /**
     * 记录面试反馈
     */
    public void recordFeedback(String feedback) {
        this.feedback = feedback;
        System.out.println("面试反馈已记录");
    }

    /**
     * 判断面试是否通过
     */
    public boolean isPassed() {
        if (result == null) return false;
        return result.contains("通过") || result.toLowerCase().contains("pass");
    }

    /**
     * 开始面试
     */
    public void start() {
        System.out.println("面试开始 - " + interviewType.getDescription());
    }

    /**
     * 结束面试
     */
    public void end() {
        this.completed = true;
        System.out.println("面试结束");
    }

    // Getters and Setters
    public String getInterviewId() {
        return interviewId;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public LocalDateTime getInterviewTime() {
        return interviewTime;
    }

    public void setInterviewTime(LocalDateTime interviewTime) {
        this.interviewTime = interviewTime;
    }

    public InterviewType getInterviewType() {
        return interviewType;
    }

    public void setInterviewType(InterviewType interviewType) {
        this.interviewType = interviewType;
    }

    public String getInterviewer() {
        return interviewer;
    }

    public void setInterviewer(String interviewer) {
        this.interviewer = interviewer;
    }

    public String getResult() {
        return result;
    }

    public String getFeedback() {
        return feedback;
    }

    public boolean isCompleted() {
        return completed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Interview interview = (Interview) o;
        return Objects.equals(interviewId, interview.interviewId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(interviewId);
    }

    @Override
    public String toString() {
        return String.format("Interview{id='%s', type=%s, time=%s, completed=%s}", 
            interviewId.substring(0, 8), interviewType.getDescription(), interviewTime, completed);
    }
}
