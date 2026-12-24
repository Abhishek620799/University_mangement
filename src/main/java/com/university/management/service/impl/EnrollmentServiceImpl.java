package com.university.management.service.impl;

import com.university.management.dto.request.ManagementRequests.EnrollmentRequest;
import com.university.management.dto.response.Responses.EnrollmentResponse;
import com.university.management.entity.Course;
import com.university.management.entity.Enrollment;
import com.university.management.entity.Faculty;
import com.university.management.entity.Semester;
import com.university.management.entity.Student;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.enums.RoleType;
import com.university.management.exception.BadRequestException;
import com.university.management.exception.ConflictException;
import com.university.management.exception.ForbiddenOperationException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.*;
import com.university.management.security.CustomUserDetails;
import com.university.management.service.AuditLogService;
import com.university.management.service.EnrollmentService;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final SemesterRepository semesterRepository;
    private final FacultyRepository facultyRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public EnrollmentResponse enrollStudent(EnrollmentRequest request, boolean selfEnroll) {
        Student student;
        if (selfEnroll) {
            student = studentRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        } else {
            if (request.getStudentId() == null) {
                throw new BadRequestException("Student ID is required for admin enrollment");
            }
            student = studentRepository.findByIdAndDeletedFalse(request.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + request.getStudentId()));
        }

        Course course = courseRepository.findByIdAndDeletedFalse(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.getCourseId()));
        if (!course.isActive()) {
            throw new BadRequestException("Course is not active for enrollment: " + course.getCode());
        }

        if (enrollmentRepository.existsByStudent_IdAndCourse_IdAndStatusAndDeletedFalse(
                student.getId(), course.getId(), EnrollmentStatus.ENROLLED)) {
            throw new ConflictException("Student is already enrolled in course: " + course.getCode());
        }

        long activeCount = enrollmentRepository.countByCourse_IdAndStatusAndDeletedFalse(
                course.getId(), EnrollmentStatus.ENROLLED);
        if (activeCount >= course.getCapacity()) {
            throw new ConflictException("Course capacity is full for: " + course.getCode());
        }

        Semester semester = request.getSemesterId() != null
                ? semesterRepository.findByIdAndDeletedFalse(request.getSemesterId())
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found: " + request.getSemesterId()))
                : course.getSemester();

        Enrollment enrollment = enrollmentRepository.findByStudent_IdAndCourse_Id(student.getId(), course.getId())
                .map(existing -> {
                    existing.setStatus(EnrollmentStatus.ENROLLED);
                    existing.setDeleted(false);
                    existing.setEnrollmentDate(LocalDate.now());
                    existing.setSemester(semester);
                    return existing;
                })
                .orElseGet(() -> Enrollment.builder()
                        .student(student)
                        .course(course)
                        .semester(semester)
                        .enrollmentDate(LocalDate.now())
                        .status(EnrollmentStatus.ENROLLED)
                        .build());

        enrollment = enrollmentRepository.save(enrollment);
        auditLogService.log("ENROLL_STUDENT", "Enrollment", String.valueOf(enrollment.getId()),
                student.getEnrollmentNumber() + " -> " + course.getCode());
        return mapper.toEnrollmentResponse(enrollment);
    }

    @Override
    @Transactional
    public void dropEnrollment(Long enrollmentId, boolean selfDrop) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .filter(e -> !e.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found: " + enrollmentId));

        if (selfDrop) {
            Long currentUserId = SecurityUtils.getCurrentUser().getId();
            if (!enrollment.getStudent().getUser().getId().equals(currentUserId)) {
                throw new ForbiddenOperationException("Students can only drop their own enrollments");
            }
        }
        enrollment.setStatus(EnrollmentStatus.DROPPED);
        enrollmentRepository.save(enrollment);
        auditLogService.log("DROP_ENROLLMENT", "Enrollment", String.valueOf(enrollmentId), "Enrollment dropped");
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getMyEnrollments() {
        Student student = studentRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return enrollmentRepository.findByStudent_IdAndStatusAndDeletedFalse(student.getId(), EnrollmentStatus.ENROLLED)
                .stream().map(mapper::toEnrollmentResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsByCourseForFaculty(Long courseId) {
        CustomUserDetails current = SecurityUtils.getCurrentUser();
        if (current.getRole() == RoleType.FACULTY) {
            Faculty faculty = facultyRepository.findByUser_IdAndDeletedFalse(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
            if (!facultyCourseRepository.existsByFaculty_IdAndCourse_IdAndActiveTrueAndDeletedFalse(faculty.getId(), courseId)) {
                throw new ForbiddenOperationException("You are not assigned to this course");
            }
        }
        return enrollmentRepository.findByCourse_IdAndStatusAndDeletedFalse(courseId, EnrollmentStatus.ENROLLED)
                .stream().map(mapper::toEnrollmentResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findByStudent_IdAndStatusAndDeletedFalse(studentId, EnrollmentStatus.ENROLLED)
                .stream().map(mapper::toEnrollmentResponse).toList();
    }
}
