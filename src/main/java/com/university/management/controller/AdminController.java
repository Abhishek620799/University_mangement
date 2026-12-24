package com.university.management.controller;

import com.university.management.dto.common.ApiResponse;
import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.AcademicRequests.AnnouncementRequest;
import com.university.management.dto.request.AcademicRequests.TimetableRequest;
import com.university.management.dto.request.ManagementRequests.*;
import com.university.management.dto.response.Responses.*;
import com.university.management.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Manage students, faculty, departments, courses, semesters, enrollments, timetable, and analytics")
public class AdminController {

    private final DepartmentService departmentService;
    private final AcademicService academicService;
    private final CourseService courseService;
    private final StudentService studentService;
    private final FacultyService facultyService;
    private final EnrollmentService enrollmentService;
    private final TimetableService timetableService;
    private final AnnouncementService announcementService;
    private final AdminSettingsService settingsService;
    private final MarksService marksService;

    // --- Analytics ---
    @GetMapping("/analytics")
    @Operation(summary = "Dashboard overview counts")
    public ResponseEntity<ApiResponse<DashboardAnalyticsResponse>> getAnalytics() {
        return ResponseEntity.ok(ApiResponse.ok(settingsService.getDashboardAnalytics()));
    }

    // --- Departments ---
    @PostMapping("/departments")
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(@Valid @RequestBody DepartmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Department created", departmentService.create(request)));
    }

    @PutMapping("/departments/{id}")
    public ResponseEntity<ApiResponse<DepartmentResponse>> updateDepartment(
            @PathVariable Long id, @Valid @RequestBody DepartmentRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Department updated", departmentService.update(id, request)));
    }

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<PageResponse<DepartmentResponse>>> getDepartments(
            @RequestParam(required = false) String search, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(departmentService.search(search, pageable)));
    }

    @GetMapping("/departments/{id}")
    public ResponseEntity<ApiResponse<DepartmentResponse>> getDepartment(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(departmentService.getById(id)));
    }

    @DeleteMapping("/departments/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        departmentService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Department deleted"));
    }

    // --- Academic Sessions & Semesters ---
    @PostMapping("/sessions")
    public ResponseEntity<ApiResponse<AcademicSessionResponse>> createSession(@Valid @RequestBody AcademicSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Academic session created", academicService.createSession(request)));
    }

    @GetMapping("/sessions")
    public ResponseEntity<ApiResponse<List<AcademicSessionResponse>>> getSessions() {
        return ResponseEntity.ok(ApiResponse.ok(academicService.getAllSessions()));
    }

    @PostMapping("/semesters")
    public ResponseEntity<ApiResponse<SemesterResponse>> createSemester(@Valid @RequestBody SemesterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Semester created", academicService.createSemester(request)));
    }

    @GetMapping("/semesters")
    public ResponseEntity<ApiResponse<List<SemesterResponse>>> getSemesters(
            @RequestParam(required = false) Long sessionId) {
        return ResponseEntity.ok(ApiResponse.ok(
                sessionId != null ? academicService.getSemestersBySession(sessionId) : academicService.getAllSemesters()));
    }

    // --- Courses ---
    @PostMapping("/courses")
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(@Valid @RequestBody CourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Course created", courseService.create(request)));
    }

    @PutMapping("/courses/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable Long id, @Valid @RequestBody CourseRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Course updated", courseService.update(id, request)));
    }

    @GetMapping("/courses")
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> getCourses(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long semesterId,
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(courseService.search(departmentId, semesterId, activeOnly, search, pageable)));
    }

    @GetMapping("/courses/{id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourse(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(courseService.getById(id)));
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        courseService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Course deleted"));
    }

    @PostMapping("/faculty-courses")
    @Operation(summary = "Assign a faculty member to a course")
    public ResponseEntity<ApiResponse<FacultyCourseResponse>> assignFacultyToCourse(
            @Valid @RequestBody AssignFacultyCourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Faculty assigned to course", courseService.assignFaculty(request)));
    }

    @GetMapping("/courses/{courseId}/faculty")
    public ResponseEntity<ApiResponse<List<FacultyCourseResponse>>> getCourseFaculty(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.ok(courseService.getCourseFaculty(courseId)));
    }

    // --- Students ---
    @PostMapping("/students")
    public ResponseEntity<ApiResponse<StudentResponse>> createStudent(@Valid @RequestBody StudentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Student created", studentService.create(request)));
    }

    @GetMapping("/students")
    public ResponseEntity<ApiResponse<PageResponse<StudentResponse>>> getStudents(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Integer semester,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.search(departmentId, semester, search, pageable)));
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.getById(id)));
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(
            @PathVariable Long id, @Valid @RequestBody StudentUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Student updated", studentService.update(id, request)));
    }

    @PatchMapping("/students/{id}/status")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudentStatus(
            @PathVariable Long id, @Valid @RequestBody AccountStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Student status updated", studentService.updateStatus(id, request)));
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Student deleted"));
    }

    // --- Faculty ---
    @PostMapping("/faculty")
    public ResponseEntity<ApiResponse<FacultyResponse>> createFaculty(@Valid @RequestBody FacultyCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Faculty created", facultyService.create(request)));
    }

    @GetMapping("/faculty")
    public ResponseEntity<ApiResponse<PageResponse<FacultyResponse>>> getFaculty(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(facultyService.search(departmentId, search, pageable)));
    }

    @GetMapping("/faculty/{id}")
    public ResponseEntity<ApiResponse<FacultyResponse>> getFacultyById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(facultyService.getById(id)));
    }

    @PutMapping("/faculty/{id}")
    public ResponseEntity<ApiResponse<FacultyResponse>> updateFaculty(
            @PathVariable Long id, @Valid @RequestBody FacultyUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Faculty updated", facultyService.update(id, request)));
    }

    @PatchMapping("/faculty/{id}/status")
    public ResponseEntity<ApiResponse<FacultyResponse>> updateFacultyStatus(
            @PathVariable Long id, @Valid @RequestBody AccountStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Faculty status updated", facultyService.updateStatus(id, request)));
    }

    @DeleteMapping("/faculty/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFaculty(@PathVariable Long id) {
        facultyService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Faculty deleted"));
    }

    // --- Enrollments ---
    @PostMapping("/enrollments")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enrollStudent(@Valid @RequestBody EnrollmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Student enrolled", enrollmentService.enrollStudent(request, false)));
    }

    @GetMapping("/students/{studentId}/enrollments")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getStudentEnrollments(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(enrollmentService.getEnrollmentsByStudent(studentId)));
    }

    @DeleteMapping("/enrollments/{id}")
    public ResponseEntity<ApiResponse<Void>> dropEnrollment(@PathVariable Long id) {
        enrollmentService.dropEnrollment(id, false);
        return ResponseEntity.ok(ApiResponse.message("Enrollment dropped"));
    }

    // --- Timetable ---
    @PostMapping("/timetable")
    public ResponseEntity<ApiResponse<TimetableResponse>> createTimetable(@Valid @RequestBody TimetableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Timetable slot created", timetableService.create(request)));
    }

    @PutMapping("/timetable/{id}")
    public ResponseEntity<ApiResponse<TimetableResponse>> updateTimetable(
            @PathVariable Long id, @Valid @RequestBody TimetableRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Timetable slot updated", timetableService.update(id, request)));
    }

    @GetMapping("/timetable")
    public ResponseEntity<ApiResponse<List<TimetableResponse>>> getTimetable() {
        return ResponseEntity.ok(ApiResponse.ok(timetableService.getAll()));
    }

    @DeleteMapping("/timetable/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTimetable(@PathVariable Long id) {
        timetableService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Timetable slot deleted"));
    }

    // --- Announcements ---
    @PostMapping("/announcements")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> publishAnnouncement(@Valid @RequestBody AnnouncementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Announcement published", announcementService.publish(request)));
    }

    @GetMapping("/announcements")
    public ResponseEntity<ApiResponse<PageResponse<AnnouncementResponse>>> getAnnouncements(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(announcementService.getAll(pageable)));
    }

    @DeleteMapping("/announcements/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAnnouncement(@PathVariable Long id) {
        announcementService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Announcement deleted"));
    }

    // --- Marks Audit ---
    @GetMapping("/marks/{marksId}/history")
    public ResponseEntity<ApiResponse<List<MarksHistoryResponse>>> getMarksHistory(@PathVariable Long marksId) {
        return ResponseEntity.ok(ApiResponse.ok(marksService.getMarksHistory(marksId)));
    }
}
