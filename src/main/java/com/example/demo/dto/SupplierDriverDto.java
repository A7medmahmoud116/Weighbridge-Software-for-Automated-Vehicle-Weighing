package com.example.demo.dto;

import lombok.Data;

@Data
public class SupplierDriverDto {
    private Long id;
    private String name;
    private String phoneNumber;
    private String licenseNumber;
    private Long supplierId;
    private String supplierName;
    private boolean active;
}
