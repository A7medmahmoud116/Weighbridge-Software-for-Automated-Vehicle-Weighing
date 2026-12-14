package com.example.demo.dto;

import lombok.Data;

@Data
public class DriverDto {
    private Long id;
    private String name;
    private String phoneNumber;
    private String licenseNumber;
    private boolean active;
}
