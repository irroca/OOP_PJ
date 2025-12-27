package com.recruitment.model.valueobject;

import java.time.LocalDate;
import java.util.Objects;

/**
 * 工作经历值对象
 */
public class WorkExperience {
    private final String companyName;
    private final String position;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String description;

    public WorkExperience(String companyName, String position, 
                          LocalDate startDate, LocalDate endDate, String description) {
        this.companyName = Objects.requireNonNull(companyName, "公司名称不能为空");
        this.position = Objects.requireNonNull(position, "职位不能为空");
        this.startDate = startDate;
        this.endDate = endDate;
        this.description = description;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getPosition() {
        return position;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 判断是否为当前工作
     */
    public boolean isCurrent() {
        return endDate == null;
    }

    /**
     * 计算工作时长（月）
     */
    public int getDurationInMonths() {
        if (startDate == null) {
            return 0;
        }
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        return (end.getYear() - startDate.getYear()) * 12 + 
               (end.getMonthValue() - startDate.getMonthValue());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkExperience that = (WorkExperience) o;
        return Objects.equals(companyName, that.companyName) &&
               Objects.equals(position, that.position) &&
               Objects.equals(startDate, that.startDate) &&
               Objects.equals(endDate, that.endDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(companyName, position, startDate, endDate);
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%s至%s)", 
            companyName, position,
            startDate != null ? startDate.toString() : "未知",
            endDate != null ? endDate.toString() : "至今");
    }
}
