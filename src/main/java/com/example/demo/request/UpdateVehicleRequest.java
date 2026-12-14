package com.example.demo.request;

import lombok.Data;

@Data
public class UpdateVehicleRequest {
    private String plateNumber;
    private String vehicleCode;
    private Long ownerId;
    private Long supplierId;
    private Long vehicleTypeId;
    private Long projectId;
}
