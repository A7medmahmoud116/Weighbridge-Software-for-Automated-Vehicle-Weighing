package com.example.demo.service.cargo_type;
import com.example.demo.dto.CargoTypeDto;
import com.example.demo.model.CargoType;
import com.example.demo.request.CargoTypeRequest;
import com.example.demo.request.CargoTypeUpdateRequest;

import java.util.List;

public interface ICargoTypeService {
    CargoTypeDto addCargoType(CargoTypeRequest request);

    CargoTypeDto getCargoTypeById(Long id);

    CargoTypeDto getCargoTypeByName(String name);

    List<CargoTypeDto> getAllCargoTypes();

    List<CargoTypeDto> getAllActiveCargoTypes();

    CargoTypeDto updateCargoType(Long id, CargoTypeUpdateRequest request);

    void deleteCargoType(Long id);

    void inActiveCargoTypeById(Long id);

    void activeCargoTypeById(Long id);

    CargoTypeDto toCargoTypeDto(CargoType cargoType);

    List<CargoTypeDto> convertAllCargoTypesToDto(List<CargoType> cargoTypes);
}