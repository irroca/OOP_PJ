package com.recruitment.service.ai;

import com.recruitment.model.entity.Application;
import com.recruitment.model.entity.Job;
import com.recruitment.model.entity.Resume;
import com.recruitment.model.valueobject.Skill;

import java.util.*;

/**
 * AI服务类
 * 对应类图中的AI服务模块
 * 使用策略模式和模板方法模式
 */
public class AIService {
    private String serviceId;
    private String modelType;
    private String version;
    private boolean serviceActive;
    
    // 单例模式
    private static AIService instance;

    private AIService() {
        this.serviceId = UUID.randomUUID().toString();
        this.modelType = "RecruitmentAI";
        this.version = "1.0.0";
        this.serviceActive = true;
    }

    /**
     * 获取AI服务实例 - 单例模式
     */
    public static synchronized AIService getInstance() {
        if (instance == null) {
            instance = new AIService();
        }
        return instance;
    }

    /**
     * 分析简历内容
     * @param resume 待分析的简历
     * @return 分析结果
     */
    public ResumeAnalysis analyzeResume(Resume resume) {
        System.out.println("【AI服务】正在分析简历...");
        
        ResumeAnalysis analysis = new ResumeAnalysis();
        
        // 模拟AI分析过程
        analysis.setCompleteness(resume.calculateCompleteness());
        analysis.setSkillCount(resume.getSkillList().size());
        analysis.setExperienceYears(calculateTotalExperience(resume));
        
        // 生成优化建议
        List<String> suggestions = new ArrayList<>();
        if (resume.getCompletenessScore() < 60) {
            suggestions.add("建议完善个人信息和工作经历");
        }
        if (resume.getSkillList().size() < 3) {
            suggestions.add("建议添加更多专业技能");
        }
        if (resume.getProjectExperienceList().isEmpty()) {
            suggestions.add("建议添加项目经验以展示实践能力");
        }
        analysis.setSuggestions(suggestions);
        
        // 计算综合评分
        float score = calculateResumeScore(resume);
        analysis.setOverallScore(score);
        
        // 设置分析结果到简历
        resume.setAIAnalysisResult(analysis.toString());
        
        System.out.println("【AI服务】简历分析完成，综合评分: " + score);
        return analysis;
    }

    /**
     * 职位匹配计算
     * @param resume 简历
     * @param job 职位
     * @return 匹配结果
     */
    public MatchResult calculateMatch(Resume resume, Job job) {
        System.out.println("【AI服务】正在计算匹配度...");
        
        MatchResult result = new MatchResult();
        result.setResumeId(resume.getResumeId());
        result.setJobId(job.getJobId());
        
        // 技能匹配
        float skillMatch = calculateSkillMatch(resume, job);
        result.setSkillMatchScore(skillMatch);
        
        // 经验匹配
        float experienceMatch = calculateExperienceMatch(resume, job);
        result.setExperienceMatchScore(experienceMatch);
        
        // 综合匹配分数
        float overallScore = skillMatch * 0.6f + experienceMatch * 0.4f;
        result.setOverallScore(overallScore);
        
        // 生成匹配详情
        result.generateMatchDetails(resume, job);
        
        System.out.println("【AI服务】匹配计算完成，综合匹配度: " + String.format("%.1f%%", overallScore));
        return result;
    }

    /**
     * 面试评估
     * @param answers 面试回答列表
     * @return 评估结果
     */
    public InterviewEvaluation evaluateInterview(List<String> answers) {
        System.out.println("【AI服务】正在评估面试表现...");
        
        InterviewEvaluation evaluation = new InterviewEvaluation();
        
        // 模拟评估每个回答
        List<Float> scores = new ArrayList<>();
        for (String answer : answers) {
            float score = evaluateAnswer(answer);
            scores.add(score);
        }
        
        evaluation.setAnswerScores(scores);
        evaluation.setAverageScore(calculateAverage(scores));
        evaluation.generateFeedback();
        
        System.out.println("【AI服务】面试评估完成，平均分: " + evaluation.getAverageScore());
        return evaluation;
    }

    /**
     * 生成面试问题
     * @param resume 简历
     * @param job 职位
     * @return 面试问题列表
     */
    public List<InterviewQuestion> generateInterviewQuestions(Resume resume, Job job) {
        System.out.println("【AI服务】正在生成面试问题...");
        
        List<InterviewQuestion> questions = new ArrayList<>();
        
        // 基础问题
        questions.add(new InterviewQuestion("请简单介绍一下你自己", "基础", 1));
        questions.add(new InterviewQuestion("你为什么对这个职位感兴趣？", "动机", 1));
        
        // 根据技能生成问题
        for (Skill skill : resume.getSkillList()) {
            String question = String.format("请描述你使用%s的经验和项目案例", skill.getName());
            questions.add(new InterviewQuestion(question, "技能", 2));
        }
        
        // 根据职位要求生成问题
        for (String req : job.getRequirements()) {
            if (req.length() > 5) {
                String question = String.format("关于%s，你有什么相关经验？", req);
                questions.add(new InterviewQuestion(question, "专业", 3));
            }
        }
        
        // 情景问题
        questions.add(new InterviewQuestion("描述一个你解决复杂问题的经历", "行为", 2));
        questions.add(new InterviewQuestion("你如何处理工作中的压力？", "行为", 2));
        
        System.out.println("【AI服务】已生成 " + questions.size() + " 个面试问题");
        return questions;
    }

    /**
     * 智能对话响应
     */
    public String chat(String message) {
        // 简单的关键词匹配响应
        if (message.contains("职位") || message.contains("工作")) {
            return "我可以帮您搜索合适的职位，请告诉我您感兴趣的领域和期望薪资。";
        } else if (message.contains("简历")) {
            return "我可以帮您分析简历并提供优化建议，请先上传您的简历。";
        } else if (message.contains("面试")) {
            return "我可以为您提供AI模拟面试，帮助您提前准备。是否开始？";
        } else {
            return "您好！我是智能招聘助手，可以帮您搜索职位、分析简历和模拟面试。";
        }
    }

    // ========== 私有辅助方法 ==========

    private int calculateTotalExperience(Resume resume) {
        int totalMonths = 0;
        for (var exp : resume.getWorkExperienceList()) {
            totalMonths += exp.getDurationInMonths();
        }
        return totalMonths / 12;
    }

    private float calculateResumeScore(Resume resume) {
        float score = resume.getCompletenessScore() * 0.5f;
        score += Math.min(30, resume.getSkillList().size() * 5);
        score += Math.min(20, resume.getWorkExperienceList().size() * 10);
        return Math.min(100, score);
    }

    private float calculateSkillMatch(Resume resume, Job job) {
        if (resume.getSkillList().isEmpty() || job.getRequirements().isEmpty()) {
            return 50.0f;
        }
        
        int matchCount = 0;
        for (Skill skill : resume.getSkillList()) {
            for (String req : job.getRequirements()) {
                if (req.toLowerCase().contains(skill.getName().toLowerCase())) {
                    matchCount++;
                    break;
                }
            }
        }
        
        float matchRate = (float) matchCount / job.getRequirements().size();
        return Math.min(100, 50 + matchRate * 50);
    }

    private float calculateExperienceMatch(Resume resume, Job job) {
        int years = calculateTotalExperience(resume);
        // 假设职位要求3年经验
        if (years >= 3) {
            return 100.0f;
        } else if (years >= 1) {
            return 70.0f;
        } else {
            return 50.0f;
        }
    }

    private float evaluateAnswer(String answer) {
        // 简单模拟：根据回答长度和关键词评分
        float score = 60.0f;
        if (answer.length() > 50) score += 10;
        if (answer.length() > 100) score += 10;
        if (answer.contains("项目") || answer.contains("经验")) score += 10;
        if (answer.contains("团队") || answer.contains("合作")) score += 5;
        return Math.min(100, score);
    }

    private float calculateAverage(List<Float> scores) {
        if (scores.isEmpty()) return 0;
        float sum = 0;
        for (float score : scores) {
            sum += score;
        }
        return sum / scores.size();
    }

    // Getters
    public String getServiceId() {
        return serviceId;
    }

    public String getModelType() {
        return modelType;
    }

    public String getVersion() {
        return version;
    }

    public boolean isServiceActive() {
        return serviceActive;
    }

    /**
     * 简历分析结果 - 内部类
     */
    public static class ResumeAnalysis {
        private float completeness;
        private int skillCount;
        private int experienceYears;
        private float overallScore;
        private List<String> suggestions;

        public void setCompleteness(float completeness) {
            this.completeness = completeness;
        }

        public void setSkillCount(int skillCount) {
            this.skillCount = skillCount;
        }

        public void setExperienceYears(int experienceYears) {
            this.experienceYears = experienceYears;
        }

        public void setOverallScore(float overallScore) {
            this.overallScore = overallScore;
        }

        public void setSuggestions(List<String> suggestions) {
            this.suggestions = suggestions;
        }

        public float getOverallScore() {
            return overallScore;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("【AI简历分析报告】\n");
            sb.append("完整度: ").append(String.format("%.1f%%", completeness)).append("\n");
            sb.append("技能数量: ").append(skillCount).append("\n");
            sb.append("工作年限: ").append(experienceYears).append("年\n");
            sb.append("综合评分: ").append(String.format("%.1f", overallScore)).append("\n");
            sb.append("优化建议:\n");
            for (String suggestion : suggestions) {
                sb.append("  - ").append(suggestion).append("\n");
            }
            return sb.toString();
        }
    }

    /**
     * 匹配结果 - 内部类
     */
    public static class MatchResult {
        private String resumeId;
        private String jobId;
        private float skillMatchScore;
        private float experienceMatchScore;
        private float overallScore;
        private List<String> matchDetails;

        public void setResumeId(String resumeId) {
            this.resumeId = resumeId;
        }

        public void setJobId(String jobId) {
            this.jobId = jobId;
        }

        public void setSkillMatchScore(float skillMatchScore) {
            this.skillMatchScore = skillMatchScore;
        }

        public void setExperienceMatchScore(float experienceMatchScore) {
            this.experienceMatchScore = experienceMatchScore;
        }

        public void setOverallScore(float overallScore) {
            this.overallScore = overallScore;
        }

        public float getOverallScore() {
            return overallScore;
        }

        public void generateMatchDetails(Resume resume, Job job) {
            matchDetails = new ArrayList<>();
            matchDetails.add("技能匹配度: " + String.format("%.1f%%", skillMatchScore));
            matchDetails.add("经验匹配度: " + String.format("%.1f%%", experienceMatchScore));
            matchDetails.add("目标职位: " + job.getTitle());
            matchDetails.add("候选人技能数: " + resume.getSkillList().size());
        }

        @Override
        public String toString() {
            return String.format("MatchResult{overall=%.1f%%, skill=%.1f%%, exp=%.1f%%}", 
                overallScore, skillMatchScore, experienceMatchScore);
        }
    }

    /**
     * 面试评估结果 - 内部类
     */
    public static class InterviewEvaluation {
        private List<Float> answerScores;
        private float averageScore;
        private String feedback;

        public void setAnswerScores(List<Float> answerScores) {
            this.answerScores = answerScores;
        }

        public void setAverageScore(float averageScore) {
            this.averageScore = averageScore;
        }

        public float getAverageScore() {
            return averageScore;
        }

        public void generateFeedback() {
            if (averageScore >= 80) {
                feedback = "表现优秀，回答全面且有深度";
            } else if (averageScore >= 60) {
                feedback = "表现良好，建议在某些方面加强";
            } else {
                feedback = "需要更多准备，建议多练习常见面试问题";
            }
        }

        public String getFeedback() {
            return feedback;
        }

        @Override
        public String toString() {
            return String.format("InterviewEvaluation{avgScore=%.1f, feedback='%s'}", 
                averageScore, feedback);
        }
    }

    /**
     * 面试问题 - 内部类
     */
    public static class InterviewQuestion {
        private String question;
        private String category;
        private int difficulty;

        public InterviewQuestion(String question, String category, int difficulty) {
            this.question = question;
            this.category = category;
            this.difficulty = difficulty;
        }

        public String getQuestion() {
            return question;
        }

        public String getCategory() {
            return category;
        }

        public int getDifficulty() {
            return difficulty;
        }

        @Override
        public String toString() {
            return String.format("[%s-难度%d] %s", category, difficulty, question);
        }
    }
}
