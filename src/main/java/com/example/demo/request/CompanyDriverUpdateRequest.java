package com.example.demo.request;

import lombok.Data;

@Data
public class CompanyDriverUpdateRequest {
    private String name;
    private String phoneNumber;
    private String licenseNumber;
    private String companyId;
}
