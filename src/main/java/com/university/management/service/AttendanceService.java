package com.university.management.service;

import com.university.management.dto.request.AcademicRequests.MarkAttendanceRequest;
import com.university.management.dto.request.AcademicRequests.UpdateAttendanceRequest;
import com.university.management.dto.response.Responses.AttendanceResponse;
import com.university.management.dto.response.Responses.AttendanceSummaryResponse;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    AttendanceResponse markAttendance(MarkAttendanceRequest request);
    AttendanceResponse updateAttendance(Long id, UpdateAttendanceRequest request);
    List<AttendanceResponse> getByCourse(Long courseId, LocalDate date);
    List<AttendanceResponse> getMyAttendance(Long courseId);
    List<AttendanceSummaryResponse> getMyAttendanceSummary();
    AttendanceSummaryResponse getStudentCourseSummary(Long studentId, Long courseId);
}
