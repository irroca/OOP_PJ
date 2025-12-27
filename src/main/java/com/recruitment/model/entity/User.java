package com.recruitment.model.entity;

import com.recruitment.enums.UserStatus;
import com.recruitment.enums.UserType;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * 用户基类 - 抽象类
 * 体现OOP的继承特性，作为求职者、招聘者、管理员的基类
 */
public abstract class User {
    protected String userId;
    protected String username;
    protected String password;
    protected String email;
    protected String phone;
    protected UserType userType;
    protected UserStatus status;
    protected LocalDateTime registerTime;
    protected LocalDateTime lastLoginTime;

    /**
     * 构造函数
     */
    protected User(String username, String password, String email, String phone, UserType userType) {
        this.userId = UUID.randomUUID().toString();
        this.username = Objects.requireNonNull(username, "用户名不能为空");
        this.password = Objects.requireNonNull(password, "密码不能为空");
        this.email = email;
        this.phone = phone;
        this.userType = userType;
        this.status = UserStatus.PENDING_ACTIVATION;
        this.registerTime = LocalDateTime.now();
    }

    /**
     * 登录验证 - 模板方法模式
     * @param inputPassword 输入的密码
     * @return 登录是否成功
     */
    public boolean login(String inputPassword) {
        if (status == UserStatus.DISABLED) {
            System.out.println("账号已被禁用，无法登录");
            return false;
        }
        if (status == UserStatus.SUSPENDED) {
            System.out.println("账号已被暂停，无法登录");
            return false;
        }
        if (status == UserStatus.PENDING_ACTIVATION) {
            System.out.println("账号未激活，请先激活");
            return false;
        }
        
        if (verifyPassword(inputPassword)) {
            this.lastLoginTime = LocalDateTime.now();
            this.status = UserStatus.ACTIVE;
            onLoginSuccess();
            return true;
        }
        return false;
    }

    /**
     * 验证密码
     */
    protected boolean verifyPassword(String inputPassword) {
        // 实际应用中应使用加密比较
        return this.password.equals(inputPassword);
    }

    /**
     * 登录成功后的回调 - 钩子方法，子类可重写
     */
    protected void onLoginSuccess() {
        System.out.println(userType.getDescription() + " " + username + " 登录成功");
    }

    /**
     * 激活账号
     */
    public void activate() {
        if (status == UserStatus.PENDING_ACTIVATION) {
            this.status = UserStatus.ACTIVATED;
            System.out.println("账号激活成功");
        }
    }

    /**
     * 更新个人信息
     */
    public void updateInfo(String email, String phone) {
        if (email != null && !email.isEmpty()) {
            this.email = email;
        }
        if (phone != null && !phone.isEmpty()) {
            this.phone = phone;
        }
        System.out.println("个人信息更新成功");
    }

    /**
     * 重置密码
     */
    public boolean resetPassword(String oldPassword, String newPassword) {
        if (verifyPassword(oldPassword)) {
            this.password = newPassword;
            System.out.println("密码重置成功");
            return true;
        }
        System.out.println("原密码错误");
        return false;
    }

    /**
     * 获取用户基本信息 - 抽象方法，子类必须实现
     */
    public abstract String getProfile();

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public UserType getUserType() {
        return userType;
    }

    public UserStatus getStatus() {
        return status;
    }

    public LocalDateTime getRegisterTime() {
        return registerTime;
    }

    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(userId, user.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }

    @Override
    public String toString() {
        return String.format("User{userId='%s', username='%s', type=%s, status=%s}", 
            userId, username, userType.getDescription(), status.getDescription());
    }
}
