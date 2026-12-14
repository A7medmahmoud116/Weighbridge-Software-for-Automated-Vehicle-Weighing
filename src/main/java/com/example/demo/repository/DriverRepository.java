package com.example.demo.repository;

import com.example.demo.model.drivers.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<Driver, Long> {
}