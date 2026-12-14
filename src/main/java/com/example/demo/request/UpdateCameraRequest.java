package com.example.demo.request;

import lombok.Data;

@Data
public class UpdateCameraRequest {
    private String ip;
    private String username;
    private String password;
}
