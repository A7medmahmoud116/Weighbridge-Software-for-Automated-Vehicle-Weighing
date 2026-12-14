package com.example.demo.repository;

import com.example.demo.model.drivers.CompanyDriver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanyDriverRepository extends JpaRepository<CompanyDriver, Long> {

    boolean existsByLicenseNumber(String licenseNumber);

    boolean existsByName(String name);

    Optional<CompanyDriver> findByName(String name);

}
