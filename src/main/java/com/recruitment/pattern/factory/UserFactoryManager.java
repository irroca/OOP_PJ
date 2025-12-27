package com.recruitment.pattern.factory;

import com.recruitment.enums.UserType;
import com.recruitment.model.entity.User;

/**
 * 简单工厂 / 工厂管理器
 * 根据用户类型选择合适的工厂创建用户
 */
public class UserFactoryManager {
    
    /**
     * 根据类型创建用户 - 简单工厂方法
     */
    public static User createUser(UserType type, String username, String password, 
                                  String email, String phone, String... extra) {
        UserFactory factory = getFactory(type, extra);
        return factory.createUser(username, password, email, phone);
    }

    /**
     * 获取对应类型的工厂
     */
    public static UserFactory getFactory(UserType type, String... extra) {
        return switch (type) {
            case JOB_SEEKER -> new JobSeekerFactory();
            case RECRUITER -> {
                String company = extra.length > 0 ? extra[0] : "未知公司";
                String department = extra.length > 1 ? extra[1] : "未知部门";
                String title = extra.length > 2 ? extra[2] : "未知职位";
                yield new RecruiterFactory(company, department, title);
            }
            case ADMIN -> new AdminFactory();
        };
    }
}
