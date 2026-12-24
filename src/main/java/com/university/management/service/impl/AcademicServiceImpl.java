package com.university.management.service.impl;

import com.university.management.dto.request.ManagementRequests.AcademicSessionRequest;
import com.university.management.dto.request.ManagementRequests.SemesterRequest;
import com.university.management.dto.response.Responses.AcademicSessionResponse;
import com.university.management.dto.response.Responses.SemesterResponse;
import com.university.management.entity.AcademicSession;
import com.university.management.entity.Semester;
import com.university.management.exception.BadRequestException;
import com.university.management.exception.ConflictException;
import com.university.management.exception.ResourceNotFoundException;
import com.university.management.mapper.EntityMapper;
import com.university.management.repository.AcademicSessionRepository;
import com.university.management.repository.SemesterRepository;
import com.university.management.service.AcademicService;
import com.university.management.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AcademicServiceImpl implements AcademicService {

    private final AcademicSessionRepository sessionRepository;
    private final SemesterRepository semesterRepository;
    private final EntityMapper mapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public AcademicSessionResponse createSession(AcademicSessionRequest request) {
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new BadRequestException("Session end date must be after start date");
        }
        if (sessionRepository.existsByNameIgnoreCaseAndDeletedFalse(request.getName().trim())) {
            throw new ConflictException("Academic session already exists: " + request.getName());
        }
        AcademicSession session = AcademicSession.builder()
                .name(request.getName().trim())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .active(request.getActive() == null || request.getActive())
                .build();
        session = sessionRepository.save(session);
        auditLogService.log("CREATE_SESSION", "AcademicSession", String.valueOf(session.getId()), session.getName());
        return mapper.toSessionResponse(session);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AcademicSessionResponse> getAllSessions() {
        return sessionRepository.findByDeletedFalseOrderByStartDateDesc().stream()
                .map(mapper::toSessionResponse).toList();
    }

    @Override
    @Transactional
    public SemesterResponse createSemester(SemesterRequest request) {
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new BadRequestException("Semester end date must be after start date");
        }
        AcademicSession session = sessionRepository.findByIdAndDeletedFalse(request.getAcademicSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic session not found: " + request.getAcademicSessionId()));
        if (semesterRepository.existsByAcademicSession_IdAndNumberAndDeletedFalse(session.getId(), request.getNumber())) {
            throw new ConflictException("Semester " + request.getNumber() + " already exists in session " + session.getName());
        }
        Semester semester = Semester.builder()
                .number(request.getNumber())
                .name(request.getName().trim())
                .academicSession(session)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .active(request.getActive() == null || request.getActive())
                .build();
        semester = semesterRepository.save(semester);
        auditLogService.log("CREATE_SEMESTER", "Semester", String.valueOf(semester.getId()), semester.getName());
        return mapper.toSemesterResponse(semester);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SemesterResponse> getAllSemesters() {
        return semesterRepository.findByDeletedFalseOrderByStartDateDesc().stream()
                .map(mapper::toSemesterResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SemesterResponse> getSemestersBySession(Long sessionId) {
        return semesterRepository.findByAcademicSession_IdAndDeletedFalseOrderByNumberAsc(sessionId).stream()
                .map(mapper::toSemesterResponse).toList();
    }
}
