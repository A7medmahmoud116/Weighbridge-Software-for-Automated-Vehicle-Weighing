package com.example.demo.request;

import lombok.Data;

@Data
public class AddVehicleTypeRequest {
    private String name;
    private int initialWeight;
}
