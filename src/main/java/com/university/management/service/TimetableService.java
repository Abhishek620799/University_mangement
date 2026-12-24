package com.university.management.service;

import com.university.management.dto.request.AcademicRequests.TimetableRequest;
import com.university.management.dto.response.Responses.TimetableResponse;

import java.util.List;

public interface TimetableService {
    TimetableResponse create(TimetableRequest request);
    TimetableResponse update(Long id, TimetableRequest request);
    void delete(Long id);
    List<TimetableResponse> getAll();
    List<TimetableResponse> getMyStudentTimetable();
    List<TimetableResponse> getMyFacultyTimetable();
}
