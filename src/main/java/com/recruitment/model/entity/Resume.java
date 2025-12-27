package com.recruitment.model.entity;

import com.recruitment.model.valueobject.Education;
import com.recruitment.model.valueobject.ProjectExperience;
import com.recruitment.model.valueobject.Skill;
import com.recruitment.model.valueobject.WorkExperience;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 简历实体类
 * 对应类图中的核心业务-简历类
 */
public class Resume {
    private String resumeId;
    private String userId;
    private String personalInfo;
    private List<Education> educationList;
    private List<WorkExperience> workExperienceList;
    private List<ProjectExperience> projectExperienceList;
    private List<Skill> skillList;
    private List<String> certificates;
    private String aiAnalysisResult;
    private float completenessScore;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Resume(String userId, String personalInfo) {
        this.resumeId = UUID.randomUUID().toString();
        this.userId = Objects.requireNonNull(userId, "用户ID不能为空");
        this.personalInfo = personalInfo;
        this.educationList = new ArrayList<>();
        this.workExperienceList = new ArrayList<>();
        this.projectExperienceList = new ArrayList<>();
        this.skillList = new ArrayList<>();
        this.certificates = new ArrayList<>();
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        calculateCompleteness();
    }

    /**
     * 解析简历内容 - 返回结构化数据
     */
    public Map<String, Object> parseContent() {
        Map<String, Object> structuredData = new HashMap<>();
        structuredData.put("personalInfo", personalInfo);
        structuredData.put("educationCount", educationList.size());
        structuredData.put("workExperienceCount", workExperienceList.size());
        structuredData.put("projectCount", projectExperienceList.size());
        structuredData.put("skillCount", skillList.size());
        structuredData.put("certificateCount", certificates.size());
        structuredData.put("completeness", completenessScore);
        return structuredData;
    }

    /**
     * 计算简历完整度
     */
    public float calculateCompleteness() {
        float score = 0;
        
        // 个人信息 20分
        if (personalInfo != null && !personalInfo.isEmpty()) {
            score += 20;
        }
        
        // 教育背景 20分
        if (!educationList.isEmpty()) {
            score += Math.min(20, educationList.size() * 10);
        }
        
        // 工作经历 25分
        if (!workExperienceList.isEmpty()) {
            score += Math.min(25, workExperienceList.size() * 12.5f);
        }
        
        // 项目经验 15分
        if (!projectExperienceList.isEmpty()) {
            score += Math.min(15, projectExperienceList.size() * 7.5f);
        }
        
        // 技能 15分
        if (!skillList.isEmpty()) {
            score += Math.min(15, skillList.size() * 3);
        }
        
        // 证书 5分
        if (!certificates.isEmpty()) {
            score += Math.min(5, certificates.size() * 2.5f);
        }
        
        this.completenessScore = score;
        return score;
    }

    /**
     * 导出简历
     */
    public String exportToText() {
        StringBuilder sb = new StringBuilder();
        sb.append("=============== 个人简历 ===============\n\n");
        
        sb.append("【个人信息】\n");
        sb.append(personalInfo).append("\n\n");
        
        sb.append("【教育背景】\n");
        for (Education edu : educationList) {
            sb.append("  - ").append(edu).append("\n");
        }
        sb.append("\n");
        
        sb.append("【工作经历】\n");
        for (WorkExperience work : workExperienceList) {
            sb.append("  - ").append(work).append("\n");
        }
        sb.append("\n");
        
        sb.append("【项目经验】\n");
        for (ProjectExperience project : projectExperienceList) {
            sb.append("  - ").append(project).append("\n");
        }
        sb.append("\n");
        
        sb.append("【专业技能】\n");
        for (Skill skill : skillList) {
            sb.append("  - ").append(skill).append("\n");
        }
        sb.append("\n");
        
        sb.append("【证书资质】\n");
        for (String cert : certificates) {
            sb.append("  - ").append(cert).append("\n");
        }
        
        sb.append("\n=========================================\n");
        sb.append("简历完整度: ").append(String.format("%.1f%%", completenessScore)).append("\n");
        
        return sb.toString();
    }

    /**
     * 更新简历章节
     */
    public void updateSection(String section, Object content) {
        this.updateTime = LocalDateTime.now();
        System.out.println("简历章节 [" + section + "] 已更新");
        calculateCompleteness();
    }

    /**
     * 获取AI分析报告
     */
    public String getAIAnalysisReport() {
        if (aiAnalysisResult == null) {
            return "暂无AI分析结果，请先进行简历分析";
        }
        return aiAnalysisResult;
    }

    /**
     * 设置AI分析结果
     */
    public void setAIAnalysisResult(String result) {
        this.aiAnalysisResult = result;
    }

    // 添加方法
    public void addEducation(Education education) {
        educationList.add(education);
        calculateCompleteness();
        this.updateTime = LocalDateTime.now();
    }

    public void addWorkExperience(WorkExperience experience) {
        workExperienceList.add(experience);
        calculateCompleteness();
        this.updateTime = LocalDateTime.now();
    }

    public void addProjectExperience(ProjectExperience project) {
        projectExperienceList.add(project);
        calculateCompleteness();
        this.updateTime = LocalDateTime.now();
    }

    public void addSkill(Skill skill) {
        // 避免重复技能
        if (!skillList.contains(skill)) {
            skillList.add(skill);
            calculateCompleteness();
            this.updateTime = LocalDateTime.now();
        }
    }

    public void addCertificate(String certificate) {
        certificates.add(certificate);
        calculateCompleteness();
        this.updateTime = LocalDateTime.now();
    }

    // Getters
    public String getResumeId() {
        return resumeId;
    }

    public String getUserId() {
        return userId;
    }

    public String getPersonalInfo() {
        return personalInfo;
    }

    public void setPersonalInfo(String personalInfo) {
        this.personalInfo = personalInfo;
        calculateCompleteness();
        this.updateTime = LocalDateTime.now();
    }

    public List<Education> getEducationList() {
        return Collections.unmodifiableList(educationList);
    }

    public List<WorkExperience> getWorkExperienceList() {
        return Collections.unmodifiableList(workExperienceList);
    }

    public List<ProjectExperience> getProjectExperienceList() {
        return Collections.unmodifiableList(projectExperienceList);
    }

    public List<Skill> getSkillList() {
        return Collections.unmodifiableList(skillList);
    }

    public List<String> getCertificates() {
        return Collections.unmodifiableList(certificates);
    }

    public float getCompletenessScore() {
        return completenessScore;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Resume resume = (Resume) o;
        return Objects.equals(resumeId, resume.resumeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(resumeId);
    }

    @Override
    public String toString() {
        return String.format("Resume{resumeId='%s', completeness=%.1f%%, skills=%d, experiences=%d}", 
            resumeId, completenessScore, skillList.size(), workExperienceList.size());
    }
}
