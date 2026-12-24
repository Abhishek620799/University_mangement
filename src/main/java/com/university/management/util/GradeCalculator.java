package com.university.management.util;

import com.university.management.enums.ResultStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class GradeCalculator {

    private GradeCalculator() {}

    public static BigDecimal calculatePercentage(BigDecimal total, BigDecimal maxTotal) {
        if (maxTotal == null || maxTotal.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return total.multiply(new BigDecimal("100"))
                .divide(maxTotal, 2, RoundingMode.HALF_UP);
    }

    public static String calculateGrade(BigDecimal percentage) {
        double p = percentage.doubleValue();
        if (p >= 90) return "A+";
        if (p >= 80) return "A";
        if (p >= 70) return "B+";
        if (p >= 60) return "B";
        if (p >= 50) return "C";
        if (p >= 40) return "D";
        return "F";
    }

    public static ResultStatus calculateStatus(BigDecimal percentage, double passingPercentage) {
        return percentage.doubleValue() >= passingPercentage ? ResultStatus.PASS : ResultStatus.FAIL;
    }
}
