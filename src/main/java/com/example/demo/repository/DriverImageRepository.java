package com.example.demo.repository;

import com.example.demo.model.images.DriverImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverImageRepository extends JpaRepository<DriverImage,Long> {
}
