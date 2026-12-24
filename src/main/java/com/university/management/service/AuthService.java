package com.university.management.service;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.AuthRequests.*;
import com.university.management.dto.request.ManagementRequests.FacultyCreateRequest;
import com.university.management.dto.response.Responses.AuthResponse;
import com.university.management.dto.response.Responses.PasswordResetTokenResponse;
import com.university.management.dto.response.Responses.UserResponse;
import org.springframework.data.domain.Pageable;

public interface AuthService {
    AuthResponse registerStudent(RegisterStudentRequest request);
    AuthResponse registerFaculty(FacultyCreateRequest request);
    AuthResponse registerAdmin(CreateAdminRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(RefreshTokenRequest request);
    void logout(RefreshTokenRequest request);
    void changePassword(ChangePasswordRequest request);
    PasswordResetTokenResponse forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
    UserResponse createAdmin(CreateAdminRequest request);
    PageResponse<UserResponse> getAdmins(Pageable pageable);
}
