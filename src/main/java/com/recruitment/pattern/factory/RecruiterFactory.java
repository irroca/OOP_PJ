package com.recruitment.pattern.factory;

import com.recruitment.model.entity.Recruiter;
import com.recruitment.model.entity.User;

/**
 * 招聘者工厂 - 工厂方法模式实现
 */
public class RecruiterFactory implements UserFactory {
    private String company;
    private String department;
    private String title;

    public RecruiterFactory(String company, String department, String title) {
        this.company = company;
        this.department = department;
        this.title = title;
    }

    @Override
    public User createUser(String username, String password, String email, String phone) {
        Recruiter recruiter = new Recruiter(username, password, email, phone, 
                                            company, department, title);
        System.out.println("[工厂] 创建招聘者: " + username + " @ " + company);
        return recruiter;
    }

    // 可以动态更新公司信息
    public void setCompanyInfo(String company, String department, String title) {
        this.company = company;
        this.department = department;
        this.title = title;
    }
}
