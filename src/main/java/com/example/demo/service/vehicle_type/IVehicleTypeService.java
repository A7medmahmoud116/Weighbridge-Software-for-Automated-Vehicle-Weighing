package com.example.demo.service.vehicle_type;

import com.example.demo.dto.VehicleTypeDto;
import com.example.demo.model.vehicle.VehicleType;
import com.example.demo.request.AddVehicleTypeRequest;
import com.example.demo.request.UpdateVehicleTypeRequest;

import java.util.List;

public interface IVehicleTypeService {
    VehicleTypeDto getVehicleTypeById(Long id);
    VehicleTypeDto getVehicleTypeByName(String name);
    List<VehicleTypeDto> getAllVehicleTypes();

    List<VehicleTypeDto> getAllActiveVehicleTypes();

    VehicleTypeDto addVehicleType(AddVehicleTypeRequest request);


    VehicleTypeDto updateVehicleType(Long id, UpdateVehicleTypeRequest request);

    void deleteVehicleType(Long id);

    void inActiveVehicleTypeById(Long id);

    void activeVehicleTypeById(Long id);


    VehicleTypeDto toVehicleTypeDto(VehicleType vehicleType);

    List<VehicleTypeDto> convertAllVehicleTypesToDto(List<VehicleType> vehicleTypes);
}
