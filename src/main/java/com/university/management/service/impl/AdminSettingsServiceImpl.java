package com.university.management.service.impl;

import com.university.management.dto.request.ManagementRequests.UniversitySettingRequest;
import com.university.management.dto.response.Responses.DashboardAnalyticsResponse;
import com.university.management.dto.response.Responses.UniversitySettingResponse;
import com.university.management.entity.UniversitySetting;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.enums.RoleType;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.*;
import com.university.management.service.AdminSettingsService;
import com.university.management.service.AuditLogService;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminSettingsServiceImpl implements AdminSettingsService {

    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UniversitySettingRepository settingRepository;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional(readOnly = true)
    public DashboardAnalyticsResponse getDashboardAnalytics() {
        return DashboardAnalyticsResponse.builder()
                .totalStudents(studentRepository.countByDeletedFalse())
                .totalFaculty(facultyRepository.countByDeletedFalse())
                .totalAdmins(userRepository.countByRole_NameAndDeletedFalse(RoleType.ADMIN))
                .totalDepartments(departmentRepository.countByDeletedFalse())
                .totalCourses(courseRepository.countByDeletedFalse())
                .totalActiveEnrollments(enrollmentRepository.countByStatusAndDeletedFalse(EnrollmentStatus.ENROLLED))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UniversitySettingResponse> getAllSettings() {
        return settingRepository.findAll().stream().map(mapper::toSettingResponse).toList();
    }

    @Override
    @Transactional
    public UniversitySettingResponse upsertSetting(UniversitySettingRequest request) {
        String key = request.getSettingKey().trim();
        UniversitySetting setting = settingRepository.findBySettingKey(key)
                .orElseGet(() -> UniversitySetting.builder().settingKey(key).build());
        setting.setSettingValue(request.getSettingValue().trim());
        if (request.getDescription() != null) {
            setting.setDescription(request.getDescription());
        }
        setting.setUpdatedAt(Instant.now());
        setting.setUpdatedBy(SecurityUtils.getCurrentUserEmail());
        setting = settingRepository.save(setting);
        auditLogService.log("UPDATE_SETTING", "UniversitySetting", key, "Value updated to: " + setting.getSettingValue());
        return mapper.toSettingResponse(setting);
    }
}
