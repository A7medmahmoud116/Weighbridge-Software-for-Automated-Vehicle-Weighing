package com.example.demo.repository;

import com.example.demo.model.CargoType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CargoTypeRepository extends JpaRepository<CargoType, Long> {
    boolean existsByName(String name);

    Optional<CargoType> findByName(String name);
}
