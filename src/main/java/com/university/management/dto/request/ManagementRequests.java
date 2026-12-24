package com.university.management.dto.request;

import com.university.management.enums.AccountStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ManagementRequests {

    @Data
    public static class DepartmentRequest {
        @NotBlank(message = "Department name is required")
        @Size(max = 120)
        private String name;

        @NotBlank(message = "Department code is required")
        @Size(max = 20)
        private String code;

        @Size(max = 500)
        private String description;

        private Long headFacultyId;
        private Boolean active = true;
    }

    @Data
    public static class AcademicSessionRequest {
        @NotBlank(message = "Session name is required")
        @Size(max = 50)
        private String name;

        @NotNull(message = "Start date is required")
        private LocalDate startDate;

        @NotNull(message = "End date is required")
        private LocalDate endDate;

        private Boolean active = true;
    }

    @Data
    public static class SemesterRequest {
        @NotNull(message = "Semester number is required")
        @Min(1)
        @Max(12)
        private Integer number;

        @NotBlank(message = "Semester name is required")
        @Size(max = 50)
        private String name;

        @NotNull(message = "Academic session ID is required")
        private Long academicSessionId;

        @NotNull(message = "Start date is required")
        private LocalDate startDate;

        @NotNull(message = "End date is required")
        private LocalDate endDate;

        private Boolean active = true;
    }

    @Data
    public static class CourseRequest {
        @NotBlank(message = "Course code is required")
        @Size(max = 30)
        private String code;

        @NotBlank(message = "Course title is required")
        @Size(max = 150)
        private String title;

        @Size(max = 500)
        private String description;

        @NotNull(message = "Credits are required")
        @Min(1)
        @Max(10)
        private Integer credits;

        @NotNull(message = "Capacity is required")
        @Min(1)
        @Max(500)
        private Integer capacity;

        @NotNull(message = "Department ID is required")
        private Long departmentId;

        private Long semesterId;
        private Boolean active = true;
    }

    @Data
    public static class StudentCreateRequest {
        @NotBlank(message = "Full name is required")
        @Size(max = 120)
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email
        @Size(max = 150)
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100)
        private String password;

        @Size(max = 20)
        private String phone;

        @Size(max = 300)
        private String address;

        private LocalDate dateOfBirth;
        private Long departmentId;

        @Size(max = 40)
        private String enrollmentNumber;

        @NotNull(message = "Admission year is required")
        @Min(2000)
        @Max(2100)
        private Integer admissionYear;

        @Min(1)
        @Max(12)
        private Integer currentSemester = 1;
    }

    @Data
    public static class StudentUpdateRequest {
        @Size(max = 120)
        private String fullName;

        @Size(max = 20)
        private String phone;

        @Size(max = 300)
        private String address;

        private LocalDate dateOfBirth;
        private Long departmentId;

        @Min(1)
        @Max(12)
        private Integer currentSemester;
    }

    @Data
    public static class FacultyCreateRequest {
        @NotBlank(message = "Full name is required")
        @Size(max = 120)
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email
        @Size(max = 150)
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100)
        private String password;

        @Size(max = 20)
        private String phone;

        @Size(max = 40)
        private String employeeCode;

        private Long departmentId;

        @Size(max = 150)
        private String qualification;

        @Min(0)
        @Max(60)
        private Integer experienceYears = 0;

        @Size(max = 100)
        private String designation;

        private LocalDate joiningDate;
    }

    @Data
    public static class FacultyUpdateRequest {
        @Size(max = 120)
        private String fullName;

        @Size(max = 20)
        private String phone;

        private Long departmentId;

        @Size(max = 150)
        private String qualification;

        @Min(0)
        @Max(60)
        private Integer experienceYears;

        @Size(max = 100)
        private String designation;

        private LocalDate joiningDate;
    }

    @Data
    public static class AccountStatusRequest {
        @NotNull(message = "Status is required")
        private AccountStatus status;
    }

    @Data
    public static class AssignFacultyCourseRequest {
        @NotNull(message = "Faculty ID is required")
        private Long facultyId;

        @NotNull(message = "Course ID is required")
        private Long courseId;
    }

    @Data
    public static class EnrollmentRequest {
        private Long studentId;

        @NotNull(message = "Course ID is required")
        private Long courseId;

        private Long semesterId;
    }

    @Data
    public static class UniversitySettingRequest {
        @NotBlank(message = "Setting key is required")
        @Size(max = 100)
        private String settingKey;

        @NotBlank(message = "Setting value is required")
        @Size(max = 500)
        private String settingValue;

        @Size(max = 255)
        private String description;
    }
}
