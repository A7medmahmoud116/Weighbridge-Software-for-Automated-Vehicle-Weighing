package com.example.demo.dto;

import lombok.Data;

import java.util.List;

@Data
public class VehicleDto {
    private Long vehicleId;
    private String plateNumber;
    private String vehicleCode;
    private String supplierName;
    private boolean active;
    private VehicleTypeDto vehicleType;
    private OwnerDto owner;
    private List<VehicleImageDto> images;
}
