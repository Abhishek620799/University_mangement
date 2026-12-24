package com.university.management.service;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.ManagementRequests.DepartmentRequest;
import com.university.management.dto.response.Responses.DepartmentResponse;
import org.springframework.data.domain.Pageable;

public interface DepartmentService {
    DepartmentResponse create(DepartmentRequest request);
    DepartmentResponse update(Long id, DepartmentRequest request);
    DepartmentResponse getById(Long id);
    PageResponse<DepartmentResponse> search(String search, Pageable pageable);
    void delete(Long id);
}
