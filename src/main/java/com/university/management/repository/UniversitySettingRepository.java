package com.university.management.repository;

import com.university.management.entity.UniversitySetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UniversitySettingRepository extends JpaRepository<UniversitySetting, Long> {
    Optional<UniversitySetting> findBySettingKey(String settingKey);
}
