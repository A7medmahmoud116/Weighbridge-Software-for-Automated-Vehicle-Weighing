package com.example.demo.dto;
import lombok.Data;

import java.util.List;
@Data
public class  TransactionDto {
    private Long id;
    private Long driverId;
    private Long customerId;
    private Long cargoTypeId;
    private Long projectId;
    private String notes;
    private String type;
    private Long netWeight;
    private String projectName;
    private String cargoTypeName;
    private String customerName;
    private String driverName;
    private List<WeighingDetailDto> detailDtos;
    private String userUsername;
    private boolean active;

}
