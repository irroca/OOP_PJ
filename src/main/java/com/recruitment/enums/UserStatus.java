package com.recruitment.enums;

/**
 * 用户状态枚举
 * 对应状态图中用户的生命周期状态
 */
public enum UserStatus {
    UNREGISTERED("未注册"),
    REGISTERING("注册中"),
    PENDING_ACTIVATION("待激活"),
    ACTIVATED("已激活"),
    ACTIVE("正常使用"),
    SUSPENDED("暂停使用"),
    DISABLED("已禁用");

    private final String description;

    UserStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
