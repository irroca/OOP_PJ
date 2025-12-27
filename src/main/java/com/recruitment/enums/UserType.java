package com.recruitment.enums;

/**
 * 用户类型枚举
 * 定义系统中不同类型的用户角色
 */
public enum UserType {
    JOB_SEEKER("求职者"),
    RECRUITER("招聘者"),
    ADMIN("系统管理员");

    private final String description;

    UserType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
