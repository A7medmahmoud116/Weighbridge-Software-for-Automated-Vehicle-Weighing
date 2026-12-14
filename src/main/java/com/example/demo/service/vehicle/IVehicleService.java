package com.example.demo.service.vehicle;

import com.example.demo.dto.VehicleDto;
import com.example.demo.model.vehicle.Vehicle;
import com.example.demo.request.AddVehicleRequest;
import com.example.demo.request.UpdateVehicleRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IVehicleService {
    Vehicle addVehicle(AddVehicleRequest vehicleRequest);
    Vehicle getVehicleById(Long id);
    List<Vehicle> getVehicleByPlateNumber(String plateNumber);

    @Transactional(readOnly = true)
    List<Vehicle> getVehicleByVehicleCode(String vehicleCode);

    List<Vehicle> getAllVehicles();

    List<Vehicle> getAllActiveVehicles();

    Vehicle updateVehicle(Long id, UpdateVehicleRequest vehicleRequest);
    Vehicle deleteVehicle(Long id);
//    Vehicle deleteVehicleByPlateNumber(String plateNumber);

    List<Vehicle> deleteVehicleByPlateNumber(String plateNumber);

    void inActiveVehicleById(Long id);

//    void inActiveVehicleByPlateNumber(String plateNumber);

    void activeVehicleById(Long id);

//    void activeVehicleByPlateNumber(String plateNumber);

    List<Vehicle> getVehiclesBySupplierName(String supplierName);

    VehicleDto toVehicleDto(Vehicle vehicle);
    List<VehicleDto> convertAllVehiclesToDto(List<Vehicle> vehicles);

    List<VehicleDto> getVehiclesByProjectId(Long projectId);
    VehicleDto assignVehicleToProject(Long vehicleId, Long projectId);
    VehicleDto unassignVehicleFromProject(Long vehicleId);

}
