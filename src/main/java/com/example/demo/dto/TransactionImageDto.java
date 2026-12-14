package com.example.demo.dto;

import lombok.Data;

@Data
public class TransactionImageDto {
    private Long id;
    private String fileName;
    private String downloadUrl;
}