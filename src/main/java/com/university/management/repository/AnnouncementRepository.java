package com.university.management.repository;

import com.university.management.entity.Announcement;
import com.university.management.enums.RoleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @EntityGraph(attributePaths = {"author", "course"})
    Optional<Announcement> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"author", "course"})
    Page<Announcement> findByDeletedFalseOrderByPublishedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"author", "course"})
    @Query("SELECT a FROM Announcement a WHERE a.deleted = false AND " +
            "((a.course IS NULL AND (a.targetRole IS NULL OR a.targetRole = :role)) OR " +
            "a.course.id IN :courseIds) ORDER BY a.publishedAt DESC")
    List<Announcement> findVisibleForUser(@Param("role") RoleType role,
                                          @Param("courseIds") List<Long> courseIds);
}
