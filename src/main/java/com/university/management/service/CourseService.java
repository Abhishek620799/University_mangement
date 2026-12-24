package com.university.management.service;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.ManagementRequests.AssignFacultyCourseRequest;
import com.university.management.dto.request.ManagementRequests.CourseRequest;
import com.university.management.dto.response.Responses.CourseResponse;
import com.university.management.dto.response.Responses.FacultyCourseResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CourseService {
    CourseResponse create(CourseRequest request);
    CourseResponse update(Long id, CourseRequest request);
    CourseResponse getById(Long id);
    PageResponse<CourseResponse> search(Long departmentId, Long semesterId, boolean activeOnly, String search, Pageable pageable);
    void delete(Long id);
    FacultyCourseResponse assignFaculty(AssignFacultyCourseRequest request);
    List<FacultyCourseResponse> getCourseFaculty(Long courseId);
}
