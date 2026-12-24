package com.university.management.controller;

import com.university.management.dto.common.ApiResponse;
import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.AcademicRequests.SubmitAssignmentRequest;
import com.university.management.dto.request.ManagementRequests.EnrollmentRequest;
import com.university.management.dto.request.ManagementRequests.StudentUpdateRequest;
import com.university.management.dto.response.Responses.*;
import com.university.management.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
@Tag(name = "Student", description = "Self-service student portal endpoints (strictly scoped to current student)")
public class StudentController {

    private final StudentService studentService;
    private final DepartmentService departmentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final AttendanceService attendanceService;
    private final MarksService marksService;
    private final AssignmentService assignmentService;
    private final TimetableService timetableService;
    private final AnnouncementService announcementService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<StudentResponse>> getProfile() {
        return ResponseEntity.ok(ApiResponse.ok(studentService.getCurrentStudentProfile()));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<StudentResponse>> updateProfile(@Valid @RequestBody StudentUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Profile updated", studentService.updateCurrentStudentProfile(request)));
    }

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<PageResponse<DepartmentResponse>>> getDepartments(
            @RequestParam(required = false) String search, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(departmentService.search(search, pageable)));
    }

    @GetMapping("/courses")
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> getAvailableCourses(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(courseService.search(departmentId, semesterId, true, search, pageable)));
    }

    @PostMapping("/enrollments")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(@Valid @RequestBody EnrollmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Enrolled successfully", enrollmentService.enrollStudent(request, true)));
    }

    @GetMapping("/enrollments")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getMyEnrollments() {
        return ResponseEntity.ok(ApiResponse.ok(enrollmentService.getMyEnrollments()));
    }

    @DeleteMapping("/enrollments/{id}")
    public ResponseEntity<ApiResponse<Void>> dropEnrollment(@PathVariable Long id) {
        enrollmentService.dropEnrollment(id, true);
        return ResponseEntity.ok(ApiResponse.message("Course dropped successfully"));
    }

    @GetMapping("/attendance")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getMyAttendance(
            @RequestParam(required = false) Long courseId) {
        return ResponseEntity.ok(ApiResponse.ok(attendanceService.getMyAttendance(courseId)));
    }

    @GetMapping("/attendance/summary")
    public ResponseEntity<ApiResponse<List<AttendanceSummaryResponse>>> getMyAttendanceSummary() {
        return ResponseEntity.ok(ApiResponse.ok(attendanceService.getMyAttendanceSummary()));
    }

    @GetMapping("/marks")
    public ResponseEntity<ApiResponse<List<MarksResponse>>> getMyMarks() {
        return ResponseEntity.ok(ApiResponse.ok(marksService.getMyMarks()));
    }

    @GetMapping("/results")
    public ResponseEntity<ApiResponse<SemesterResultResponse>> getMySemesterResult(
            @RequestParam(required = false) Long semesterId) {
        return ResponseEntity.ok(ApiResponse.ok(marksService.getStudentSemesterResult(null, semesterId, true)));
    }

    @GetMapping("/results/pdf")
    @Operation(summary = "Download official semester report card PDF")
    public ResponseEntity<byte[]> downloadReportCardPdf(@RequestParam(required = false) Long semesterId) {
        byte[] pdf = marksService.generateMyReportCardPdf(semesterId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report-card.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/timetable")
    public ResponseEntity<ApiResponse<List<TimetableResponse>>> getMyTimetable() {
        return ResponseEntity.ok(ApiResponse.ok(timetableService.getMyStudentTimetable()));
    }

    @GetMapping("/assignments")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getMyAssignments() {
        return ResponseEntity.ok(ApiResponse.ok(assignmentService.getMyStudentAssignments()));
    }

    @PostMapping(value = "/assignments/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Submit an assignment with optional file upload")
    public ResponseEntity<ApiResponse<SubmissionResponse>> submitAssignment(
            @RequestPart("data") @Valid SubmitAssignmentRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Assignment submitted", assignmentService.submitAssignment(request, file)));
    }

    @GetMapping("/submissions")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getMySubmissions() {
        return ResponseEntity.ok(ApiResponse.ok(assignmentService.getMySubmissions()));
    }

    @GetMapping("/announcements")
    public ResponseEntity<ApiResponse<List<AnnouncementResponse>>> getAnnouncements() {
        return ResponseEntity.ok(ApiResponse.ok(announcementService.getVisibleForCurrentUser()));
    }
}
