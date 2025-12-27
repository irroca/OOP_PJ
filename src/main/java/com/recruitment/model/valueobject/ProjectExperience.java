package com.recruitment.model.valueobject;

import java.util.Objects;

/**
 * 项目经验值对象
 */
public class ProjectExperience {
    private final String projectName;
    private final String role;
    private final String description;
    private final String technologies;
    private final String achievement;

    public ProjectExperience(String projectName, String role, String description, 
                             String technologies, String achievement) {
        this.projectName = Objects.requireNonNull(projectName, "项目名称不能为空");
        this.role = role;
        this.description = description;
        this.technologies = technologies;
        this.achievement = achievement;
    }

    public String getProjectName() {
        return projectName;
    }

    public String getRole() {
        return role;
    }

    public String getDescription() {
        return description;
    }

    public String getTechnologies() {
        return technologies;
    }

    public String getAchievement() {
        return achievement;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProjectExperience that = (ProjectExperience) o;
        return Objects.equals(projectName, that.projectName) &&
               Objects.equals(role, that.role);
    }

    @Override
    public int hashCode() {
        return Objects.hash(projectName, role);
    }

    @Override
    public String toString() {
        return String.format("项目: %s | 角色: %s | 技术栈: %s", projectName, role, technologies);
    }
}
