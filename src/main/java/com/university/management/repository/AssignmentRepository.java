package com.university.management.repository;

import com.university.management.entity.Assignment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    @EntityGraph(attributePaths = {"course", "faculty", "faculty.user"})
    Optional<Assignment> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"course", "faculty", "faculty.user"})
    List<Assignment> findByCourse_IdAndDeletedFalseOrderByDeadlineAsc(Long courseId);

    @EntityGraph(attributePaths = {"course", "faculty", "faculty.user"})
    List<Assignment> findByCourse_IdInAndDeletedFalseOrderByDeadlineAsc(List<Long> courseIds);

    @EntityGraph(attributePaths = {"course", "faculty", "faculty.user"})
    List<Assignment> findByFaculty_IdAndDeletedFalseOrderByCreatedAtDesc(Long facultyId);
}
