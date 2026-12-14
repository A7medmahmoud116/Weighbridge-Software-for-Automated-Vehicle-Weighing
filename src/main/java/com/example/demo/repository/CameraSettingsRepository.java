package com.example.demo.repository;

import com.example.demo.model.CameraSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CameraSettingsRepository extends JpaRepository<CameraSettings, Long> {
    Optional<CameraSettings> findByIp(String ip);
}