package com.university.management.repository;

import com.university.management.entity.Enrollment;
import com.university.management.enums.EnrollmentStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudent_IdAndCourse_IdAndStatusAndDeletedFalse(Long studentId, Long courseId, EnrollmentStatus status);

    Optional<Enrollment> findByStudent_IdAndCourse_Id(Long studentId, Long courseId);

    long countByCourse_IdAndStatusAndDeletedFalse(Long courseId, EnrollmentStatus status);

    @EntityGraph(attributePaths = {"course", "course.department", "semester", "student", "student.user"})
    List<Enrollment> findByStudent_IdAndStatusAndDeletedFalse(Long studentId, EnrollmentStatus status);

    @EntityGraph(attributePaths = {"student", "student.user", "student.department", "course", "semester"})
    List<Enrollment> findByCourse_IdAndStatusAndDeletedFalse(Long courseId, EnrollmentStatus status);

    long countByStatusAndDeletedFalse(EnrollmentStatus status);
}
