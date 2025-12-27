package com.recruitment.pattern.factory;

import com.recruitment.model.entity.*;

/**
 * 用户工厂接口 - 工厂方法模式
 * 定义创建用户的抽象方法
 */
public interface UserFactory {
    /**
     * 创建用户
     * @param username 用户名
     * @param password 密码
     * @param email 邮箱
     * @param phone 手机号
     * @return 用户实例
     */
    User createUser(String username, String password, String email, String phone);
}
