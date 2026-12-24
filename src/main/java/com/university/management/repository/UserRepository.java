package com.university.management.repository;

import com.university.management.entity.User;
import com.university.management.enums.RoleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = {"role"})
    Optional<User> findByEmailAndDeletedFalse(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRole_NameAndDeletedFalse(RoleType roleName);

    @EntityGraph(attributePaths = {"role"})
    Optional<User> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"role"})
    Page<User> findByRole_NameAndDeletedFalse(RoleType roleName, Pageable pageable);

    long countByRole_NameAndDeletedFalse(RoleType roleName);
}
