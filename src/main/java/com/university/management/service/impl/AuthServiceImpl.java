package com.university.management.service.impl;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.AuthRequests.*;
import com.university.management.dto.request.ManagementRequests.FacultyCreateRequest;
import com.university.management.dto.response.Responses.AuthResponse;
import com.university.management.dto.response.Responses.PasswordResetTokenResponse;
import com.university.management.dto.response.Responses.UserResponse;
import com.university.management.entity.*;
import com.university.management.enums.AccountStatus;
import com.university.management.enums.RoleType;
import com.university.management.exception.BadRequestException;
import com.university.management.exception.ConflictException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.exception.UnauthorizedException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.*;
import com.university.management.security.CustomUserDetails;
import com.university.management.security.JwtService;
import com.university.management.service.AuditLogService;
import com.university.management.service.AuthService;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final DepartmentRepository departmentRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Value("${app.jwt.reset-token-expiration-ms:900000}")
    private long resetTokenExpirationMs;

    @Override
    @Transactional
    public AuthResponse registerStudent(RegisterStudentRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Email is already registered: " + normalizedEmail);
        }

        Role studentRole = roleRepository.findByName(RoleType.STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException("STUDENT role not configured"));

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findByIdAndDeletedFalse(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + request.getDepartmentId()));
        }

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(studentRole)
                .status(AccountStatus.ACTIVE)
                .build();
        user = userRepository.save(user);

        String enrollmentNo = generateEnrollmentNumber(request.getAdmissionYear());
        Student student = Student.builder()
                .user(user)
                .enrollmentNumber(enrollmentNo)
                .department(department)
                .address(request.getAddress())
                .dateOfBirth(request.getDateOfBirth())
                .admissionYear(request.getAdmissionYear())
                .currentSemester(request.getCurrentSemester() != null ? request.getCurrentSemester() : 1)
                .build();
        studentRepository.save(student);

        auditLogService.log("REGISTER_STUDENT", "Student", String.valueOf(student.getId()),
                "Self-registered student: " + normalizedEmail);

        return issueTokens(user);
    }

    @Override
    @Transactional
    public AuthResponse registerFaculty(FacultyCreateRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Email is already registered: " + normalizedEmail);
        }

        String employeeCode = (request.getEmployeeCode() == null || request.getEmployeeCode().isBlank())
                ? "FAC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()
                : request.getEmployeeCode().trim().toUpperCase();
        if (facultyRepository.existsByEmployeeCodeIgnoreCase(employeeCode)) {
            throw new ConflictException("Employee code already exists: " + employeeCode);
        }

        Role facultyRole = roleRepository.findByName(RoleType.FACULTY)
                .orElseThrow(() -> new ResourceNotFoundException("FACULTY role not configured"));

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findByIdAndDeletedFalse(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + request.getDepartmentId()));
        }

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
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
        facultyRepository.save(faculty);

        auditLogService.log("REGISTER_FACULTY", "Faculty", String.valueOf(faculty.getId()),
                "Self-registered faculty: " + normalizedEmail + " (" + employeeCode + ")");

        return issueTokens(user);
    }

    @Override
    @Transactional
    public AuthResponse registerAdmin(CreateAdminRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Email already exists: " + normalizedEmail);
        }

        Role adminRole = roleRepository.findByName(RoleType.ADMIN)
                .orElseThrow(() -> new ResourceNotFoundException("ADMIN role not configured"));

        User admin = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(adminRole)
                .status(AccountStatus.ACTIVE)
                .build();
        admin = userRepository.save(admin);

        auditLogService.log("REGISTER_ADMIN", "User", String.valueOf(admin.getId()),
                "Self-registered admin: " + normalizedEmail);

        return issueTokens(admin);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword()));

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findByIdAndDeletedFalse(principal.getId())
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        refreshTokenRepository.revokeAllActiveByUserId(user.getId());
        AuthResponse response = issueTokens(user);
        auditLogService.log("LOGIN", "User", String.valueOf(user.getId()), "User logged in");
        return response;
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Refresh token is expired or revoked");
        }

        User user = stored.getUser();
        if (user.isDeleted() || user.getStatus() != AccountStatus.ACTIVE) {
            throw new UnauthorizedException("User account is not active");
        }

        // Rotate refresh token
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);
        return issueTokens(user);
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenRepository.findByToken(request.getRefreshToken()).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            auditLogService.log("LOGOUT", "User", String.valueOf(token.getUser().getId()), "User logged out");
        });
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        CustomUserDetails current = SecurityUtils.getCurrentUser();
        User user = userRepository.findByIdAndDeletedFalse(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BadRequestException("New password must be different from the current password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        refreshTokenRepository.revokeAllActiveByUserId(user.getId());
        auditLogService.log("CHANGE_PASSWORD", "User", String.valueOf(user.getId()), "Password changed");
    }

    @Override
    @Transactional
    public PasswordResetTokenResponse forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailAndDeletedFalse(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No active account found with email: " + normalizedEmail));

        String rawToken = UUID.randomUUID().toString().replace("-", "");
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(user)
                .token(rawToken)
                .expiresAt(Instant.now().plusMillis(resetTokenExpirationMs))
                .used(false)
                .createdAt(Instant.now())
                .build();
        passwordResetTokenRepository.save(resetToken);

        return PasswordResetTokenResponse.builder()
                .message("Password reset token generated.")
                .resetToken(rawToken)
                .build();
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Invalid password reset token"));

        if (resetToken.isUsed() || resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("Password reset token has expired or already been used");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
        refreshTokenRepository.revokeAllActiveByUserId(user.getId());
        auditLogService.log("RESET_PASSWORD", "User", String.valueOf(user.getId()), "Password reset via token");
    }

    @Override
    @Transactional
    public UserResponse createAdmin(CreateAdminRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Email already exists: " + normalizedEmail);
        }
        Role adminRole = roleRepository.findByName(RoleType.ADMIN)
                .orElseThrow(() -> new ResourceNotFoundException("ADMIN role not configured"));

        User admin = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(adminRole)
                .status(AccountStatus.ACTIVE)
                .build();
        admin = userRepository.save(admin);
        auditLogService.log("CREATE_ADMIN", "User", String.valueOf(admin.getId()), "Created admin: " + normalizedEmail);
        return mapper.toUserResponse(admin);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAdmins(Pageable pageable) {
        return PageResponse.from(userRepository.findByRole_NameAndDeletedFalse(RoleType.ADMIN, pageable)
                .map(mapper::toUserResponse));
    }

    private AuthResponse issueTokens(User user) {
        CustomUserDetails details = new CustomUserDetails(user);
        String accessToken = jwtService.generateAccessToken(details);
        String refreshTokenValue = jwtService.generateRefreshToken(details);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(refreshTokenValue)
                .expiresAt(Instant.now().plusMillis(jwtService.getRefreshTokenExpirationMs()))
                .revoked(false)
                .createdAt(Instant.now())
                .build();
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .tokenType("Bearer")
                .expiresInMs(jwtService.getAccessTokenExpirationMs())
                .user(mapper.toUserResponse(user))
                .build();
    }

    private String generateEnrollmentNumber(int admissionYear) {
        return "STU" + admissionYear + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
