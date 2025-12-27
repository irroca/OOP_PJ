package com.recruitment.enums;

/**
 * 投递申请状态枚举
 * 对应状态图中投递申请的生命周期状态
 */
public enum ApplicationStatus {
    DRAFT("草稿状态"),
    PENDING_REVIEW("待审核"),
    AI_SCREENING("AI筛选中"),
    AI_PASSED("筛选通过"),
    AI_REJECTED("筛选拒绝"),
    MANUAL_REVIEW("人工审核中"),
    INTERVIEW_SCHEDULING("面试安排中"),
    INTERVIEWING("面试进行中"),
    INTERVIEW_COMPLETED("面试完成"),
    PENDING_OFFER("待录用"),
    OFFERED("已录用"),
    REJECTED("已拒绝");

    private final String description;

    ApplicationStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 判断申请是否处于终态
     */
    public boolean isFinalStatus() {
        return this == OFFERED || this == REJECTED;
    }

    /**
     * 判断申请是否可以撤回
     */
    public boolean canWithdraw() {
        return this == DRAFT || this == PENDING_REVIEW || this == AI_SCREENING;
    }
}
