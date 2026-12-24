package com.university.management.repository;

import com.university.management.entity.Timetable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface TimetableRepository extends JpaRepository<Timetable, Long> {

    @EntityGraph(attributePaths = {"course", "faculty", "faculty.user"})
    Optional<Timetable> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"course", "faculty", "faculty.user"})
    List<Timetable> findByActiveTrueAndDeletedFalseOrderByDayOfWeekAscStartTimeAsc();

    @EntityGraph(attributePaths = {"course", "faculty", "faculty.user"})
    List<Timetable> findByCourse_IdInAndActiveTrueAndDeletedFalseOrderByDayOfWeekAscStartTimeAsc(List<Long> courseIds);

    @EntityGraph(attributePaths = {"course", "faculty", "faculty.user"})
    List<Timetable> findByFaculty_IdAndActiveTrueAndDeletedFalseOrderByDayOfWeekAscStartTimeAsc(Long facultyId);

    @Query("SELECT COUNT(t) > 0 FROM Timetable t WHERE t.deleted = false AND t.active = true " +
            "AND t.dayOfWeek = :dayOfWeek AND t.faculty.id = :facultyId " +
            "AND (:excludeId IS NULL OR t.id <> :excludeId) " +
            "AND t.startTime < :endTime AND t.endTime > :startTime")
    boolean existsFacultyConflict(@Param("facultyId") Long facultyId,
                                  @Param("dayOfWeek") DayOfWeek dayOfWeek,
                                  @Param("startTime") LocalTime startTime,
                                  @Param("endTime") LocalTime endTime,
                                  @Param("excludeId") Long excludeId);

    @Query("SELECT COUNT(t) > 0 FROM Timetable t WHERE t.deleted = false AND t.active = true " +
            "AND t.dayOfWeek = :dayOfWeek AND LOWER(t.classroom) = LOWER(:classroom) " +
            "AND (:excludeId IS NULL OR t.id <> :excludeId) " +
            "AND t.startTime < :endTime AND t.endTime > :startTime")
    boolean existsClassroomConflict(@Param("classroom") String classroom,
                                    @Param("dayOfWeek") DayOfWeek dayOfWeek,
                                    @Param("startTime") LocalTime startTime,
                                    @Param("endTime") LocalTime endTime,
                                    @Param("excludeId") Long excludeId);
}
