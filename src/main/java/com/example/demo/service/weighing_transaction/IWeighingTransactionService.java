package com.example.demo.service.weighing_transaction;

import com.example.demo.dto.TransactionDto;
import com.example.demo.model.WeighingTransaction;
import com.example.demo.request.AddWeighingTransactionRequest;

import java.util.List;

public interface IWeighingTransactionService {
    TransactionDto createTransaction(AddWeighingTransactionRequest request);
    TransactionDto addFirstWeight(Long detailId, Long weight);
    TransactionDto addSecondWeight(Long detailId, Long weight);
    TransactionDto closeTransaction(Long transactionId);

    TransactionDto getTransactionById(Long transactionId);

    WeighingTransaction getTransactionEntityById(Long transactionId);

    List<TransactionDto> getAllTransactions();

    List<TransactionDto> getTransactionsWithMissingSecondWeight();

    List<TransactionDto> getTransactionsBySupplierId(Long supplierId);

    List<TransactionDto> getTransactionsByVehicleId(Long vehicleId);

    List<TransactionDto> getTransactionsByDriverId(Long driverId);

    List<TransactionDto> getAllIncompleteTransactions();
}