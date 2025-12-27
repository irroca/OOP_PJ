package com.recruitment.model.valueobject;

import java.util.Objects;

/**
 * 薪资范围值对象
 * 值对象是不可变的，通过值来比较相等性
 */
public class SalaryRange {
    private final double minSalary;
    private final double maxSalary;
    private final String currency;

    public SalaryRange(double minSalary, double maxSalary, String currency) {
        if (minSalary < 0 || maxSalary < 0) {
            throw new IllegalArgumentException("薪资不能为负数");
        }
        if (minSalary > maxSalary) {
            throw new IllegalArgumentException("最低薪资不能大于最高薪资");
        }
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
        this.currency = currency != null ? currency : "CNY";
    }

    public SalaryRange(double minSalary, double maxSalary) {
        this(minSalary, maxSalary, "CNY");
    }

    public double getMinSalary() {
        return minSalary;
    }

    public double getMaxSalary() {
        return maxSalary;
    }

    public String getCurrency() {
        return currency;
    }

    /**
     * 验证薪资范围是否有效
     */
    public boolean isValid() {
        return minSalary >= 0 && maxSalary >= minSalary;
    }

    /**
     * 获取薪资中位数
     */
    public double getMedian() {
        return (minSalary + maxSalary) / 2;
    }

    /**
     * 判断给定薪资是否在范围内
     */
    public boolean contains(double salary) {
        return salary >= minSalary && salary <= maxSalary;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SalaryRange that = (SalaryRange) o;
        return Double.compare(that.minSalary, minSalary) == 0 &&
               Double.compare(that.maxSalary, maxSalary) == 0 &&
               Objects.equals(currency, that.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(minSalary, maxSalary, currency);
    }

    @Override
    public String toString() {
        return String.format("%s %.0f-%.0f", currency, minSalary, maxSalary);
    }
}
