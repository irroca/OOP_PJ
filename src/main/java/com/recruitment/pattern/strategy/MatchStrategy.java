package com.recruitment.pattern.strategy;

import com.recruitment.model.entity.Job;
import com.recruitment.model.entity.Resume;

/**
 * 匹配策略接口 - 策略模式
 * 定义不同的人岗匹配算法
 */
public interface MatchStrategy {
    /**
     * 计算匹配分数
     * @param resume 简历
     * @param job 职位
     * @return 匹配分数 (0-100)
     */
    float calculateMatch(Resume resume, Job job);

    /**
     * 获取策略名称
     */
    String getStrategyName();

    /**
     * 获取策略描述
     */
    String getDescription();
}
