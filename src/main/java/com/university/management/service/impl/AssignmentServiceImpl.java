package com.university.management.service.impl;

import com.university.management.dto.request.AcademicRequests.CreateAssignmentRequest;
import com.university.management.dto.request.AcademicRequests.EvaluateSubmissionRequest;
import com.university.management.dto.request.AcademicRequests.SubmitAssignmentRequest;
import com.university.management.dto.response.Responses.AssignmentResponse;
import com.university.management.dto.response.Responses.SubmissionResponse;
import com.university.management.entity.*;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.enums.RoleType;
import com.university.management.enums.SubmissionStatus;
import com.university.management.exception.BadRequestException;
import com.university.management.exception.ConflictException;
import com.university.management.exception.ForbiddenOperationException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.*;
import com.university.management.security.CustomUserDetails;
import com.university.management.service.AssignmentService;
import com.university.management.service.AuditLogService;
import com.university.management.util.FileStorageUtil;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final FileStorageUtil fileStorageUtil;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public AssignmentResponse createAssignment(CreateAssignmentRequest request, MultipartFile file) {
        Faculty faculty = facultyRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
        Course course = courseRepository.findByIdAndDeletedFalse(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + request.getCourseId()));
        if (!facultyCourseRepository.existsByFaculty_IdAndCourse_IdAndActiveTrueAndDeletedFalse(faculty.getId(), course.getId())) {
            throw new ForbiddenOperationException("You are not assigned to this course");
        }

        String attachmentPath = fileStorageUtil.storeFile(file, "assignments");
        Assignment assignment = Assignment.builder()
                .course(course)
                .faculty(faculty)
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .deadline(request.getDeadline())
                .maxMarks(request.getMaxMarks())
                .attachmentPath(attachmentPath)
                .build();
        assignment = assignmentRepository.save(assignment);
        auditLogService.log("CREATE_ASSIGNMENT", "Assignment", String.valueOf(assignment.getId()), assignment.getTitle());
        return mapper.toAssignmentResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getMyFacultyAssignments() {
        Faculty faculty = facultyRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
        return assignmentRepository.findByFaculty_IdAndDeletedFalseOrderByCreatedAtDesc(faculty.getId()).stream()
                .map(mapper::toAssignmentResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAssignmentsForCourse(Long courseId) {
        return assignmentRepository.findByCourse_IdAndDeletedFalseOrderByDeadlineAsc(courseId).stream()
                .map(mapper::toAssignmentResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> getMyStudentAssignments() {
        Student student = studentRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        List<Long> courseIds = enrollmentRepository
                .findByStudent_IdAndStatusAndDeletedFalse(student.getId(), EnrollmentStatus.ENROLLED)
                .stream().map(e -> e.getCourse().getId()).toList();
        if (courseIds.isEmpty()) return List.of();
        return assignmentRepository.findByCourse_IdInAndDeletedFalseOrderByDeadlineAsc(courseIds).stream()
                .map(mapper::toAssignmentResponse).toList();
    }

    @Override
    @Transactional
    public SubmissionResponse submitAssignment(SubmitAssignmentRequest request, MultipartFile file) {
        Student student = studentRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        Assignment assignment = assignmentRepository.findByIdAndDeletedFalse(request.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + request.getAssignmentId()));

        if (!enrollmentRepository.existsByStudent_IdAndCourse_IdAndStatusAndDeletedFalse(
                student.getId(), assignment.getCourse().getId(), EnrollmentStatus.ENROLLED)) {
            throw new ForbiddenOperationException("You are not enrolled in this assignment's course");
        }
        if (submissionRepository.findByAssignment_IdAndStudent_IdAndDeletedFalse(
                assignment.getId(), student.getId()).isPresent()) {
            throw new ConflictException("You have already submitted this assignment");
        }

        String filePath = fileStorageUtil.storeFile(file, "submissions");
        Instant now = Instant.now();
        SubmissionStatus status = now.isAfter(assignment.getDeadline()) ? SubmissionStatus.LATE : SubmissionStatus.SUBMITTED;

        Submission submission = Submission.builder()
                .assignment(assignment)
                .student(student)
                .contentText(request.getContentText())
                .filePath(filePath)
                .submittedAt(now)
                .status(status)
                .build();
        submission = submissionRepository.save(submission);
        auditLogService.log("SUBMIT_ASSIGNMENT", "Submission", String.valueOf(submission.getId()),
                "Assignment " + assignment.getId() + " by " + student.getEnrollmentNumber());
        return mapper.toSubmissionResponse(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionResponse> getMySubmissions() {
        Student student = studentRepository.findByUser_IdAndDeletedFalse(SecurityUtils.getCurrentUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return submissionRepository.findByStudent_IdAndDeletedFalseOrderBySubmittedAtDesc(student.getId()).stream()
                .map(mapper::toSubmissionResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionResponse> getSubmissionsForAssignment(Long assignmentId) {
        Assignment assignment = assignmentRepository.findByIdAndDeletedFalse(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + assignmentId));
        verifyFacultyCanManageCourse(assignment.getCourse().getId());
        return submissionRepository.findByAssignment_IdAndDeletedFalseOrderBySubmittedAtDesc(assignmentId).stream()
                .map(mapper::toSubmissionResponse).toList();
    }

    @Override
    @Transactional
    public SubmissionResponse evaluateSubmission(Long submissionId, EvaluateSubmissionRequest request) {
        Submission submission = submissionRepository.findByIdAndDeletedFalse(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found: " + submissionId));
        verifyFacultyCanManageCourse(submission.getAssignment().getCourse().getId());

        if (request.getMarksObtained().compareTo(submission.getAssignment().getMaxMarks()) > 0) {
            throw new BadRequestException("Marks obtained cannot exceed assignment max marks: "
                    + submission.getAssignment().getMaxMarks());
        }

        submission.setMarksObtained(request.getMarksObtained());
        submission.setFeedback(request.getFeedback());
        submission.setStatus(SubmissionStatus.EVALUATED);
        submission.setEvaluatedAt(Instant.now());
        submission = submissionRepository.save(submission);
        auditLogService.log("EVALUATE_SUBMISSION", "Submission", String.valueOf(submissionId),
                "Marks: " + request.getMarksObtained());
        return mapper.toSubmissionResponse(submission);
    }

    private void verifyFacultyCanManageCourse(Long courseId) {
        CustomUserDetails current = SecurityUtils.getCurrentUser();
        if (current.getRole() == RoleType.FACULTY) {
            Faculty faculty = facultyRepository.findByUser_IdAndDeletedFalse(current.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
            if (!facultyCourseRepository.existsByFaculty_IdAndCourse_IdAndActiveTrueAndDeletedFalse(faculty.getId(), courseId)) {
                throw new ForbiddenOperationException("You are not assigned to this course");
            }
        }
    }
}
