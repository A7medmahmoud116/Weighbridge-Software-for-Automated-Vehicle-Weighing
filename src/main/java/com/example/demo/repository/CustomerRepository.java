package com.example.demo.repository;

import com.example.demo.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByNameAndPhone(String name, String phone);

    Optional<Customer> findByName(String name);

    boolean existsByName(String name);

    boolean existsByPhone(String phone);
}