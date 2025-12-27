package com.recruitment.pattern.strategy;

import com.recruitment.model.entity.Job;
import com.recruitment.model.entity.Resume;
import com.recruitment.model.valueobject.Skill;
import com.recruitment.model.valueobject.WorkExperience;

/**
 * 综合匹配策略 - 策略模式实现
 * 结合多个维度进行综合评估
 */
public class ComprehensiveMatchStrategy implements MatchStrategy {

    // 各维度权重
    private float skillWeight = 0.4f;
    private float experienceWeight = 0.3f;
    private float educationWeight = 0.2f;
    private float projectWeight = 0.1f;

    @Override
    public float calculateMatch(Resume resume, Job job) {
        // 1. 技能匹配分
        float skillScore = calculateSkillScore(resume, job);
        
        // 2. 经验匹配分
        float experienceScore = calculateExperienceScore(resume);
        
        // 3. 教育背景分
        float educationScore = calculateEducationScore(resume);
        
        // 4. 项目经验分
        float projectScore = calculateProjectScore(resume);

        // 加权计算
        float totalScore = skillScore * skillWeight +
                          experienceScore * experienceWeight +
                          educationScore * educationWeight +
                          projectScore * projectWeight;

        return Math.min(100, totalScore);
    }

    private float calculateSkillScore(Resume resume, Job job) {
        if (resume.getSkillList().isEmpty()) return 40.0f;
        
        int matchCount = 0;
        float proficiencySum = 0;
        
        for (Skill skill : resume.getSkillList()) {
            proficiencySum += skill.getProficiencyLevel() * 10;
            for (String req : job.getRequirements()) {
                if (req.toLowerCase().contains(skill.getName().toLowerCase())) {
                    matchCount++;
                    break;
                }
            }
        }
        
        float avgProficiency = proficiencySum / resume.getSkillList().size();
        float matchRate = job.getRequirements().isEmpty() ? 0.5f : 
                         (float) matchCount / job.getRequirements().size();
        
        return avgProficiency * 0.5f + matchRate * 50;
    }

    private float calculateExperienceScore(Resume resume) {
        int totalMonths = 0;
        for (WorkExperience exp : resume.getWorkExperienceList()) {
            totalMonths += exp.getDurationInMonths();
        }
        int years = totalMonths / 12;
        
        if (years >= 5) return 100;
        if (years >= 3) return 85;
        if (years >= 1) return 65;
        return 45;
    }

    private float calculateEducationScore(Resume resume) {
        if (resume.getEducationList().isEmpty()) return 50;
        
        // 简单根据学历评分
        for (var edu : resume.getEducationList()) {
            String degree = edu.getDegree();
            if (degree.contains("博士") || degree.contains("PhD")) return 100;
            if (degree.contains("硕士") || degree.contains("Master")) return 90;
            if (degree.contains("本科") || degree.contains("Bachelor")) return 75;
        }
        return 60;
    }

    private float calculateProjectScore(Resume resume) {
        int projectCount = resume.getProjectExperienceList().size();
        if (projectCount >= 5) return 100;
        if (projectCount >= 3) return 85;
        if (projectCount >= 1) return 70;
        return 50;
    }

    @Override
    public String getStrategyName() {
        return "综合匹配策略";
    }

    @Override
    public String getDescription() {
        return String.format("多维度综合评估：技能(%.0f%%) + 经验(%.0f%%) + 学历(%.0f%%) + 项目(%.0f%%)",
                skillWeight * 100, experienceWeight * 100, 
                educationWeight * 100, projectWeight * 100);
    }

    // 允许自定义权重
    public void setWeights(float skill, float experience, float education, float project) {
        float total = skill + experience + education + project;
        this.skillWeight = skill / total;
        this.experienceWeight = experience / total;
        this.educationWeight = education / total;
        this.projectWeight = project / total;
    }
}
