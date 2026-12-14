package com.example.demo.request;

import lombok.Data;

@Data
public class CompanyDriverRequest {
    private String name;
    private String companyId;
    private String phoneNumber;
    private String licenseNumber;
    private Long supplierId;
}
