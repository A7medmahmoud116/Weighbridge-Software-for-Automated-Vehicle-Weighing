package com.example.demo.repository;

import com.example.demo.model.WeighingTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeighingTransactionRepository extends JpaRepository<WeighingTransaction,Long> {
    List<WeighingTransaction> findByCustomerId(Long supplierId);

    List<WeighingTransaction> findByDetailsVehicleVehicleId(Long vehicleId);

    List<WeighingTransaction> findByDriverId(Long driverId);

    Long countByDriverId(Long driverId);
}
