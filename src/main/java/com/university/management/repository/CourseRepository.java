package com.university.management.repository;

import com.university.management.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @EntityGraph(attributePaths = {"department", "semester", "semester.academicSession"})
    Optional<Course> findByIdAndDeletedFalse(Long id);

    boolean existsByCodeIgnoreCaseAndDeletedFalse(String code);

    @EntityGraph(attributePaths = {"department", "semester"})
    @Query("SELECT c FROM Course c WHERE c.deleted = false AND " +
            "(:departmentId IS NULL OR c.department.id = :departmentId) AND " +
            "(:semesterId IS NULL OR c.semester.id = :semesterId) AND " +
            "(:activeOnly = false OR c.active = true) AND " +
            "(:search IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(c.code) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Course> searchCourses(@Param("departmentId") Long departmentId,
                               @Param("semesterId") Long semesterId,
                               @Param("activeOnly") boolean activeOnly,
                               @Param("search") String search,
                               Pageable pageable);

    long countByDeletedFalse();
}
