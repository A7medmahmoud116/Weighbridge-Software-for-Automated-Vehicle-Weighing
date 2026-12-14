package com.example.demo.dto;

import lombok.Data;

@Data
public class CompanyDriverDto {
    private Long id;
    private String name;
    private String companyId;
    private String phoneNumber;
    private String licenseNumber;
    private boolean active;
}
