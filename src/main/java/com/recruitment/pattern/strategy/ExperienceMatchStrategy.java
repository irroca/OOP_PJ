package com.recruitment.pattern.strategy;

import com.recruitment.model.entity.Job;
import com.recruitment.model.entity.Resume;
import com.recruitment.model.valueobject.WorkExperience;

/**
 * 经验匹配策略 - 策略模式实现
 * 主要基于工作年限和经验匹配
 */
public class ExperienceMatchStrategy implements MatchStrategy {

    private int requiredYears = 3; // 默认要求3年经验

    public ExperienceMatchStrategy() {}

    public ExperienceMatchStrategy(int requiredYears) {
        this.requiredYears = requiredYears;
    }

    @Override
    public float calculateMatch(Resume resume, Job job) {
        // 计算总工作年限
        int totalMonths = 0;
        for (WorkExperience exp : resume.getWorkExperienceList()) {
            totalMonths += exp.getDurationInMonths();
        }
        int totalYears = totalMonths / 12;

        // 根据经验年限评分
        float experienceScore;
        if (totalYears >= requiredYears) {
            experienceScore = 100.0f;
        } else if (totalYears >= requiredYears - 1) {
            experienceScore = 85.0f;
        } else if (totalYears >= requiredYears - 2) {
            experienceScore = 70.0f;
        } else if (totalYears >= 1) {
            experienceScore = 55.0f;
        } else {
            experienceScore = 40.0f;
        }

        // 加上工作经历数量加成
        int expCount = resume.getWorkExperienceList().size();
        float countBonus = Math.min(10, expCount * 3);

        return Math.min(100, experienceScore + countBonus);
    }

    @Override
    public String getStrategyName() {
        return "经验匹配策略";
    }

    @Override
    public String getDescription() {
        return "基于工作年限和经历数量评估，适合管理或资深岗位";
    }

    public void setRequiredYears(int years) {
        this.requiredYears = years;
    }
}
