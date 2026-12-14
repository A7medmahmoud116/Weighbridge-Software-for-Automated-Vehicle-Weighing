package com.example.demo.request;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class AddWeighingTransactionRequest {
    private Long driverId;
    private Long customerId;
    private Long cargoTypeId;
    private Long projectId;
    private String notes;
    private String type;
    private List<Long> vehicleIds = new ArrayList<>();
}
