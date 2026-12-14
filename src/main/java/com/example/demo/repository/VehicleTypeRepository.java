package com.example.demo.repository;

import com.example.demo.model.vehicle.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VehicleTypeRepository extends JpaRepository<VehicleType,Long> {
    Optional<VehicleType> findByName(String name);

    boolean existsByName(String name);

    @Query("SELECT COUNT(vt) > 0 FROM VehicleType vt WHERE vt.name = :name AND vt.id != :id")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") Long id);
}
