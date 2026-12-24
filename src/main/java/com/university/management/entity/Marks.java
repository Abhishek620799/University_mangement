package com.university.management.entity;

import com.university.management.enums.ResultStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "marks", uniqueConstraints = {
        @UniqueConstraint(name = "uk_marks_student_course", columnNames = {"student_id", "course_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Marks extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "semester_id")
    private Semester semester;

    @Column(name = "internal_marks", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal internalMarks = BigDecimal.ZERO;

    @Column(name = "assignment_marks", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal assignmentMarks = BigDecimal.ZERO;

    @Column(name = "mid_semester_marks", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal midSemesterMarks = BigDecimal.ZERO;

    @Column(name = "final_exam_marks", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal finalExamMarks = BigDecimal.ZERO;

    @Column(name = "max_total_marks", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal maxTotalMarks = new BigDecimal("100.00");

    @Column(name = "total_marks", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal totalMarks = BigDecimal.ZERO;

    @Column(name = "percentage", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal percentage = BigDecimal.ZERO;

    @Column(name = "grade", nullable = false, length = 5)
    @Builder.Default
    private String grade = "F";

    @Enumerated(EnumType.STRING)
    @Column(name = "result_status", nullable = false, length = 20)
    @Builder.Default
    private ResultStatus resultStatus = ResultStatus.FAIL;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by_faculty_id")
    private Faculty updatedByFaculty;
}
