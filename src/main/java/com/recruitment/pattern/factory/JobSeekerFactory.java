package com.recruitment.pattern.factory;

import com.recruitment.model.entity.JobSeeker;
import com.recruitment.model.entity.User;

/**
 * 求职者工厂 - 工厂方法模式实现
 */
public class JobSeekerFactory implements UserFactory {
    @Override
    public User createUser(String username, String password, String email, String phone) {
        JobSeeker jobSeeker = new JobSeeker(username, password, email, phone);
        System.out.println("[工厂] 创建求职者: " + username);
        return jobSeeker;
    }
}
