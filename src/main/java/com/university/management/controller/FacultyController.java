package com.university.management.controller;

import com.university.management.dto.common.ApiResponse;
import com.university.management.dto.request.AcademicRequests.*;
import com.university.management.dto.response.Responses.*;
import com.university.management.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/faculty")
@PreAuthorize("hasAnyRole('FACULTY','ADMIN','SUPER_ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Faculty", description = "Assigned courses, enrolled students, attendance, marks, assignments, and announcements")
public class FacultyController {

    private final FacultyService facultyService;
    private final EnrollmentService enrollmentService;
    private final AttendanceService attendanceService;
    private final MarksService marksService;
    private final AssignmentService assignmentService;
    private final TimetableService timetableService;
    private final AnnouncementService announcementService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<FacultyResponse>> getProfile() {
        return ResponseEntity.ok(ApiResponse.ok(facultyService.getCurrentFacultyProfile()));
    }

    @GetMapping("/courses")
    @Operation(summary = "View courses assigned to the logged-in faculty member")
    public ResponseEntity<ApiResponse<List<FacultyCourseResponse>>> getAssignedCourses() {
        return ResponseEntity.ok(ApiResponse.ok(facultyService.getMyAssignedCourses()));
    }

    @GetMapping("/students")
    @Operation(summary = "View students enrolled in a course")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getEnrolledStudents(@RequestParam Long courseId) {
        return ResponseEntity.ok(ApiResponse.ok(enrollmentService.getEnrollmentsByCourseForFaculty(courseId)));
    }

    // --- Attendance ---
    @PostMapping("/attendance")
    @Operation(summary = "Mark attendance for a student in an assigned course")
    public ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(
            @Valid @RequestBody MarkAttendanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Attendance marked", attendanceService.markAttendance(request)));
    }

    @PutMapping("/attendance/{id}")
    public ResponseEntity<ApiResponse<AttendanceResponse>> updateAttendance(
            @PathVariable Long id, @Valid @RequestBody UpdateAttendanceRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Attendance updated", attendanceService.updateAttendance(id, request)));
    }

    @GetMapping("/attendance")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendanceByCourse(
            @RequestParam Long courseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.ok(attendanceService.getByCourse(courseId, date)));
    }

    @GetMapping("/attendance/report")
    public ResponseEntity<ApiResponse<AttendanceSummaryResponse>> getStudentAttendanceReport(
            @RequestParam Long studentId, @RequestParam Long courseId) {
        return ResponseEntity.ok(ApiResponse.ok(attendanceService.getStudentCourseSummary(studentId, courseId)));
    }

    // --- Marks ---
    @PostMapping("/marks")
    @Operation(summary = "Create or update student marks (keeps change history)")
    public ResponseEntity<ApiResponse<MarksResponse>> upsertMarks(@Valid @RequestBody UpsertMarksRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Marks saved", marksService.upsertMarks(request)));
    }

    @GetMapping("/marks")
    public ResponseEntity<ApiResponse<List<MarksResponse>>> getMarksByCourse(@RequestParam Long courseId) {
        return ResponseEntity.ok(ApiResponse.ok(marksService.getByCourse(courseId)));
    }

    @GetMapping("/marks/{marksId}/history")
    public ResponseEntity<ApiResponse<List<MarksHistoryResponse>>> getMarksHistory(@PathVariable Long marksId) {
        return ResponseEntity.ok(ApiResponse.ok(marksService.getMarksHistory(marksId)));
    }

    @GetMapping("/students/{studentId}/performance")
    public ResponseEntity<ApiResponse<SemesterResultResponse>> getStudentPerformance(
            @PathVariable Long studentId, @RequestParam(required = false) Long semesterId) {
        return ResponseEntity.ok(ApiResponse.ok(marksService.getStudentSemesterResult(studentId, semesterId, false)));
    }

    // --- Assignments & Submissions ---
    @PostMapping(value = "/assignments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create an assignment with an optional attachment file")
    public ResponseEntity<ApiResponse<AssignmentResponse>> createAssignment(
            @RequestPart("data") @Valid CreateAssignmentRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Assignment created", assignmentService.createAssignment(request, file)));
    }

    @GetMapping("/assignments")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getMyAssignments() {
        return ResponseEntity.ok(ApiResponse.ok(assignmentService.getMyFacultyAssignments()));
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    public ResponseEntity<ApiResponse<List<SubmissionResponse>>> getSubmissions(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(ApiResponse.ok(assignmentService.getSubmissionsForAssignment(assignmentId)));
    }

    @PutMapping("/submissions/{submissionId}/evaluate")
    public ResponseEntity<ApiResponse<SubmissionResponse>> evaluateSubmission(
            @PathVariable Long submissionId, @Valid @RequestBody EvaluateSubmissionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Submission evaluated", assignmentService.evaluateSubmission(submissionId, request)));
    }

    // --- Timetable & Announcements ---
    @GetMapping("/timetable")
    public ResponseEntity<ApiResponse<List<TimetableResponse>>> getTimetable() {
        return ResponseEntity.ok(ApiResponse.ok(timetableService.getMyFacultyTimetable()));
    }

    @PostMapping("/announcements")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> publishAnnouncement(
            @Valid @RequestBody AnnouncementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Announcement published", announcementService.publish(request)));
    }

    @GetMapping("/announcements")
    public ResponseEntity<ApiResponse<List<AnnouncementResponse>>> getAnnouncements() {
        return ResponseEntity.ok(ApiResponse.ok(announcementService.getVisibleForCurrentUser()));
    }
}
