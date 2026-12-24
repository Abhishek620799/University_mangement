package com.university.management.dto.response;

import com.university.management.enums.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class Responses {

    private Responses() {}

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType;
        private long expiresInMs;
        private UserResponse user;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UserResponse {
        private Long id;
        private String fullName;
        private String email;
        private String phone;
        private RoleType role;
        private AccountStatus status;
        private Instant createdAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DepartmentResponse {
        private Long id;
        private String name;
        private String code;
        private String description;
        private Long headFacultyId;
        private String headFacultyName;
        private boolean active;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AcademicSessionResponse {
        private Long id;
        private String name;
        private LocalDate startDate;
        private LocalDate endDate;
        private boolean active;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SemesterResponse {
        private Long id;
        private Integer number;
        private String name;
        private Long academicSessionId;
        private String academicSessionName;
        private LocalDate startDate;
        private LocalDate endDate;
        private boolean active;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CourseResponse {
        private Long id;
        private String code;
        private String title;
        private String description;
        private Integer credits;
        private Integer capacity;
        private long enrolledCount;
        private Long departmentId;
        private String departmentName;
        private Long semesterId;
        private String semesterName;
        private boolean active;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class StudentResponse {
        private Long id;
        private Long userId;
        private String fullName;
        private String email;
        private String phone;
        private String address;
        private LocalDate dateOfBirth;
        private String enrollmentNumber;
        private Long departmentId;
        private String departmentName;
        private Integer admissionYear;
        private Integer currentSemester;
        private AccountStatus status;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class FacultyResponse {
        private Long id;
        private Long userId;
        private String fullName;
        private String email;
        private String phone;
        private String employeeCode;
        private Long departmentId;
        private String departmentName;
        private String qualification;
        private Integer experienceYears;
        private String designation;
        private LocalDate joiningDate;
        private AccountStatus status;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class FacultyCourseResponse {
        private Long id;
        private Long facultyId;
        private String facultyName;
        private Long courseId;
        private String courseCode;
        private String courseTitle;
        private String departmentName;
        private LocalDate assignedDate;
        private boolean active;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class EnrollmentResponse {
        private Long id;
        private Long studentId;
        private String studentName;
        private String enrollmentNumber;
        private Long courseId;
        private String courseCode;
        private String courseTitle;
        private Integer credits;
        private Long semesterId;
        private String semesterName;
        private LocalDate enrollmentDate;
        private EnrollmentStatus status;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AttendanceResponse {
        private Long id;
        private Long studentId;
        private String studentName;
        private String enrollmentNumber;
        private Long courseId;
        private String courseCode;
        private String courseTitle;
        private LocalDate attendanceDate;
        private AttendanceStatus status;
        private String remarks;
        private String markedByFacultyName;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AttendanceSummaryResponse {
        private Long studentId;
        private String studentName;
        private Long courseId;
        private String courseCode;
        private String courseTitle;
        private long totalClasses;
        private long presentCount;
        private long lateCount;
        private long leaveCount;
        private long absentCount;
        private double attendancePercentage;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class MarksResponse {
        private Long id;
        private Long studentId;
        private String studentName;
        private String enrollmentNumber;
        private Long courseId;
        private String courseCode;
        private String courseTitle;
        private Integer credits;
        private Long semesterId;
        private String semesterName;
        private BigDecimal internalMarks;
        private BigDecimal assignmentMarks;
        private BigDecimal midSemesterMarks;
        private BigDecimal finalExamMarks;
        private BigDecimal maxTotalMarks;
        private BigDecimal totalMarks;
        private BigDecimal percentage;
        private String grade;
        private ResultStatus resultStatus;
        private String updatedByFacultyName;
        private Instant updatedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class MarksHistoryResponse {
        private Long id;
        private Long marksId;
        private BigDecimal previousInternal;
        private BigDecimal newInternal;
        private BigDecimal previousAssignment;
        private BigDecimal newAssignment;
        private BigDecimal previousMidSem;
        private BigDecimal newMidSem;
        private BigDecimal previousFinal;
        private BigDecimal newFinal;
        private BigDecimal previousTotal;
        private BigDecimal newTotal;
        private String changedByEmail;
        private String reason;
        private Instant changedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SemesterResultResponse {
        private Long studentId;
        private String studentName;
        private String enrollmentNumber;
        private Long semesterId;
        private String semesterName;
        private List<MarksResponse> courses;
        private BigDecimal overallPercentage;
        private String overallGrade;
        private ResultStatus overallStatus;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AssignmentResponse {
        private Long id;
        private Long courseId;
        private String courseCode;
        private String courseTitle;
        private Long facultyId;
        private String facultyName;
        private String title;
        private String description;
        private Instant deadline;
        private BigDecimal maxMarks;
        private String attachmentPath;
        private Instant createdAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SubmissionResponse {
        private Long id;
        private Long assignmentId;
        private String assignmentTitle;
        private Long studentId;
        private String studentName;
        private String enrollmentNumber;
        private String contentText;
        private String filePath;
        private Instant submittedAt;
        private SubmissionStatus status;
        private BigDecimal marksObtained;
        private String feedback;
        private Instant evaluatedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TimetableResponse {
        private Long id;
        private Long courseId;
        private String courseCode;
        private String courseTitle;
        private Long facultyId;
        private String facultyName;
        private String classroom;
        private DayOfWeek dayOfWeek;
        private LocalTime startTime;
        private LocalTime endTime;
        private boolean active;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AnnouncementResponse {
        private Long id;
        private String title;
        private String content;
        private String authorName;
        private Long courseId;
        private String courseCode;
        private RoleType targetRole;
        private Instant publishedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AuditLogResponse {
        private Long id;
        private String actorEmail;
        private String action;
        private String entityType;
        private String entityId;
        private String details;
        private Instant createdAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UniversitySettingResponse {
        private Long id;
        private String settingKey;
        private String settingValue;
        private String description;
        private Instant updatedAt;
        private String updatedBy;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DashboardAnalyticsResponse {
        private long totalStudents;
        private long totalFaculty;
        private long totalAdmins;
        private long totalDepartments;
        private long totalCourses;
        private long totalActiveEnrollments;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PasswordResetTokenResponse {
        private String message;
        private String resetToken;
    }
}
