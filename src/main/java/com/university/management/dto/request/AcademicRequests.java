package com.university.management.dto.request;

import com.university.management.enums.AttendanceStatus;
import com.university.management.enums.RoleType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AcademicRequests {

    @Data
    public static class MarkAttendanceRequest {
        @NotNull(message = "Student ID is required")
        private Long studentId;

        @NotNull(message = "Course ID is required")
        private Long courseId;

        @NotNull(message = "Attendance date is required")
        private LocalDate attendanceDate;

        @NotNull(message = "Attendance status is required")
        private AttendanceStatus status;

        @Size(max = 255)
        private String remarks;
    }

    @Data
    public static class UpdateAttendanceRequest {
        @NotNull(message = "Attendance status is required")
        private AttendanceStatus status;

        @Size(max = 255)
        private String remarks;
    }

    @Data
    public static class UpsertMarksRequest {
        @NotNull(message = "Student ID is required")
        private Long studentId;

        @NotNull(message = "Course ID is required")
        private Long courseId;

        private Long semesterId;

        @NotNull
        @DecimalMin("0.00")
        private BigDecimal internalMarks = BigDecimal.ZERO;

        @NotNull
        @DecimalMin("0.00")
        private BigDecimal assignmentMarks = BigDecimal.ZERO;

        @NotNull
        @DecimalMin("0.00")
        private BigDecimal midSemesterMarks = BigDecimal.ZERO;

        @NotNull
        @DecimalMin("0.00")
        private BigDecimal finalExamMarks = BigDecimal.ZERO;

        @NotNull
        @DecimalMin("1.00")
        private BigDecimal maxTotalMarks = new BigDecimal("100.00");

        @Size(max = 255)
        private String reason;
    }

    @Data
    public static class CreateAssignmentRequest {
        @NotNull(message = "Course ID is required")
        private Long courseId;

        @NotBlank(message = "Title is required")
        @Size(max = 200)
        private String title;

        private String description;

        @NotNull(message = "Deadline is required")
        private Instant deadline;

        @NotNull
        @DecimalMin("1.00")
        private BigDecimal maxMarks = new BigDecimal("10.00");
    }

    @Data
    public static class SubmitAssignmentRequest {
        @NotNull(message = "Assignment ID is required")
        private Long assignmentId;

        private String contentText;
    }

    @Data
    public static class EvaluateSubmissionRequest {
        @NotNull(message = "Marks obtained is required")
        @DecimalMin("0.00")
        private BigDecimal marksObtained;

        @Size(max = 1000)
        private String feedback;
    }

    @Data
    public static class TimetableRequest {
        @NotNull(message = "Course ID is required")
        private Long courseId;

        @NotNull(message = "Faculty ID is required")
        private Long facultyId;

        @NotBlank(message = "Classroom is required")
        @Size(max = 50)
        private String classroom;

        @NotNull(message = "Day of week is required")
        private DayOfWeek dayOfWeek;

        @NotNull(message = "Start time is required")
        private LocalTime startTime;

        @NotNull(message = "End time is required")
        private LocalTime endTime;

        private Boolean active = true;
    }

    @Data
    public static class AnnouncementRequest {
        @NotBlank(message = "Title is required")
        @Size(max = 200)
        private String title;

        @NotBlank(message = "Content is required")
        private String content;

        private Long courseId;
        private RoleType targetRole;
    }
}
