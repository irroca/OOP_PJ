package com.recruitment.model.entity;

import com.recruitment.enums.UserType;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统管理员类 - 继承自User基类
 */
public class SystemAdmin extends User {
    private String permissionLevel;
    private List<String> managementScope;

    public SystemAdmin(String username, String password, String email, String phone,
                       String permissionLevel) {
        super(username, password, email, phone, UserType.ADMIN);
        this.permissionLevel = permissionLevel;
        this.managementScope = new ArrayList<>();
    }

    /**
     * 审核用户
     */
    public void auditUser(User user, boolean approve) {
        if (approve) {
            user.activate();
            System.out.println("用户 " + user.getUsername() + " 审核通过");
        } else {
            System.out.println("用户 " + user.getUsername() + " 审核不通过");
        }
    }

    /**
     * 暂停用户账号
     */
    public void suspendUser(User user, String reason) {
        user.setStatus(com.recruitment.enums.UserStatus.SUSPENDED);
        System.out.println("用户 " + user.getUsername() + " 已被暂停，原因: " + reason);
    }

    /**
     * 解除用户暂停
     */
    public void unsuspendUser(User user) {
        user.setStatus(com.recruitment.enums.UserStatus.ACTIVE);
        System.out.println("用户 " + user.getUsername() + " 已恢复正常");
    }

    /**
     * 禁用用户账号
     */
    public void disableUser(User user, String reason) {
        user.setStatus(com.recruitment.enums.UserStatus.DISABLED);
        System.out.println("用户 " + user.getUsername() + " 已被禁用，原因: " + reason);
    }

    /**
     * 配置系统参数
     */
    public void configureSystem(String configKey, String configValue) {
        System.out.println("系统配置更新: " + configKey + " = " + configValue);
    }

    /**
     * 查看系统报表
     */
    public String viewReport(String reportType) {
        StringBuilder report = new StringBuilder();
        report.append("========= 系统报表 =========\n");
        report.append("报表类型: ").append(reportType).append("\n");
        report.append("生成时间: ").append(java.time.LocalDateTime.now()).append("\n");
        report.append("管理员: ").append(username).append("\n");
        report.append("============================");
        return report.toString();
    }

    /**
     * 添加管理范围
     */
    public void addManagementScope(String scope) {
        managementScope.add(scope);
    }

    @Override
    public String getProfile() {
        StringBuilder sb = new StringBuilder();
        sb.append("========= 管理员档案 =========\n");
        sb.append("用户名: ").append(username).append("\n");
        sb.append("权限级别: ").append(permissionLevel).append("\n");
        sb.append("管理范围: ").append(managementScope).append("\n");
        sb.append("邮箱: ").append(email).append("\n");
        sb.append("==============================");
        return sb.toString();
    }

    @Override
    protected void onLoginSuccess() {
        super.onLoginSuccess();
        System.out.println("当前权限级别: " + permissionLevel);
    }

    // Getters
    public String getPermissionLevel() {
        return permissionLevel;
    }

    public List<String> getManagementScope() {
        return managementScope;
    }
}
