package com.example.demo.request;

import lombok.Data;

@Data
public class UpdateVehicleTypeRequest {
    private String name;
    private int initialWeight;
}
