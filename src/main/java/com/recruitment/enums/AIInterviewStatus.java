package com.recruitment.enums;

/**
 * AI面试状态枚举
 * 对应状态图中AI模拟面试的生命周期状态
 */
public enum AIInterviewStatus {
    NOT_STARTED("面试未开始"),
    PREPARING("准备中"),
    GENERATING_QUESTIONS("问题生成中"),
    PENDING_APPROVAL("待审核"),
    MODIFYING_QUESTIONS("问题修改中"),
    APPROVED("审核通过"),
    IN_PROGRESS("面试进行中"),
    EVALUATING("回答评估中"),
    NEXT_QUESTION("下一问题"),
    COMPLETED("面试完成"),
    GENERATING_REPORT("生成报告中"),
    REPORT_COMPLETED("报告完成");

    private final String description;

    AIInterviewStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
