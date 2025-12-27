package com.recruitment.service.ai;

import com.recruitment.model.entity.Resume;
import com.recruitment.model.valueobject.Skill;

import java.util.*;

/**
 * 自然语言处理服务类
 * 对应类图中的AI服务-自然语言处理服务
 */
public class NLPService {
    private String parserEngine;
    private Set<String> supportedLanguages;
    private float recognitionAccuracy;

    // 单例模式
    private static NLPService instance;

    private NLPService() {
        this.parserEngine = "SimpleNLPEngine";
        this.supportedLanguages = new HashSet<>(Arrays.asList("zh", "en"));
        this.recognitionAccuracy = 0.85f;
    }

    public static synchronized NLPService getInstance() {
        if (instance == null) {
            instance = new NLPService();
        }
        return instance;
    }

    /**
     * 提取实体信息
     * @param text 待分析文本
     * @return 实体列表
     */
    public List<Entity> extractEntities(String text) {
        List<Entity> entities = new ArrayList<>();
        
        if (text == null || text.isEmpty()) {
            return entities;
        }

        // 简单的关键词提取模拟
        // 技能实体
        String[] skillKeywords = {"Java", "Python", "Spring", "MySQL", "Redis", 
                                   "Vue", "React", "JavaScript", "C++", "Git"};
        for (String skill : skillKeywords) {
            if (text.toLowerCase().contains(skill.toLowerCase())) {
                entities.add(new Entity(skill, "SKILL", calculateConfidence()));
            }
        }

        // 学历实体
        String[] eduKeywords = {"本科", "硕士", "博士", "学士", "大专", "Bachelor", "Master", "PhD"};
        for (String edu : eduKeywords) {
            if (text.contains(edu)) {
                entities.add(new Entity(edu, "EDUCATION", calculateConfidence()));
            }
        }

        // 公司类型实体
        if (text.contains("有限公司") || text.contains("科技") || text.contains("集团")) {
            entities.add(new Entity("公司", "ORGANIZATION", calculateConfidence()));
        }

        return entities;
    }

    /**
     * 解析文档结构
     * @param content 文档内容
     * @return 文档结构
     */
    public DocumentStructure parseDocumentStructure(String content) {
        DocumentStructure structure = new DocumentStructure();
        
        // 简单的段落分割
        String[] paragraphs = content.split("\n\n");
        
        for (String paragraph : paragraphs) {
            if (paragraph.contains("教育") || paragraph.contains("学历")) {
                structure.addSection("education", paragraph);
            } else if (paragraph.contains("工作") || paragraph.contains("经历")) {
                structure.addSection("experience", paragraph);
            } else if (paragraph.contains("技能") || paragraph.contains("专业")) {
                structure.addSection("skills", paragraph);
            } else if (paragraph.contains("项目")) {
                structure.addSection("projects", paragraph);
            } else {
                structure.addSection("other", paragraph);
            }
        }
        
        return structure;
    }

    /**
     * 计算文本相似度
     * @param text1 文本1
     * @param text2 文本2
     * @return 相似度 (0-1)
     */
    public float calculateSimilarity(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return 0.0f;
        }
        
        // 简单的Jaccard相似度计算
        Set<String> words1 = new HashSet<>(Arrays.asList(text1.toLowerCase().split("\\s+")));
        Set<String> words2 = new HashSet<>(Arrays.asList(text2.toLowerCase().split("\\s+")));
        
        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);
        
        Set<String> union = new HashSet<>(words1);
        union.addAll(words2);
        
        if (union.isEmpty()) {
            return 0.0f;
        }
        
        return (float) intersection.size() / union.size();
    }

    /**
     * 文本分类
     * @param text 待分类文本
     * @return 分类结果
     */
    public Classification classifyText(String text) {
        Classification classification = new Classification();
        
        // 简单的关键词分类
        if (text.contains("技术") || text.contains("开发") || text.contains("工程师")) {
            classification.setCategory("技术类");
            classification.setConfidence(0.8f);
        } else if (text.contains("销售") || text.contains("市场") || text.contains("运营")) {
            classification.setCategory("市场类");
            classification.setConfidence(0.75f);
        } else if (text.contains("财务") || text.contains("会计") || text.contains("审计")) {
            classification.setCategory("财务类");
            classification.setConfidence(0.8f);
        } else {
            classification.setCategory("其他");
            classification.setConfidence(0.5f);
        }
        
        return classification;
    }

    /**
     * 生成文本摘要
     * @param text 原文本
     * @param maxLength 最大长度
     * @return 摘要
     */
    public String generateSummary(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        
        // 简单截取前N个字符作为摘要
        String summary = text.substring(0, maxLength);
        int lastPeriod = summary.lastIndexOf("。");
        int lastComma = summary.lastIndexOf("，");
        
        int cutPoint = Math.max(lastPeriod, lastComma);
        if (cutPoint > maxLength / 2) {
            summary = summary.substring(0, cutPoint + 1);
        }
        
        return summary + "...";
    }

    /**
     * 从简历文本提取技能
     */
    public List<Skill> extractSkillsFromText(String text) {
        List<Skill> skills = new ArrayList<>();
        List<Entity> entities = extractEntities(text);
        
        for (Entity entity : entities) {
            if ("SKILL".equals(entity.getType())) {
                // 根据上下文推断熟练度
                int proficiency = inferProficiency(text, entity.getValue());
                skills.add(new Skill(entity.getValue(), proficiency));
            }
        }
        
        return skills;
    }

    private int inferProficiency(String text, String skill) {
        String context = text.toLowerCase();
        if (context.contains("精通" + skill.toLowerCase()) || 
            context.contains(skill.toLowerCase() + "精通")) {
            return 5;
        } else if (context.contains("熟练") || context.contains("熟悉")) {
            return 4;
        } else if (context.contains("掌握") || context.contains("了解")) {
            return 3;
        }
        return 2;
    }

    private float calculateConfidence() {
        // 模拟置信度，基于识别准确率加随机波动
        return recognitionAccuracy + (float) (Math.random() * 0.1 - 0.05);
    }

    // Getters
    public String getParserEngine() {
        return parserEngine;
    }

    public Set<String> getSupportedLanguages() {
        return supportedLanguages;
    }

    public float getRecognitionAccuracy() {
        return recognitionAccuracy;
    }

    /**
     * 实体类 - 内部类
     */
    public static class Entity {
        private String value;
        private String type;
        private float confidence;

        public Entity(String value, String type, float confidence) {
            this.value = value;
            this.type = type;
            this.confidence = confidence;
        }

        public String getValue() {
            return value;
        }

        public String getType() {
            return type;
        }

        public float getConfidence() {
            return confidence;
        }

        @Override
        public String toString() {
            return String.format("Entity{value='%s', type='%s', confidence=%.2f}", 
                value, type, confidence);
        }
    }

    /**
     * 文档结构类 - 内部类
     */
    public static class DocumentStructure {
        private Map<String, List<String>> sections;

        public DocumentStructure() {
            this.sections = new HashMap<>();
        }

        public void addSection(String sectionName, String content) {
            sections.computeIfAbsent(sectionName, k -> new ArrayList<>()).add(content);
        }

        public List<String> getSection(String sectionName) {
            return sections.getOrDefault(sectionName, new ArrayList<>());
        }

        public Map<String, List<String>> getAllSections() {
            return sections;
        }

        @Override
        public String toString() {
            return "DocumentStructure{sections=" + sections.keySet() + "}";
        }
    }

    /**
     * 分类结果类 - 内部类
     */
    public static class Classification {
        private String category;
        private float confidence;

        public void setCategory(String category) {
            this.category = category;
        }

        public void setConfidence(float confidence) {
            this.confidence = confidence;
        }

        public String getCategory() {
            return category;
        }

        public float getConfidence() {
            return confidence;
        }

        @Override
        public String toString() {
            return String.format("Classification{category='%s', confidence=%.2f}", 
                category, confidence);
        }
    }
}
