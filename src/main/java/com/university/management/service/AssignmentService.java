package com.university.management.service;

import com.university.management.dto.request.AcademicRequests.CreateAssignmentRequest;
import com.university.management.dto.request.AcademicRequests.EvaluateSubmissionRequest;
import com.university.management.dto.request.AcademicRequests.SubmitAssignmentRequest;
import com.university.management.dto.response.Responses.AssignmentResponse;
import com.university.management.dto.response.Responses.SubmissionResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AssignmentService {
    AssignmentResponse createAssignment(CreateAssignmentRequest request, MultipartFile file);
    List<AssignmentResponse> getMyFacultyAssignments();
    List<AssignmentResponse> getAssignmentsForCourse(Long courseId);
    List<AssignmentResponse> getMyStudentAssignments();
    SubmissionResponse submitAssignment(SubmitAssignmentRequest request, MultipartFile file);
    List<SubmissionResponse> getMySubmissions();
    List<SubmissionResponse> getSubmissionsForAssignment(Long assignmentId);
    SubmissionResponse evaluateSubmission(Long submissionId, EvaluateSubmissionRequest request);
}
