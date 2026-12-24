package com.university.management;

import com.university.management.enums.ResultStatus;
import com.university.management.util.GradeCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GradeCalculatorTest {

    @Test
    void calculatesPercentageGradeAndStatus() {
        BigDecimal pct = GradeCalculator.calculatePercentage(new BigDecimal("85.00"), new BigDecimal("100.00"));
        assertEquals(new BigDecimal("85.00"), pct);
        assertEquals("A", GradeCalculator.calculateGrade(pct));
        assertEquals(ResultStatus.PASS, GradeCalculator.calculateStatus(pct, 40.0));
    }

    @Test
    void marksFailBelowPassingThreshold() {
        BigDecimal pct = GradeCalculator.calculatePercentage(new BigDecimal("35.00"), new BigDecimal("100.00"));
        assertEquals("F", GradeCalculator.calculateGrade(pct));
        assertEquals(ResultStatus.FAIL, GradeCalculator.calculateStatus(pct, 40.0));
    }
}
