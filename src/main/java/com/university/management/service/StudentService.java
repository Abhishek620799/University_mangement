package com.university.management.service;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.ManagementRequests.AccountStatusRequest;
import com.university.management.dto.request.ManagementRequests.StudentCreateRequest;
import com.university.management.dto.request.ManagementRequests.StudentUpdateRequest;
import com.university.management.dto.response.Responses.StudentResponse;
import org.springframework.data.domain.Pageable;

public interface StudentService {
    StudentResponse create(StudentCreateRequest request);
    StudentResponse update(Long id, StudentUpdateRequest request);
    StudentResponse getById(Long id);
    StudentResponse getCurrentStudentProfile();
    StudentResponse updateCurrentStudentProfile(StudentUpdateRequest request);
    PageResponse<StudentResponse> search(Long departmentId, Integer semester, String search, Pageable pageable);
    StudentResponse updateStatus(Long id, AccountStatusRequest request);
    void delete(Long id);
}
