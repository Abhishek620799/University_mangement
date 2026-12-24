package com.university.management.service;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.ManagementRequests.AccountStatusRequest;
import com.university.management.dto.request.ManagementRequests.FacultyCreateRequest;
import com.university.management.dto.request.ManagementRequests.FacultyUpdateRequest;
import com.university.management.dto.response.Responses.FacultyCourseResponse;
import com.university.management.dto.response.Responses.FacultyResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FacultyService {
    FacultyResponse create(FacultyCreateRequest request);
    FacultyResponse update(Long id, FacultyUpdateRequest request);
    FacultyResponse getById(Long id);
    FacultyResponse getCurrentFacultyProfile();
    PageResponse<FacultyResponse> search(Long departmentId, String search, Pageable pageable);
    FacultyResponse updateStatus(Long id, AccountStatusRequest request);
    void delete(Long id);
    List<FacultyCourseResponse> getMyAssignedCourses();
}
