package com.university.management.service;

import com.university.management.dto.request.ManagementRequests.AcademicSessionRequest;
import com.university.management.dto.request.ManagementRequests.SemesterRequest;
import com.university.management.dto.response.Responses.AcademicSessionResponse;
import com.university.management.dto.response.Responses.SemesterResponse;

import java.util.List;

public interface AcademicService {
    AcademicSessionResponse createSession(AcademicSessionRequest request);
    List<AcademicSessionResponse> getAllSessions();
    SemesterResponse createSemester(SemesterRequest request);
    List<SemesterResponse> getAllSemesters();
    List<SemesterResponse> getSemestersBySession(Long sessionId);
}
