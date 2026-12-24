package com.university.management.service.impl;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.ManagementRequests.AccountStatusRequest;
import com.university.management.dto.request.ManagementRequests.FacultyCreateRequest;
import com.university.management.dto.request.ManagementRequests.FacultyUpdateRequest;
import com.university.management.dto.response.Responses.FacultyCourseResponse;
import com.university.management.dto.response.Responses.FacultyResponse;
import com.university.management.entity.Department;
import com.university.management.entity.Faculty;
import com.university.management.entity.Role;
import com.university.management.entity.User;
import com.university.management.enums.AccountStatus;
import com.university.management.enums.RoleType;
import com.university.management.exception.ConflictException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.*;
import com.university.management.service.AuditLogService;
import com.university.management.service.FacultyService;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FacultyServiceImpl implements FacultyService {

    private final FacultyRepository facultyRepository;
    private final FacultyCourseRepository facultyCourseRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public FacultyResponse create(FacultyCreateRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already registered: " + email);
        }
        String employeeCode = (request.getEmployeeCode() == null || request.getEmployeeCode().isBlank())
                ? "FAC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()
                : request.getEmployeeCode().trim().toUpperCase();
        if (facultyRepository.existsByEmployeeCodeIgnoreCase(employeeCode)) {
            throw new ConflictException("Employee code already exists: " + employeeCode);
        }

        Role facultyRole = roleRepository.findByName(RoleType.FACULTY)
                .orElseThrow(() -> new ResourceNotFoundException("FACULTY role not configured"));
        Department department = resolveDepartment(request.getDepartmentId());

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(facultyRole)
                .status(AccountStatus.ACTIVE)
                .build();
        user = userRepository.save(user);

        Faculty faculty = Faculty.builder()
                .user(user)
                .employeeCode(employeeCode)
                .department(department)
                .qualification(request.getQualification())
                .experienceYears(request.getExperienceYears() != null ? request.getExperienceYears() : 0)
                .designation(request.getDesignation())
                .joiningDate(request.getJoiningDate() != null ? request.getJoiningDate() : LocalDate.now())
                .build();
        faculty = facultyRepository.save(faculty);
        auditLogService.log("CREATE_FACULTY", "Faculty", String.valueOf(faculty.getId()), employeeCode);
        return mapper.toFacultyResponse(faculty);
    }

    @Override
    @Transactional
    public FacultyResponse update(Long id, FacultyUpdateRequest request) {
        Faculty faculty = facultyRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + id));
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            faculty.getUser().setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) {
            faculty.getUser().setPhone(request.getPhone());
        }
        if (request.getDepartmentId() != null) {
            faculty.setDepartment(resolveDepartment(request.getDepartmentId()));
        }
        if (request.getQualification() != null) {
            faculty.setQualification(request.getQualification());
        }
        if (request.getExperienceYears() != null) {
            faculty.setExperienceYears(request.getExperienceYears());
        }
        if (request.getDesignation() != null) {
            faculty.setDesignation(request.getDesignation());
        }
        if (request.getJoiningDate() != null) {
            faculty.setJoiningDate(request.getJoiningDate());
        }
        userRepository.save(faculty.getUser());
        faculty = facultyRepository.save(faculty);
        auditLogService.log("UPDATE_FACULTY", "Faculty", String.valueOf(id), faculty.getEmployeeCode());
        return mapper.toFacultyResponse(faculty);
    }

    @Override
    @Transactional(readOnly = true)
    public FacultyResponse getById(Long id) {
        Faculty faculty = facultyRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + id));
        return mapper.toFacultyResponse(faculty);
    }

    @Override
    @Transactional(readOnly = true)
    public FacultyResponse getCurrentFacultyProfile() {
        Long userId = SecurityUtils.getCurrentUser().getId();
        Faculty faculty = facultyRepository.findByUser_IdAndDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
        return mapper.toFacultyResponse(faculty);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FacultyResponse> search(Long departmentId, String search, Pageable pageable) {
        String query = (search == null || search.isBlank()) ? null : search.trim();
        return PageResponse.from(facultyRepository.searchFaculty(departmentId, query, pageable)
                .map(mapper::toFacultyResponse));
    }

    @Override
    @Transactional
    public FacultyResponse updateStatus(Long id, AccountStatusRequest request) {
        Faculty faculty = facultyRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + id));
        faculty.getUser().setStatus(request.getStatus());
        userRepository.save(faculty.getUser());
        auditLogService.log("UPDATE_FACULTY_STATUS", "Faculty", String.valueOf(id), "Status -> " + request.getStatus());
        return mapper.toFacultyResponse(faculty);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Faculty faculty = facultyRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found: " + id));
        faculty.setDeleted(true);
        faculty.getUser().setDeleted(true);
        faculty.getUser().setStatus(AccountStatus.INACTIVE);
        userRepository.save(faculty.getUser());
        facultyRepository.save(faculty);
        auditLogService.log("DELETE_FACULTY", "Faculty", String.valueOf(id), faculty.getEmployeeCode());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacultyCourseResponse> getMyAssignedCourses() {
        Long userId = SecurityUtils.getCurrentUser().getId();
        Faculty faculty = facultyRepository.findByUser_IdAndDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found"));
        return facultyCourseRepository.findByFaculty_IdAndActiveTrueAndDeletedFalse(faculty.getId()).stream()
                .map(mapper::toFacultyCourseResponse).toList();
    }

    private Department resolveDepartment(Long departmentId) {
        if (departmentId == null) return null;
        return departmentRepository.findByIdAndDeletedFalse(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + departmentId));
    }
}
