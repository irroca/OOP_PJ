package com.recruitment.pattern.strategy;

import com.recruitment.model.entity.Job;
import com.recruitment.model.entity.Resume;

/**
 * 匹配策略上下文 - 策略模式
 * 持有策略引用，允许运行时切换策略
 */
public class MatchContext {
    private MatchStrategy strategy;

    public MatchContext() {
        // 默认使用综合匹配策略
        this.strategy = new ComprehensiveMatchStrategy();
    }

    public MatchContext(MatchStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * 设置匹配策略
     */
    public void setStrategy(MatchStrategy strategy) {
        this.strategy = strategy;
        System.out.println("[策略切换] 当前使用: " + strategy.getStrategyName());
    }

    /**
     * 执行匹配计算
     */
    public float executeMatch(Resume resume, Job job) {
        System.out.println("[匹配计算] 使用策略: " + strategy.getStrategyName());
        float score = strategy.calculateMatch(resume, job);
        System.out.println("[匹配计算] 匹配分数: " + String.format("%.1f", score));
        return score;
    }

    /**
     * 获取当前策略信息
     */
    public String getStrategyInfo() {
        return String.format("策略名称: %s\n策略描述: %s", 
                strategy.getStrategyName(), strategy.getDescription());
    }

    /**
     * 获取当前策略
     */
    public MatchStrategy getStrategy() {
        return strategy;
    }

    /**
     * 预设策略：技术岗位
     */
    public static MatchContext forTechPosition() {
        MatchContext context = new MatchContext(new SkillMatchStrategy());
        return context;
    }

    /**
     * 预设策略：管理岗位
     */
    public static MatchContext forManagementPosition() {
        MatchContext context = new MatchContext(new ExperienceMatchStrategy(5));
        return context;
    }

    /**
     * 预设策略：综合岗位
     */
    public static MatchContext forGeneralPosition() {
        return new MatchContext(new ComprehensiveMatchStrategy());
    }
}
