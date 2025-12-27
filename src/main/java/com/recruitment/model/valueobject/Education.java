package com.recruitment.model.valueobject;

import java.time.LocalDate;
import java.util.Objects;

/**
 * 教育背景值对象
 */
public class Education {
    private final String schoolName;
    private final String degree;
    private final String major;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Education(String schoolName, String degree, String major, 
                     LocalDate startDate, LocalDate endDate) {
        this.schoolName = Objects.requireNonNull(schoolName, "学校名称不能为空");
        this.degree = Objects.requireNonNull(degree, "学历不能为空");
        this.major = major;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getDegree() {
        return degree;
    }

    public String getMajor() {
        return major;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * 计算教育时长（年）
     */
    public int getDurationInYears() {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return endDate.getYear() - startDate.getYear();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Education education = (Education) o;
        return Objects.equals(schoolName, education.schoolName) &&
               Objects.equals(degree, education.degree) &&
               Objects.equals(major, education.major) &&
               Objects.equals(startDate, education.startDate) &&
               Objects.equals(endDate, education.endDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(schoolName, degree, major, startDate, endDate);
    }

    @Override
    public String toString() {
        return String.format("%s - %s(%s) %s至%s", 
            schoolName, major, degree, 
            startDate != null ? startDate.toString() : "未知",
            endDate != null ? endDate.toString() : "至今");
    }
}
