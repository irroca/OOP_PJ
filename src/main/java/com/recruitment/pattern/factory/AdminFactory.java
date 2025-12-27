package com.recruitment.pattern.factory;

import com.recruitment.model.entity.SystemAdmin;
import com.recruitment.model.entity.User;

/**
 * 管理员工厂 - 工厂方法模式实现
 */
public class AdminFactory implements UserFactory {
    private String permissionLevel = "STANDARD";

    public AdminFactory() {}

    public AdminFactory(String permissionLevel) {
        this.permissionLevel = permissionLevel;
    }

    @Override
    public User createUser(String username, String password, String email, String phone) {
        SystemAdmin admin = new SystemAdmin(username, password, email, phone, permissionLevel);
        System.out.println("[工厂] 创建管理员: " + username + " (权限: " + permissionLevel + ")");
        return admin;
    }

    public void setPermissionLevel(String permissionLevel) {
        this.permissionLevel = permissionLevel;
    }
}
