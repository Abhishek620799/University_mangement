package com.university.management.repository;

import com.university.management.entity.Attendance;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByStudent_IdAndCourse_IdAndAttendanceDate(Long studentId, Long courseId, LocalDate date);

    @EntityGraph(attributePaths = {"student", "student.user", "course", "markedByFaculty", "markedByFaculty.user"})
    Optional<Attendance> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"student", "student.user", "course", "markedByFaculty", "markedByFaculty.user"})
    List<Attendance> findByCourse_IdAndDeletedFalseOrderByAttendanceDateDesc(Long courseId);

    @EntityGraph(attributePaths = {"student", "student.user", "course", "markedByFaculty", "markedByFaculty.user"})
    List<Attendance> findByCourse_IdAndAttendanceDateAndDeletedFalse(Long courseId, LocalDate date);

    @EntityGraph(attributePaths = {"course", "markedByFaculty", "markedByFaculty.user", "student", "student.user"})
    List<Attendance> findByStudent_IdAndDeletedFalseOrderByAttendanceDateDesc(Long studentId);

    @EntityGraph(attributePaths = {"course", "markedByFaculty", "markedByFaculty.user", "student", "student.user"})
    List<Attendance> findByStudent_IdAndCourse_IdAndDeletedFalseOrderByAttendanceDateDesc(Long studentId, Long courseId);
}
