package com.recruitment.enums;

/**
 * 面试类型枚举
 */
public enum InterviewType {
    AI_INTERVIEW("AI模拟面试"),
    PHONE_INTERVIEW("电话面试"),
    VIDEO_INTERVIEW("视频面试"),
    ONSITE_INTERVIEW("现场面试");

    private final String description;

    InterviewType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
