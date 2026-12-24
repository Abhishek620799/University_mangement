package com.university.management.service.impl;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.ManagementRequests.AssignFacultyCourseRequest;
import com.university.management.dto.request.ManagementRequests.CourseRequest;
import com.university.management.dto.response.Responses.CourseResponse;
import com.university.management.dto.response.Responses.FacultyCourseResponse;
import com.university.management.entity.*;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.exception.ConflictException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.*;
import com.university.management.service.AuditLogService;
import com.university.management.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final DepartmentRepository departmentRepository;
    private final SemesterRepository semesterRepository;
    private final FacultyRepository facultyRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public CourseResponse create(CourseRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (courseRepository.existsByCodeIgnoreCaseAndDeletedFalse(code)) {
            throw new ConflictException("Course code already exists: " + code);
        }
        Department department = departmentRepository.findByIdAndDeletedFalse(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + request.getDepartmentId()));
        Semester semester = resolveSemester(request.getSemesterId());

        Course course = Course.builder()
                .code(code)
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .credits(request.getCredits())
                .capacity(request.getCapacity())
                .department(department)
                .semester(semester)
                .active(request.getActive() == null || request.getActive())
                .build();
        course = courseRepository.save(course);
        auditLogService.log("CREATE_COURSE", "Course", String.valueOf(course.getId()), code);
        return enrich(course);
    }

    @Override
    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = courseRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
        String code = request.getCode().trim().toUpperCase();
        if (!course.getCode().equalsIgnoreCase(code) && courseRepository.existsByCodeIgnoreCaseAndDeletedFalse(code)) {
            throw new ConflictException("Course code already exists: " + code);
        }
        Department department = departmentRepository.findByIdAndDeletedFalse(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + request.getDepartmentId()));

        course.setCode(code);
        course.setTitle(request.getTitle().trim());
        course.setDescription(request.getDescription());
        course.setCredits(request.getCredits());
        course.setCapacity(request.getCapacity());
        course.setDepartment(department);
        course.setSemester(resolveSemester(request.getSemesterId()));
        if (request.getActive() != null) {
            course.setActive(request.getActive());
        }
        course = courseRepository.save(course);
        auditLogService.log("UPDATE_COURSE", "Course", String.valueOf(id), code);
        return enrich(course);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getById(Long id) {
        Course course = courseRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
        return enrich(course);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CourseResponse> search(Long departmentId, Long semesterId, boolean activeOnly,
                                               String search, Pageable pageable) {
        String query = (search == null || search.isBlank()) ? null : search.trim();
        Page<CourseResponse> page = courseRepository.searchCourses(departmentId, semesterId, activeOnly, query, pageable)
                .map(this::enrich);
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Course course = courseRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
        course.setDeleted(true);
        course.setActive(false);
        courseRepository.save(course);
        auditLogService.log("DELETE_COURSE", "Course", String.valueOf(id), course.getCode());
    }

    @Override
    @Transactional
    public FacultyCourseResponse assignFaculty(AssignFacultyCourseRequest request) {
        Faculty faculty = facultyRepository.findByIdAndDeletedFalse(request.getFacultyId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + request.getFacultyId()));
        Course course = courseRepository.findByIdAndDeletedFalse(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.getCourseId()));

        FacultyCourse fc = facultyCourseRepository.findByFaculty_IdAndCourse_Id(faculty.getId(), course.getId())
                .map(existing -> {
                    if (existing.isActive() && !existing.isDeleted()) {
                        throw new ConflictException("Faculty is already assigned to this course");
                    }
                    existing.setActive(true);
                    existing.setDeleted(false);
                    existing.setAssignedDate(LocalDate.now());
                    return existing;
                })
                .orElseGet(() -> FacultyCourse.builder()
                        .faculty(faculty)
                        .course(course)
                        .assignedDate(LocalDate.now())
                        .active(true)
                        .build());

        fc = facultyCourseRepository.save(fc);
        auditLogService.log("ASSIGN_FACULTY_COURSE", "FacultyCourse", String.valueOf(fc.getId()),
                "Faculty " + faculty.getEmployeeCode() + " -> Course " + course.getCode());
        return mapper.toFacultyCourseResponse(fc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacultyCourseResponse> getCourseFaculty(Long courseId) {
        return facultyCourseRepository.findByCourse_IdAndActiveTrueAndDeletedFalse(courseId).stream()
                .map(mapper::toFacultyCourseResponse).toList();
    }

    private CourseResponse enrich(Course course) {
        CourseResponse dto = mapper.toCourseResponse(course);
        dto.setEnrolledCount(enrollmentRepository.countByCourse_IdAndStatusAndDeletedFalse(
                course.getId(), EnrollmentStatus.ENROLLED));
        return dto;
    }

    private Semester resolveSemester(Long semesterId) {
        if (semesterId == null) return null;
        return semesterRepository.findByIdAndDeletedFalse(semesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found: " + semesterId));
    }
}
