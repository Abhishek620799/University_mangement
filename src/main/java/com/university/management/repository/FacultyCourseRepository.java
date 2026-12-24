package com.university.management.repository;

import com.university.management.entity.FacultyCourse;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FacultyCourseRepository extends JpaRepository<FacultyCourse, Long> {

    boolean existsByFaculty_IdAndCourse_IdAndActiveTrueAndDeletedFalse(Long facultyId, Long courseId);

    Optional<FacultyCourse> findByFaculty_IdAndCourse_Id(Long facultyId, Long courseId);

    @EntityGraph(attributePaths = {"course", "course.department", "course.semester", "faculty", "faculty.user"})
    List<FacultyCourse> findByFaculty_IdAndActiveTrueAndDeletedFalse(Long facultyId);

    @EntityGraph(attributePaths = {"faculty", "faculty.user", "course"})
    List<FacultyCourse> findByCourse_IdAndActiveTrueAndDeletedFalse(Long courseId);
}
