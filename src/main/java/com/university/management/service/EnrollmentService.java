package com.university.management.service;

import com.university.management.dto.request.ManagementRequests.EnrollmentRequest;
import com.university.management.dto.response.Responses.EnrollmentResponse;

import java.util.List;

public interface EnrollmentService {
    EnrollmentResponse enrollStudent(EnrollmentRequest request, boolean selfEnroll);
    void dropEnrollment(Long enrollmentId, boolean selfDrop);
    List<EnrollmentResponse> getMyEnrollments();
    List<EnrollmentResponse> getEnrollmentsByCourseForFaculty(Long courseId);
    List<EnrollmentResponse> getEnrollmentsByStudent(Long studentId);
}
