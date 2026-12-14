package com.example.demo.repository;

import com.example.demo.model.drivers.SupplierDriver;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SupplierDriverRepository extends JpaRepository<SupplierDriver, Long> {
    boolean existsByLicenseNumber(String licenseNumber);

    Optional<SupplierDriver> findByName(String name);
}
