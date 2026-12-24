package com.university.management.service.impl;

import com.university.management.dto.request.AcademicRequests.TimetableRequest;
import com.university.management.dto.response.Responses.TimetableResponse;
import com.university.management.entity.Course;
import com.university.management.entity.Faculty;
import com.university.management.entity.Student;
import com.university.management.entity.Timetable;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.exception.BadRequestException;
import com.university.management.exception.ConflictException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.*;
import com.university.management.service.AuditLogService;
import com.university.management.service.TimetableService;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TimetableServiceImpl implements TimetableService {

    private final TimetableRepository timetableRepository;
    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public TimetableResponse create(TimetableRequest request) {
        validateSlot(request, null);
        Course course = courseRepository.findByIdAndDeletedFalse(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.getCourseId()));
        Faculty faculty = facultyRepository.findByIdAndDeletedFalse(request.getFacultyId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + request.getFacultyId()));

        Timetable slot = Timetable.builder()
                .course(course)
                .faculty(faculty)
                .classroom(request.getClassroom().trim())
                .dayOfWeek(request.getDayOfWeek())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .active(request.getActive() == null || request.getActive())
                .build();
        slot = timetableRepository.save(slot);
        auditLogService.log("CREATE_TIMETABLE", "Timetable", String.valueOf(slot.getId()),
                course.getCode() + " | " + slot.getDayOfWeek() + " " + slot.getStartTime() + "-" + slot.getEndTime());
        return mapper.toTimetableResponse(slot);
    }

    @Override
    @Transactional
    public TimetableResponse update(Long id, TimetableRequest request) {
        Timetable slot = timetableRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable slot not found: " + id));
        validateSlot(request, id);

        Course course = courseRepository.findByIdAndDeletedFalse(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.getCourseId()));
        Faculty faculty = facultyRepository.findByIdAndDeletedFalse(request.getFacultyId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + request.getFacultyId()));

        slot.setCourse(course);
        slot.setFaculty(faculty);
        slot.setClassroom(request.getClassroom().trim());
        slot.setDayOfWeek(request.getDayOfWeek());
        slot.setStartTime(request.getStartTime());
        slot.setEndTime(request.getEndTime());
        if (request.getActive() != null) {
            slot.setActive(request.getActive());
        }
        slot = timetableRepository.save(slot);
        auditLogService.log("UPDATE_TIMETABLE", "Timetable", String.valueOf(id), slot.getClassroom());
        return mapper.toTimetableResponse(slot);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Timetable slot = timetableRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable slot not found: " + id));
        slot.setDeleted(true);
        slot.setActive(false);
        timetableRepository.save(slot);
        auditLogService.log("DELETE_TIMETABLE", "Timetable", String.valueOf(id), "Deleted slot");
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimetableResponse> getAll() {
        return timetableRepository.findByActiveTrueAndDeletedFalseOrderByDayOfWeekAscStartTimeAsc().stream()
                .map(mapper::toTimetableResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimetableResponse> getMyStudentTimetable() {
        Student student = studentRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        List<Long> courseIds = enrollmentRepository
                .findByStudent_IdAndStatusAndDeletedFalse(student.getId(), EnrollmentStatus.ENROLLED)
                .stream().map(e -> e.getCourse().getId()).toList();
        if (courseIds.isEmpty()) return List.of();
        return timetableRepository.findByCourse_IdInAndActiveTrueAndDeletedFalseOrderByDayOfWeekAscStartTimeAsc(courseIds)
                .stream().map(mapper::toTimetableResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimetableResponse> getMyFacultyTimetable() {
        Faculty faculty = facultyRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
        return timetableRepository.findByFaculty_IdAndActiveTrueAndDeletedFalseOrderByDayOfWeekAscStartTimeAsc(faculty.getId())
                .stream().map(mapper::toTimetableResponse).toList();
    }

    private void validateSlot(TimetableRequest request, Long excludeId) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BadRequestException("End time must be after start time");
        }
        if (timetableRepository.existsFacultyConflict(
                request.getFacultyId(), request.getDayOfWeek(), request.getStartTime(), request.getEndTime(), excludeId)) {
            throw new ConflictException("Timetable conflict: faculty is already scheduled during this time slot");
        }
        if (timetableRepository.existsClassroomConflict(
                request.getClassroom().trim(), request.getDayOfWeek(), request.getStartTime(), request.getEndTime(), excludeId)) {
            throw new ConflictException("Timetable conflict: classroom " + request.getClassroom() + " is already booked");
        }
    }
}
