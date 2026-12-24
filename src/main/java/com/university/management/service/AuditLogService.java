package com.university.management.service;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.response.Responses.AuditLogResponse;
import org.springframework.data.domain.Pageable;

public interface AuditLogService {
    void log(String action, String entityType, String entityId, String details);
    PageResponse<AuditLogResponse> getLogs(Pageable pageable);
}
