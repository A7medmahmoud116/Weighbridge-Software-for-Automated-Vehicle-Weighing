package com.example.demo.repository;

import com.example.demo.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface SupplierRepository extends JpaRepository<Supplier,Long> {
    boolean existsByName(String name);

    Optional<Supplier> findByName(String name);
}
