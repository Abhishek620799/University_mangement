package com.university.management.repository;

import com.university.management.entity.MarksHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarksHistoryRepository extends JpaRepository<MarksHistory, Long> {
    List<MarksHistory> findByMarks_IdOrderByChangedAtDesc(Long marksId);
}
