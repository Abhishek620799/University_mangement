package com.university.management.controller;

import com.university.management.dto.common.ApiResponse;
import com.university.management.dto.common.PageResponse;
import com.university.management.dto.response.Responses.CourseResponse;
import com.university.management.dto.response.Responses.DepartmentResponse;
import com.university.management.service.CourseService;
import com.university.management.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
@Tag(name = "Public Catalog", description = "Browse active departments and courses")
public class PublicController {

    private final DepartmentService departmentService;
    private final CourseService courseService;

    @GetMapping("/departments")
    @Operation(summary = "List departments")
    public ResponseEntity<ApiResponse<PageResponse<DepartmentResponse>>> getDepartments(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(departmentService.search(search, pageable)));
    }

    @GetMapping("/courses")
    @Operation(summary = "List active courses")
    public ResponseEntity<ApiResponse<PageResponse<CourseResponse>>> getCourses(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(courseService.search(departmentId, semesterId, true, search, pageable)));
    }
}
