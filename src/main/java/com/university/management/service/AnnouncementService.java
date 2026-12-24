package com.university.management.service;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.request.AcademicRequests.AnnouncementRequest;
import com.university.management.dto.response.Responses.AnnouncementResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AnnouncementService {
    AnnouncementResponse publish(AnnouncementRequest request);
    PageResponse<AnnouncementResponse> getAll(Pageable pageable);
    List<AnnouncementResponse> getVisibleForCurrentUser();
    void delete(Long id);
}
