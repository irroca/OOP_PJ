package com.recruitment.enums;

/**
 * 职位状态枚举
 * 对应状态图中职位的生命周期状态
 */
public enum JobStatus {
    CREATING("创建中"),
    PENDING_PUBLISH("待发布"),
    PUBLISHED("已发布"),
    RECRUITING("招聘中"),
    PAUSED("暂停招聘"),
    DEADLINE_REACHED("招聘截止"),
    COMPLETED("已完成"),
    EXPIRED("已过期"),
    REMOVED("已下架"),
    ARCHIVED("已归档");

    private final String description;

    JobStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 判断职位是否可以接收申请
     */
    public boolean canAcceptApplication() {
        return this == RECRUITING;
    }
}
