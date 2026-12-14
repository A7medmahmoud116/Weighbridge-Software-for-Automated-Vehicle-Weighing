package com.example.demo.repository;

import com.example.demo.model.vehicle.Owner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OwnerRepository extends JpaRepository<Owner, Long> {
    Optional<Owner> findByName(String name);

    boolean existsByName(String name);
}
