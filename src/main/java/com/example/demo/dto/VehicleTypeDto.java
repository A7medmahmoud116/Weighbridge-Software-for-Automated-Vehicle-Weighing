package com.example.demo.dto;

import lombok.Data;

@Data
public class VehicleTypeDto {
    private Long id;
    private String name;
    private int initialWeight;
    private boolean active;
}
