package com.example.demo.repository;

import com.example.demo.model.images.VehicleImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleImageRepository extends JpaRepository<VehicleImage,Long> {
    List<VehicleImage> findByVehicle_VehicleId(Long vehicleId);
}
