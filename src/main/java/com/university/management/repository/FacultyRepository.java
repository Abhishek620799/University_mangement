package com.university.management.repository;

import com.university.management.entity.Faculty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    Optional<Faculty> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    Optional<Faculty> findByUser_IdAndDeletedFalse(Long userId);

    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    Optional<Faculty> findByUser_EmailAndDeletedFalse(String email);

    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);

    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    @Query("SELECT f FROM Faculty f WHERE f.deleted = false AND " +
            "(:departmentId IS NULL OR f.department.id = :departmentId) AND " +
            "(:search IS NULL OR LOWER(f.user.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(f.user.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(f.employeeCode) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Faculty> searchFaculty(@Param("departmentId") Long departmentId,
                                @Param("search") String search,
                                Pageable pageable);

    long countByDeletedFalse();
}
