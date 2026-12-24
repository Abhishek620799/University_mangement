package com.university.management.controller;

import com.university.management.dto.common.ApiResponse;
import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.AuthRequests.CreateAdminRequest;
import com.university.management.dto.request.ManagementRequests.UniversitySettingRequest;
import com.university.management.dto.response.Responses.AuditLogResponse;
import com.university.management.dto.response.Responses.UniversitySettingResponse;
import com.university.management.dto.response.Responses.UserResponse;
import com.university.management.service.AdminSettingsService;
import com.university.management.service.AuditLogService;
import com.university.management.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Super Admin", description = "Admin account management, university settings, and audit logs")
public class SuperAdminController {

    private final AuthService authService;
    private final AdminSettingsService settingsService;
    private final AuditLogService auditLogService;

    @PostMapping("/admins")
    @Operation(summary = "Create a new ADMIN account")
    public ResponseEntity<ApiResponse<UserResponse>> createAdmin(@Valid @RequestBody CreateAdminRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Admin created successfully", authService.createAdmin(request)));
    }

    @GetMapping("/admins")
    @Operation(summary = "List ADMIN accounts")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAdmins(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(authService.getAdmins(pageable)));
    }

    @GetMapping("/settings")
    @Operation(summary = "List all university settings")
    public ResponseEntity<ApiResponse<List<UniversitySettingResponse>>> getSettings() {
        return ResponseEntity.ok(ApiResponse.ok(settingsService.getAllSettings()));
    }

    @PutMapping("/settings")
    @Operation(summary = "Create or update a university setting")
    public ResponseEntity<ApiResponse<UniversitySettingResponse>> upsertSetting(
            @Valid @RequestBody UniversitySettingRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Setting saved", settingsService.upsertSetting(request)));
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "View system audit logs")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponse>>> getAuditLogs(
            @PageableDefault(size = 30) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(auditLogService.getLogs(pageable)));
    }
}
