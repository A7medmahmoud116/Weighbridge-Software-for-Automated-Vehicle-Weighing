package com.example.demo.request;

import lombok.Data;

@Data
public class CustomerUpdateRequest {
    private String name;
    private String phone;
    private String address;
}
