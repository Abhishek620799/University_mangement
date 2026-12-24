package com.university.management.service.impl;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.ManagementRequests.AccountStatusRequest;
import com.university.management.dto.request.ManagementRequests.StudentCreateRequest;
import com.university.management.dto.request.ManagementRequests.StudentUpdateRequest;
import com.university.management.dto.response.Responses.StudentResponse;
import com.university.management.entity.Department;
import com.university.management.entity.Role;
import com.university.management.entity.Student;
import com.university.management.entity.User;
import com.university.management.enums.AccountStatus;
import com.university.management.enums.RoleType;
import com.university.management.exception.ConflictException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.DepartmentRepository;
import com.university.management.repository.RoleRepository;
import com.university.management.repository.StudentRepository;
import com.university.management.repository.UserRepository;
import com.university.management.service.AuditLogService;
import com.university.management.service.StudentService;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public StudentResponse create(StudentCreateRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already registered: " + email);
        }
        String enrollmentNo = (request.getEnrollmentNumber() == null || request.getEnrollmentNumber().isBlank())
                ? "STU" + request.getAdmissionYear() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()
                : request.getEnrollmentNumber().trim().toUpperCase();
        if (studentRepository.existsByEnrollmentNumberIgnoreCase(enrollmentNo)) {
            throw new ConflictException("Enrollment number already exists: " + enrollmentNo);
        }

        Role studentRole = roleRepository.findByName(RoleType.STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException("STUDENT role not configured"));
        Department department = resolveDepartment(request.getDepartmentId());

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(studentRole)
                .status(AccountStatus.ACTIVE)
                .build();
        user = userRepository.save(user);

        Student student = Student.builder()
                .user(user)
                .enrollmentNumber(enrollmentNo)
                .department(department)
                .address(request.getAddress())
                .dateOfBirth(request.getDateOfBirth())
                .admissionYear(request.getAdmissionYear())
                .currentSemester(request.getCurrentSemester() != null ? request.getCurrentSemester() : 1)
                .build();
        student = studentRepository.save(student);
        auditLogService.log("CREATE_STUDENT", "Student", String.valueOf(student.getId()), enrollmentNo);
        return mapper.toStudentResponse(student);
    }

    @Override
    @Transactional
    public StudentResponse update(Long id, StudentUpdateRequest request) {
        Student student = studentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        applyUpdates(student, request, true);
        student = studentRepository.save(student);
        auditLogService.log("UPDATE_STUDENT", "Student", String.valueOf(id), student.getEnrollmentNumber());
        return mapper.toStudentResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getById(Long id) {
        Student student = studentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        return mapper.toStudentResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getCurrentStudentProfile() {
        Long userId = SecurityUtils.getCurrentUser().getId();
        Student student = studentRepository.findByUser_IdAndDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return mapper.toStudentResponse(student);
    }

    @Override
    @Transactional
    public StudentResponse updateCurrentStudentProfile(StudentUpdateRequest request) {
        Long userId = SecurityUtils.getCurrentUser().getId();
        Student student = studentRepository.findByUser_IdAndDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        // Students may update personal fields only, not department or semester
        applyUpdates(student, request, false);
        student = studentRepository.save(student);
        return mapper.toStudentResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> search(Long departmentId, Integer semester, String search, Pageable pageable) {
        String query = (search == null || search.isBlank()) ? null : search.trim();
        return PageResponse.from(studentRepository.searchStudents(departmentId, semester, query, pageable)
                .map(mapper::toStudentResponse));
    }

    @Override
    @Transactional
    public StudentResponse updateStatus(Long id, AccountStatusRequest request) {
        Student student = studentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        student.getUser().setStatus(request.getStatus());
        userRepository.save(student.getUser());
        auditLogService.log("UPDATE_STUDENT_STATUS", "Student", String.valueOf(id), "Status -> " + request.getStatus());
        return mapper.toStudentResponse(student);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Student student = studentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        student.setDeleted(true);
        student.getUser().setDeleted(true);
        student.getUser().setStatus(AccountStatus.INACTIVE);
        userRepository.save(student.getUser());
        studentRepository.save(student);
        auditLogService.log("DELETE_STUDENT", "Student", String.valueOf(id), student.getEnrollmentNumber());
    }

    private void applyUpdates(Student student, StudentUpdateRequest request, boolean adminAllowed) {
        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            student.getUser().setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) {
            student.getUser().setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            student.setAddress(request.getAddress());
        }
        if (request.getDateOfBirth() != null) {
            student.setDateOfBirth(request.getDateOfBirth());
        }
        if (adminAllowed) {
            if (request.getDepartmentId() != null) {
                student.setDepartment(resolveDepartment(request.getDepartmentId()));
            }
            if (request.getCurrentSemester() != null) {
                student.setCurrentSemester(request.getCurrentSemester());
            }
        }
        userRepository.save(student.getUser());
    }

    private Department resolveDepartment(Long departmentId) {
        if (departmentId == null) return null;
        return departmentRepository.findByIdAndDeletedFalse(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + departmentId));
    }
}
