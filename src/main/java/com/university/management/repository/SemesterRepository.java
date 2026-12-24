package com.university.management.repository;

import com.university.management.entity.Semester;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SemesterRepository extends JpaRepository<Semester, Long> {

    @EntityGraph(attributePaths = {"academicSession"})
    Optional<Semester> findByIdAndDeletedFalse(Long id);

    boolean existsByAcademicSession_IdAndNumberAndDeletedFalse(Long sessionId, Integer number);

    @EntityGraph(attributePaths = {"academicSession"})
    List<Semester> findByDeletedFalseOrderByStartDateDesc();

    @EntityGraph(attributePaths = {"academicSession"})
    List<Semester> findByAcademicSession_IdAndDeletedFalseOrderByNumberAsc(Long sessionId);
}
