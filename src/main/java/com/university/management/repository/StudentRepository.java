package com.university.management.repository;

import com.university.management.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    Optional<Student> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    Optional<Student> findByUser_IdAndDeletedFalse(Long userId);

    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    Optional<Student> findByUser_EmailAndDeletedFalse(String email);

    boolean existsByEnrollmentNumberIgnoreCase(String enrollmentNumber);

    @EntityGraph(attributePaths = {"user", "user.role", "department"})
    @Query("SELECT s FROM Student s WHERE s.deleted = false AND " +
            "(:departmentId IS NULL OR s.department.id = :departmentId) AND " +
            "(:semester IS NULL OR s.currentSemester = :semester) AND " +
            "(:search IS NULL OR LOWER(s.user.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(s.user.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(s.enrollmentNumber) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Student> searchStudents(@Param("departmentId") Long departmentId,
                                 @Param("semester") Integer semester,
                                 @Param("search") String search,
                                 Pageable pageable);

    long countByDeletedFalse();
}
