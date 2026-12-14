package com.example.demo.dto;

import lombok.Data;


import java.time.LocalDateTime;
@Data

public class WeighingDetailDto {
    private Long id;

    private Long firstWeight;
    private LocalDateTime firstWeightTime;

    private Long secondWeight;
    private LocalDateTime secondWeightTime;

    private VehicleDto vehicle;

}
