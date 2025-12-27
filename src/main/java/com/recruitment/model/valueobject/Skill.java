package com.recruitment.model.valueobject;

import java.util.Objects;

/**
 * 技能值对象
 */
public class Skill {
    private final String name;
    private final int proficiencyLevel; // 1-5级熟练度
    private final int yearsOfExperience;

    public Skill(String name, int proficiencyLevel, int yearsOfExperience) {
        this.name = Objects.requireNonNull(name, "技能名称不能为空");
        if (proficiencyLevel < 1 || proficiencyLevel > 5) {
            throw new IllegalArgumentException("熟练度必须在1-5之间");
        }
        this.proficiencyLevel = proficiencyLevel;
        this.yearsOfExperience = Math.max(0, yearsOfExperience);
    }

    public Skill(String name, int proficiencyLevel) {
        this(name, proficiencyLevel, 0);
    }

    public String getName() {
        return name;
    }

    public int getProficiencyLevel() {
        return proficiencyLevel;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    /**
     * 获取熟练度描述
     */
    public String getProficiencyDescription() {
        return switch (proficiencyLevel) {
            case 1 -> "了解";
            case 2 -> "初级";
            case 3 -> "中级";
            case 4 -> "高级";
            case 5 -> "精通";
            default -> "未知";
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Skill skill = (Skill) o;
        return Objects.equals(name.toLowerCase(), skill.name.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }

    @Override
    public String toString() {
        return String.format("%s(%s, %d年经验)", name, getProficiencyDescription(), yearsOfExperience);
    }
}
