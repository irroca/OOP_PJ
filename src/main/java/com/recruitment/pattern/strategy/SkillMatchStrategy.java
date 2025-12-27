package com.recruitment.pattern.strategy;

import com.recruitment.model.entity.Job;
import com.recruitment.model.entity.Resume;
import com.recruitment.model.valueobject.Skill;

/**
 * 技能匹配策略 - 策略模式实现
 * 主要基于技能关键词匹配
 */
public class SkillMatchStrategy implements MatchStrategy {

    @Override
    public float calculateMatch(Resume resume, Job job) {
        if (resume.getSkillList().isEmpty() || job.getRequirements().isEmpty()) {
            return 50.0f; // 基础分
        }

        int matchCount = 0;
        int totalRequirements = job.getRequirements().size();

        for (Skill skill : resume.getSkillList()) {
            for (String req : job.getRequirements()) {
                if (req.toLowerCase().contains(skill.getName().toLowerCase())) {
                    matchCount++;
                    break;
                }
            }
        }

        // 计算匹配率
        float matchRate = (float) matchCount / totalRequirements;
        // 基础分50 + 匹配加成50
        return Math.min(100, 50 + matchRate * 50);
    }

    @Override
    public String getStrategyName() {
        return "技能匹配策略";
    }

    @Override
    public String getDescription() {
        return "基于简历技能与职位要求的关键词匹配，适合技术岗位";
    }
}
