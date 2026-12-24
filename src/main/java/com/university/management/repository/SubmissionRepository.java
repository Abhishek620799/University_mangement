package com.university.management.repository;

import com.university.management.entity.Submission;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    @EntityGraph(attributePaths = {"assignment", "assignment.course", "student", "student.user"})
    Optional<Submission> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"assignment", "assignment.course", "student", "student.user"})
    Optional<Submission> findByAssignment_IdAndStudent_IdAndDeletedFalse(Long assignmentId, Long studentId);

    @EntityGraph(attributePaths = {"assignment", "assignment.course", "student", "student.user"})
    List<Submission> findByAssignment_IdAndDeletedFalseOrderBySubmittedAtDesc(Long assignmentId);

    @EntityGraph(attributePaths = {"assignment", "assignment.course", "student", "student.user"})
    List<Submission> findByStudent_IdAndDeletedFalseOrderBySubmittedAtDesc(Long studentId);
}
