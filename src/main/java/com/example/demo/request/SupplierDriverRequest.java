package com.example.demo.request;

import lombok.Data;

@Data
public class SupplierDriverRequest {
    private String name;
    private String phoneNumber;
    private String licenseNumber;
    private Long supplierId;
}
