package com.university.management.service;

import com.university.management.dto.request.ManagementRequests.UniversitySettingRequest;
import com.university.management.dto.response.Responses.DashboardAnalyticsResponse;
import com.university.management.dto.response.Responses.UniversitySettingResponse;

import java.util.List;

public interface AdminSettingsService {
    DashboardAnalyticsResponse getDashboardAnalytics();
    List<UniversitySettingResponse> getAllSettings();
    UniversitySettingResponse upsertSetting(UniversitySettingRequest request);
}
