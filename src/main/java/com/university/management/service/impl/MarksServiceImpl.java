package com.university.management.service.impl;

import com.university.management.dto.request.AcademicRequests.UpsertMarksRequest;
import com.university.management.dto.response.Responses.MarksHistoryResponse;
import com.university.management.dto.response.Responses.MarksResponse;
import com.university.management.dto.response.Responses.SemesterResultResponse;
import com.university.management.entity.*;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.enums.ResultStatus;
import com.university.management.enums.RoleType;
import com.university.management.exception.BadRequestException;
import com.university.management.exception.ForbiddenOperationException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.*;
import com.university.management.security.CustomUserDetails;
import com.university.management.service.AuditLogService;
import com.university.management.service.MarksService;
import com.university.management.util.GradeCalculator;
import com.university.management.util.PdfReportUtil;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MarksServiceImpl implements MarksService {

    private final MarksRepository marksRepository;
    private final MarksHistoryRepository marksHistoryRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final SemesterRepository semesterRepository;
    private final FacultyRepository facultyRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UniversitySettingRepository settingRepository;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;
    private final PdfReportUtil pdfReportUtil;

    @Override
    @Transactional
    public MarksResponse upsertMarks(UpsertMarksRequest request) {
        Faculty faculty = verifyFacultyAssignment(request.getCourseId());
        Student student = studentRepository.findByIdAndDeletedFalse(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + request.getStudentId()));
        Course course = courseRepository.findByIdAndDeletedFalse(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.getCourseId()));

        if (!enrollmentRepository.existsByStudent_IdAndCourse_IdAndStatusAndDeletedFalse(
                student.getId(), course.getId(), EnrollmentStatus.ENROLLED)) {
            throw new BadRequestException("Student is not enrolled in course: " + course.getCode());
        }

        BigDecimal total = request.getInternalMarks()
                .add(request.getAssignmentMarks())
                .add(request.getMidSemesterMarks())
                .add(request.getFinalExamMarks());
        if (total.compareTo(request.getMaxTotalMarks()) > 0) {
            throw new BadRequestException("Total marks (" + total + ") cannot exceed max marks (" + request.getMaxTotalMarks() + ")");
        }

        double passingPct = getPassingPercentage();
        BigDecimal percentage = GradeCalculator.calculatePercentage(total, request.getMaxTotalMarks());
        String grade = GradeCalculator.calculateGrade(percentage);
        ResultStatus status = GradeCalculator.calculateStatus(percentage, passingPct);

        Semester semester = request.getSemesterId() != null
                ? semesterRepository.findByIdAndDeletedFalse(request.getSemesterId())
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found: " + request.getSemesterId()))
                : course.getSemester();

        Marks existing = marksRepository.findByStudent_IdAndCourse_Id(student.getId(), course.getId()).orElse(null);
        boolean isUpdate = existing != null;

        MarksHistory history = null;
        if (isUpdate) {
            history = MarksHistory.builder()
                    .marks(existing)
                    .previousInternal(existing.getInternalMarks())
                    .previousAssignment(existing.getAssignmentMarks())
                    .previousMidSem(existing.getMidSemesterMarks())
                    .previousFinal(existing.getFinalExamMarks())
                    .previousTotal(existing.getTotalMarks())
                    .newInternal(request.getInternalMarks())
                    .newAssignment(request.getAssignmentMarks())
                    .newMidSem(request.getMidSemesterMarks())
                    .newFinal(request.getFinalExamMarks())
                    .newTotal(total)
                    .changedByEmail(SecurityUtils.getCurrentUserEmail())
                    .reason(request.getReason())
                    .changedAt(Instant.now())
                    .build();
        }

        Marks marks = existing != null ? existing : Marks.builder().student(student).course(course).build();
        marks.setSemester(semester);
        marks.setInternalMarks(request.getInternalMarks());
        marks.setAssignmentMarks(request.getAssignmentMarks());
        marks.setMidSemesterMarks(request.getMidSemesterMarks());
        marks.setFinalExamMarks(request.getFinalExamMarks());
        marks.setMaxTotalMarks(request.getMaxTotalMarks());
        marks.setTotalMarks(total);
        marks.setPercentage(percentage);
        marks.setGrade(grade);
        marks.setResultStatus(status);
        marks.setUpdatedByFaculty(faculty);
        marks.setDeleted(false);
        marks = marksRepository.save(marks);

        if (history != null) {
            marksHistoryRepository.save(history);
        }

        auditLogService.log(isUpdate ? "UPDATE_MARKS" : "CREATE_MARKS", "Marks", String.valueOf(marks.getId()),
                student.getEnrollmentNumber() + " | " + course.getCode() + " | Total: " + total);
        return mapper.toMarksResponse(marks);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarksResponse> getByCourse(Long courseId) {
        verifyFacultyAssignment(courseId);
        return marksRepository.findByCourse_IdAndDeletedFalse(courseId).stream()
                .map(mapper::toMarksResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarksResponse> getMyMarks() {
        Student student = studentRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return marksRepository.findByStudent_IdAndDeletedFalse(student.getId()).stream()
                .map(mapper::toMarksResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MarksHistoryResponse> getMarksHistory(Long marksId) {
        return marksHistoryRepository.findByMarks_IdOrderByChangedAtDesc(marksId).stream()
                .map(mapper::toMarksHistoryResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SemesterResultResponse getStudentSemesterResult(Long studentId, Long semesterId, boolean selfRequest) {
        Student student;
        if (selfRequest) {
            student = studentRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        } else {
            student = studentRepository.findByIdAndDeletedFalse(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
        }

        List<Marks> list = (semesterId != null)
                ? marksRepository.findByStudent_IdAndSemester_IdAndDeletedFalse(student.getId(), semesterId)
                : marksRepository.findByStudent_IdAndDeletedFalse(student.getId());

        String semesterName = null;
        if (semesterId != null) {
            semesterName = semesterRepository.findByIdAndDeletedFalse(semesterId)
                    .map(Semester::getName).orElse(null);
        }

        BigDecimal totalSum = list.stream().map(Marks::getTotalMarks).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal maxSum = list.stream().map(Marks::getMaxTotalMarks).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal overallPct = maxSum.compareTo(BigDecimal.ZERO) > 0
                ? totalSum.multiply(new BigDecimal("100")).divide(maxSum, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        boolean anyFail = list.stream().anyMatch(m -> m.getResultStatus() == ResultStatus.FAIL);
        ResultStatus overallStatus = (!list.isEmpty() && !anyFail && overallPct.doubleValue() >= getPassingPercentage())
                ? ResultStatus.PASS : ResultStatus.FAIL;

        return SemesterResultResponse.builder()
                .studentId(student.getId())
                .studentName(student.getUser().getFullName())
                .enrollmentNumber(student.getEnrollmentNumber())
                .semesterId(semesterId)
                .semesterName(semesterName)
                .courses(list.stream().map(mapper::toMarksResponse).toList())
                .overallPercentage(overallPct)
                .overallGrade(GradeCalculator.calculateGrade(overallPct))
                .overallStatus(overallStatus)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateMyReportCardPdf(Long semesterId) {
        SemesterResultResponse result = getStudentSemesterResult(null, semesterId, true);
        String universityName = settingRepository.findBySettingKey("university.name")
                .map(UniversitySetting::getSettingValue)
                .orElse("University Management System");
        return pdfReportUtil.generateSemesterReportCard(universityName, result);
    }

    private double getPassingPercentage() {
        return settingRepository.findBySettingKey("university.passing_percentage")
                .map(s -> Double.parseDouble(s.getSettingValue()))
                .orElse(40.0);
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
