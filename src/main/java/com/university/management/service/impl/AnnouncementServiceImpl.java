package com.university.management.service.impl;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.AcademicRequests.AnnouncementRequest;
import com.university.management.dto.response.Responses.AnnouncementResponse;
import com.university.management.entity.Announcement;
import com.university.management.entity.Course;
import com.university.management.entity.Faculty;
import com.university.management.entity.Student;
import com.university.management.entity.User;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.enums.RoleType;
import com.university.management.exception.ForbiddenOperationException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.*;
import com.university.management.security.CustomUserDetails;
import com.university.management.service.AnnouncementService;
import com.university.management.service.AuditLogService;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public AnnouncementResponse publish(AnnouncementRequest request) {
        CustomUserDetails current = SecurityUtils.getCurrentUser();
        User author = userRepository.findByIdAndDeletedFalse(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Author not found"));

        Course course = null;
        if (request.getCourseId() != null) {
            course = courseRepository.findByIdAndDeletedFalse(request.getCourseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.getCourseId()));
            if (current.getRole() == RoleType.FACULTY) {
                Faculty faculty = facultyRepository.findByUser_IdAndDeletedFalse(current.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
                if (!facultyCourseRepository.existsByFaculty_IdAndCourse_IdAndActiveTrueAndDeletedFalse(faculty.getId(), course.getId())) {
                    throw new ForbiddenOperationException("Faculty can only announce for assigned courses");
                }
            }
        }

        Announcement announcement = Announcement.builder()
                .title(request.getTitle().trim())
                .content(request.getContent().trim())
                .author(author)
                .course(course)
                .targetRole(request.getTargetRole())
                .publishedAt(Instant.now())
                .build();
        announcement = announcementRepository.save(announcement);
        auditLogService.log("PUBLISH_ANNOUNCEMENT", "Announcement", String.valueOf(announcement.getId()), announcement.getTitle());
        return mapper.toAnnouncementResponse(announcement);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AnnouncementResponse> getAll(Pageable pageable) {
        return PageResponse.from(announcementRepository.findByDeletedFalseOrderByPublishedAtDesc(pageable)
                .map(mapper::toAnnouncementResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getVisibleForCurrentUser() {
        CustomUserDetails current = SecurityUtils.getCurrentUser();
        if (current.getRole() == RoleType.ADMIN || current.getRole() == RoleType.SUPER_ADMIN) {
            return announcementRepository.findByDeletedFalseOrderByPublishedAtDesc(Pageable.ofSize(50))
                    .map(mapper::toAnnouncementResponse).getContent();
        }
        List<Long> courseIds = List.of(-1L);
        if (current.getRole() == RoleType.STUDENT) {
            Student student = studentRepository.findByUser_IdAndDeletedFalse(current.getId()).orElse(null);
            if (student != null) {
                List<Long> ids = enrollmentRepository
                        .findByStudent_IdAndStatusAndDeletedFalse(student.getId(), EnrollmentStatus.ENROLLED)
                        .stream().map(e -> e.getCourse().getId()).toList();
                if (!ids.isEmpty()) courseIds = ids;
            }
        } else if (current.getRole() == RoleType.FACULTY) {
            Faculty faculty = facultyRepository.findByUser_IdAndDeletedFalse(current.getId()).orElse(null);
            if (faculty != null) {
                List<Long> ids = facultyCourseRepository.findByFaculty_IdAndActiveTrueAndDeletedFalse(faculty.getId())
                        .stream().map(fc -> fc.getCourse().getId()).toList();
                if (!ids.isEmpty()) courseIds = ids;
            }
        }
        return announcementRepository.findVisibleForUser(current.getRole(), courseIds).stream()
                .map(mapper::toAnnouncementResponse).toList();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Announcement announcement = announcementRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found: " + id));
        announcement.setDeleted(true);
        announcementRepository.save(announcement);
        auditLogService.log("DELETE_ANNOUNCEMENT", "Announcement", String.valueOf(id), announcement.getTitle());
    }
}
