package com.university.management.service;

import com.university.management.dto.request.AcademicRequests.UpsertMarksRequest;
import com.university.management.dto.response.Responses.MarksHistoryResponse;
import com.university.management.dto.response.Responses.MarksResponse;
import com.university.management.dto.response.Responses.SemesterResultResponse;

import java.util.List;

public interface MarksService {
    MarksResponse upsertMarks(UpsertMarksRequest request);
    List<MarksResponse> getByCourse(Long courseId);
    List<MarksResponse> getMyMarks();
    List<MarksHistoryResponse> getMarksHistory(Long marksId);
    SemesterResultResponse getStudentSemesterResult(Long studentId, Long semesterId, boolean selfRequest);
    byte[] generateMyReportCardPdf(Long semesterId);
}
