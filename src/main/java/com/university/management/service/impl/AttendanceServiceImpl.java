package com.university.management.service.impl;

import com.university.management.dto.request.AcademicRequests.MarkAttendanceRequest;
import com.university.management.dto.request.AcademicRequests.UpdateAttendanceRequest;
import com.university.management.dto.response.Responses.AttendanceResponse;
import com.university.management.dto.response.Responses.AttendanceSummaryResponse;
import com.university.management.entity.Attendance;
import com.university.management.entity.Course;
import com.university.management.entity.Enrollment;
import com.university.management.entity.Faculty;
import com.university.management.entity.Student;
import com.university.management.enums.AttendanceStatus;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.enums.RoleType;
import com.university.management.exception.BadRequestException;
import com.university.management.exception.ConflictException;
import com.university.management.exception.ForbiddenOperationException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.*;
import com.university.management.security.CustomUserDetails;
import com.university.management.service.AttendanceService;
import com.university.management.service.AuditLogService;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public AttendanceResponse markAttendance(MarkAttendanceRequest request) {
        Faculty faculty = verifyFacultyAssignment(request.getCourseId());
        Student student = studentRepository.findByIdAndDeletedFalse(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + request.getStudentId()));
        Course course = courseRepository.findByIdAndDeletedFalse(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.getCourseId()));

        if (!enrollmentRepository.existsByStudent_IdAndCourse_IdAndStatusAndDeletedFalse(
                student.getId(), course.getId(), EnrollmentStatus.ENROLLED)) {
            throw new BadRequestException("Student is not enrolled in course: " + course.getCode());
        }

        if (attendanceRepository.findByStudent_IdAndCourse_IdAndAttendanceDate(
                student.getId(), course.getId(), request.getAttendanceDate()).isPresent()) {
            throw new ConflictException("Attendance already marked for this student, course, and date");
        }

        Attendance attendance = Attendance.builder()
                .student(student)
                .course(course)
                .markedByFaculty(faculty)
                .attendanceDate(request.getAttendanceDate())
                .status(request.getStatus())
                .remarks(request.getRemarks())
                .build();
        attendance = attendanceRepository.save(attendance);
        auditLogService.log("MARK_ATTENDANCE", "Attendance", String.valueOf(attendance.getId()),
                student.getEnrollmentNumber() + " | " + course.getCode() + " | " + request.getAttendanceDate() + " -> " + request.getStatus());
        return mapper.toAttendanceResponse(attendance);
    }

    @Override
    @Transactional
    public AttendanceResponse updateAttendance(Long id, UpdateAttendanceRequest request) {
        Attendance attendance = attendanceRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found: " + id));
        Faculty faculty = verifyFacultyAssignment(attendance.getCourse().getId());
        attendance.setStatus(request.getStatus());
        attendance.setRemarks(request.getRemarks());
        if (faculty != null) {
            attendance.setMarkedByFaculty(faculty);
        }
        attendance = attendanceRepository.save(attendance);
        auditLogService.log("UPDATE_ATTENDANCE", "Attendance", String.valueOf(id), "Updated to " + request.getStatus());
        return mapper.toAttendanceResponse(attendance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getByCourse(Long courseId, LocalDate date) {
        verifyFacultyAssignment(courseId);
        List<Attendance> list = (date != null)
                ? attendanceRepository.findByCourse_IdAndAttendanceDateAndDeletedFalse(courseId, date)
                : attendanceRepository.findByCourse_IdAndDeletedFalseOrderByAttendanceDateDesc(courseId);
        return list.stream().map(mapper::toAttendanceResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMyAttendance(Long courseId) {
        Student student = studentRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        List<Attendance> list = (courseId != null)
                ? attendanceRepository.findByStudent_IdAndCourse_IdAndDeletedFalseOrderByAttendanceDateDesc(student.getId(), courseId)
                : attendanceRepository.findByStudent_IdAndDeletedFalseOrderByAttendanceDateDesc(student.getId());
        return list.stream().map(mapper::toAttendanceResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceSummaryResponse> getMyAttendanceSummary() {
        Student student = studentRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        List<Enrollment> enrollments = enrollmentRepository.findByStudent_IdAndStatusAndDeletedFalse(
                student.getId(), EnrollmentStatus.ENROLLED);
        return enrollments.stream()
                .map(e -> buildSummary(student, e.getCourse()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceSummaryResponse getStudentCourseSummary(Long studentId, Long courseId) {
        verifyFacultyAssignment(courseId);
        Student student = studentRepository.findByIdAndDeletedFalse(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        Course course = courseRepository.findByIdAndDeletedFalse(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseId));
        return buildSummary(student, course);
    }

    private AttendanceSummaryResponse buildSummary(Student student, Course course) {
        List<Attendance> records = attendanceRepository
                .findByStudent_IdAndCourse_IdAndDeletedFalseOrderByAttendanceDateDesc(student.getId(), course.getId());
        long total = records.size();
        long present = records.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
        long late = records.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count();
        long leave = records.stream().filter(a -> a.getStatus() == AttendanceStatus.LEAVE).count();
        long absent = records.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();
        double percentage = total == 0 ? 0.0 : Math.round(((present + late) * 10000.0) / total) / 100.0;

        return AttendanceSummaryResponse.builder()
                .studentId(student.getId())
                .studentName(student.getUser().getFullName())
                .courseId(course.getId())
                .courseCode(course.getCode())
                .courseTitle(course.getTitle())
                .totalClasses(total)
                .presentCount(present)
                .lateCount(late)
                .leaveCount(leave)
                .absentCount(absent)
                .attendancePercentage(percentage)
                .build();
    }

    private Faculty verifyFacultyAssignment(Long courseId) {
        CustomUserDetails current = SecurityUtils.getCurrentUser();
        if (current.getRole() == RoleType.FACULTY) {
            Faculty faculty = facultyRepository.findByUser_IdAndDeletedFalse(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
            if (!facultyCourseRepository.existsByFaculty_IdAndCourse_IdAndActiveTrueAndDeletedFalse(faculty.getId(), courseId)) {
                throw new ForbiddenOperationException("You are not assigned to this course");
            }
            return faculty;
        }
        return null;
    }
}
