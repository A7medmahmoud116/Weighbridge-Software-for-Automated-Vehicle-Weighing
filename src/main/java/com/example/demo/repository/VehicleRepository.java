package com.example.demo.repository;

import com.example.demo.model.vehicle.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByPlateNumber(String plateNumber);

    boolean existsByPlateNumber(String plateNumber);

    List<Vehicle> findBySupplier_Name(String supplierName);

    @Query("SELECT v FROM Vehicle v WHERE v.active = true")
    List<Vehicle> findAllActiveVehicles();

    boolean existsByVehicleCode(String vehicleCode);

    void deleteAllByPlateNumber(String plateNumber);

    List<Vehicle> findByVehicleCode(String vehicleCode);

    List<Vehicle> findByProject_Id(Long projectId);
}
