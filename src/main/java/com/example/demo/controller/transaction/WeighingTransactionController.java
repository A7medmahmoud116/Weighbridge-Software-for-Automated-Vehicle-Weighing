package com.example.demo.controller.transaction;

import com.example.demo.dto.TransactionDto;
import com.example.demo.request.AddWeighingTransactionRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.weighing_transaction.IWeighingTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/transactions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WeighingTransactionController {

    private final IWeighingTransactionService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ApiResponse> createTransaction(
            @RequestBody AddWeighingTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse("Success", service.createTransaction(request)));
    }

    @GetMapping("/{transactionId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ApiResponse> getTransactionById(@PathVariable Long transactionId) {
        return ResponseEntity.ok(new ApiResponse("Success", service.getTransactionById(transactionId)));
    }

    @PutMapping("/first-weight/{detailId}/{weight}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ApiResponse> addFirstWeight(
            @PathVariable Long detailId,
            @PathVariable Long weight) {
        return ResponseEntity.ok(new ApiResponse("Success", service.addFirstWeight(detailId, weight)));
    }

    @PutMapping("/second-weight/{detailId}/{weight}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ApiResponse> addSecondWeight(
            @PathVariable Long detailId,
            @PathVariable Long weight) {
        return ResponseEntity.ok(new ApiResponse("Success", service.addSecondWeight(detailId, weight)));
    }

    @PatchMapping("/{transactionId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ApiResponse> closeTransaction(@PathVariable Long transactionId) {
        return ResponseEntity.ok(new ApiResponse("Success", service.closeTransaction(transactionId)));
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','REPORTS')")
    public ResponseEntity<ApiResponse> getAllTransactions() {
        List<TransactionDto> transactions = service.getAllTransactions();
        return ResponseEntity.ok(new ApiResponse("Success", transactions));
    }

    @GetMapping("/incomplete")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ApiResponse> getTransactionsWithMissingSecondWeight() {
        List<TransactionDto> transactions = service.getTransactionsWithMissingSecondWeight();
        return ResponseEntity.ok(new ApiResponse("Success", transactions));
    }
    @GetMapping("/supplier/{supplierId}")
    @PreAuthorize("hasAnyRole('ADMIN','REPORTS')")
    public ResponseEntity<ApiResponse> getTransactionsBySupplierId(@PathVariable Long supplierId) {
        List<TransactionDto> transactions = service.getTransactionsBySupplierId(supplierId);
        return ResponseEntity.ok(new ApiResponse("Success", transactions));
    }

    @GetMapping("/vehicle/{vehicleId}")
    @PreAuthorize("hasAnyRole('ADMIN','REPORTS')")
    public ResponseEntity<ApiResponse> getTransactionsByVehicleId(@PathVariable Long vehicleId) {
        List<TransactionDto> transactions = service.getTransactionsByVehicleId(vehicleId);
        return ResponseEntity.ok(new ApiResponse("Success", transactions));
    }

    @GetMapping("/driver/{driverId}")
    @PreAuthorize("hasAnyRole('ADMIN','REPORTS')")
    public ResponseEntity<ApiResponse> getTransactionsByDriverId(@PathVariable Long driverId) {
        List<TransactionDto> transactions = service.getTransactionsByDriverId(driverId);
        return ResponseEntity.ok(new ApiResponse("Success", transactions));
    }
    @GetMapping("/all/incomplete")
    @PreAuthorize("hasAnyRole('ADMIN','REPORTS','USER')")
    public ResponseEntity<ApiResponse> getAllIncompleteTransactions() {
        List<TransactionDto> transactions = service.getAllIncompleteTransactions();
        return ResponseEntity.ok(new ApiResponse("Success", transactions));
    }

}
