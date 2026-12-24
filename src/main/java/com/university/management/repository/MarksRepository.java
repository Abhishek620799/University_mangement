package com.university.management.repository;

import com.university.management.entity.Marks;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MarksRepository extends JpaRepository<Marks, Long> {

    @EntityGraph(attributePaths = {"student", "student.user", "course", "semester", "updatedByFaculty", "updatedByFaculty.user"})
    Optional<Marks> findByStudent_IdAndCourse_Id(Long studentId, Long courseId);

    @EntityGraph(attributePaths = {"student", "student.user", "course", "semester", "updatedByFaculty", "updatedByFaculty.user"})
    List<Marks> findByStudent_IdAndDeletedFalse(Long studentId);

    @EntityGraph(attributePaths = {"student", "student.user", "course", "semester", "updatedByFaculty", "updatedByFaculty.user"})
    List<Marks> findByStudent_IdAndSemester_IdAndDeletedFalse(Long studentId, Long semesterId);

    @EntityGraph(attributePaths = {"student", "student.user", "course", "semester", "updatedByFaculty", "updatedByFaculty.user"})
    List<Marks> findByCourse_IdAndDeletedFalse(Long courseId);
}
