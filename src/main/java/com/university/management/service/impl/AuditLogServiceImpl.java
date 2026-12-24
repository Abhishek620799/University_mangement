package com.university.management.service.impl;

import com.university.management.dto.common.PageResponse;
import com.university.management.dto.response.Responses.AuditLogResponse;
import com.university.management.entity.AuditLog;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.AuditLogRepository;
import com.university.management.service.AuditLogService;
import com.university.management.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final EntityMapper mapper;

    @Override
    @Transactional
    public void log(String action, String entityType, String entityId, String details) {
        AuditLog entry = AuditLog.builder()
                .actorEmail(SecurityUtils.getCurrentUserEmail())
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details != null && details.length() > 1000 ? details.substring(0, 1000) : details)
                .createdAt(Instant.now())
                .build();
        auditLogRepository.save(entry);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> getLogs(Pageable pageable) {
        return PageResponse.from(auditLogRepository.findAllByOrderByCreatedAtDesc(pageable).map(mapper::toAuditLogResponse));
    }
}
