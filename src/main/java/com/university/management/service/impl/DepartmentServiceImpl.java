package com.university.management.service.impl;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.ManagementRequests.DepartmentRequest;
import com.university.management.dto.response.Responses.DepartmentResponse;
import com.university.management.entity.Department;
import com.university.management.entity.Faculty;
import com.university.management.exception.ConflictException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.DepartmentRepository;
import com.university.management.repository.FacultyRepository;
import com.university.management.service.AuditLogService;
import com.university.management.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final FacultyRepository facultyRepository;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByCodeIgnoreCaseAndDeletedFalse(request.getCode().trim())) {
            throw new ConflictException("Department code already exists: " + request.getCode());
        }
        if (departmentRepository.existsByNameIgnoreCaseAndDeletedFalse(request.getName().trim())) {
            throw new ConflictException("Department name already exists: " + request.getName());
        }

        Faculty head = resolveHead(request.getHeadFacultyId());
        Department department = Department.builder()
                .name(request.getName().trim())
                .code(request.getCode().trim().toUpperCase())
                .description(request.getDescription())
                .head(head)
                .active(request.getActive() == null || request.getActive())
                .build();
        department = departmentRepository.save(department);
        auditLogService.log("CREATE_DEPARTMENT", "Department", String.valueOf(department.getId()), department.getCode());
        return mapper.toDepartmentResponse(department);
    }

    @Override
    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = departmentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));

        String code = request.getCode().trim().toUpperCase();
        String name = request.getName().trim();
        if (!department.getCode().equalsIgnoreCase(code) && departmentRepository.existsByCodeIgnoreCaseAndDeletedFalse(code)) {
            throw new ConflictException("Department code already exists: " + code);
        }
        if (!department.getName().equalsIgnoreCase(name) && departmentRepository.existsByNameIgnoreCaseAndDeletedFalse(name)) {
            throw new ConflictException("Department name already exists: " + name);
        }

        department.setName(name);
        department.setCode(code);
        department.setDescription(request.getDescription());
        department.setHead(resolveHead(request.getHeadFacultyId()));
        if (request.getActive() != null) {
            department.setActive(request.getActive());
        }
        department = departmentRepository.save(department);
        auditLogService.log("UPDATE_DEPARTMENT", "Department", String.valueOf(id), department.getCode());
        return mapper.toDepartmentResponse(department);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getById(Long id) {
        Department department = departmentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
        return mapper.toDepartmentResponse(department);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DepartmentResponse> search(String search, Pageable pageable) {
        String query = (search == null || search.isBlank()) ? null : search.trim();
        return PageResponse.from(departmentRepository.searchDepartments(query, pageable).map(mapper::toDepartmentResponse));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Department department = departmentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
        department.setDeleted(true);
        department.setActive(false);
        departmentRepository.save(department);
        auditLogService.log("DELETE_DEPARTMENT", "Department", String.valueOf(id), department.getCode());
    }

    private Faculty resolveHead(Long headFacultyId) {
        if (headFacultyId == null) return null;
        return facultyRepository.findByIdAndDeletedFalse(headFacultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty head not found: " + headFacultyId));
    }
}
