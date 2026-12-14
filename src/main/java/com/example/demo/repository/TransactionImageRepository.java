package com.example.demo.repository;

import com.example.demo.model.images.TransactionImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionImageRepository extends JpaRepository<TransactionImage, Long> {
    Optional<TransactionImage> findByWeighingTransaction_Id(Long transactionId);
}