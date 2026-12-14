package com.example.demo.controller.vehicle;

import lombok.RequiredArgsConstructor;

import com.example.demo.dto.VehicleDto;
import com.example.demo.model.vehicle.Vehicle;
import com.example.demo.request.AddVehicleRequest;
import com.example.demo.request.UpdateVehicleRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.vehicle.IVehicleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/vehicles")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VehicleController {
    private final IVehicleService vehicleService;

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE','REPORTS')")
    public ResponseEntity<ApiResponse> getAllVehicles() {
        List<Vehicle> vehicles = vehicleService.getAllVehicles();
        List<VehicleDto> vehicleDtos = vehicleService.convertAllVehiclesToDto(vehicles);
        return ResponseEntity.ok(new ApiResponse("success", vehicleDtos));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getAllActiveVehicles() {
        List<Vehicle> vehicles = vehicleService.getAllActiveVehicles();
        List<VehicleDto> vehicleDtos = vehicleService.convertAllVehiclesToDto(vehicles);
        return ResponseEntity.ok(new ApiResponse("success", vehicleDtos));
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ADD')")
    public ResponseEntity<ApiResponse> addVehicle(@RequestBody AddVehicleRequest request) {
        Vehicle savedVehicle = vehicleService.addVehicle(request);
        VehicleDto vehicleDto = vehicleService.toVehicleDto(savedVehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("Vehicle added successfully", vehicleDto));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getVehicleById(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        VehicleDto vehicleDto = vehicleService.toVehicleDto(vehicle);
        return ResponseEntity.ok(new ApiResponse("success", vehicleDto));
    }

    @GetMapping("/plate")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getVehicleByPlateNumber(@RequestParam String plateNumber) {
        List<Vehicle> vehicle = vehicleService.getVehicleByPlateNumber(plateNumber);
        List<VehicleDto> vehicleDto = vehicleService.convertAllVehiclesToDto(vehicle);
        return ResponseEntity.ok(new ApiResponse("success", vehicleDto));
    }

    @GetMapping("/code")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getVehicleByVehicleCode(@RequestParam String vehicleCode) {
        List<Vehicle> vehicle = vehicleService.getVehicleByVehicleCode(vehicleCode);
        List<VehicleDto> vehicleDto = vehicleService.convertAllVehiclesToDto(vehicle);
        return ResponseEntity.ok(new ApiResponse("success", vehicleDto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> updateVehicle(@PathVariable Long id,
                                                     @RequestBody UpdateVehicleRequest request) {
        Vehicle updatedVehicle = vehicleService.updateVehicle(id, request);
        VehicleDto vehicleDto = vehicleService.toVehicleDto(updatedVehicle);
        return ResponseEntity.ok(new ApiResponse("Vehicle updated successfully", vehicleDto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteVehicle(@PathVariable Long id) {
        Vehicle deletedVehicle = vehicleService.deleteVehicle(id);
        VehicleDto vehicleDto = vehicleService.toVehicleDto(deletedVehicle);
        return ResponseEntity.ok(new ApiResponse("Vehicle deleted successfully", vehicleDto));
    }

    @DeleteMapping("/plate")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteVehicleByPlateNumber(@RequestParam String plateNumber) {
        List<Vehicle> deletedVehicle = vehicleService.deleteVehicleByPlateNumber(plateNumber);
        List<VehicleDto> vehicleDto = vehicleService.convertAllVehiclesToDto(deletedVehicle);
        return ResponseEntity.ok(new ApiResponse("Vehicles deleted successfully", vehicleDto));
    }

    @GetMapping("/supplier")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getVehiclesBySupplierName(@RequestParam String supplierName) {
        List<Vehicle> vehicles = vehicleService.getVehiclesBySupplierName(supplierName);
        List<VehicleDto> vehicleDtos = vehicleService.convertAllVehiclesToDto(vehicles);
        return ResponseEntity.ok(new ApiResponse("success", vehicleDtos));
    }

    @PatchMapping("/inactive/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> inActiveVehicleById(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.getVehicleById(id);
        vehicleService.inActiveVehicleById(id);
        VehicleDto vehicleDto = vehicleService.toVehicleDto(vehicle);
        return ResponseEntity.ok(new ApiResponse("Vehicle inactivated successfully", vehicleDto));
    }

    //    @PatchMapping("/inactive/plate")
//    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
//    public ResponseEntity<ApiResponse> inActiveVehicleByPlateNumber(@RequestParam String plateNumber) {
//        Vehicle vehicle = vehicleService.getVehicleByPlateNumber(plateNumber);
//        vehicleService.inActiveVehicleByPlateNumber(plateNumber);
//        VehicleDto vehicleDto = vehicleService.toVehicleDto(vehicle);
//        return ResponseEntity.ok(new ApiResponse("Vehicle inactivated successfully", vehicleDto));
//    }
    @PatchMapping("/active/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> activeVehicleById(@PathVariable Long id) {
        vehicleService.activeVehicleById(id);
        Vehicle vehicle = vehicleService.getVehicleById(id);
        VehicleDto vehicleDto = vehicleService.toVehicleDto(vehicle);
        return ResponseEntity.ok(new ApiResponse("Vehicle activated successfully", vehicleDto));
    }

    //    @PatchMapping("/active/plate")
//    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
//    public ResponseEntity<ApiResponse> activeVehicleByPlateNumber(@RequestParam String plateNumber) {
//        Vehicle vehicle = vehicleService.getVehicleByPlateNumber(plateNumber);
//        vehicleService.activeVehicleByPlateNumber(plateNumber);
//        VehicleDto vehicleDto = vehicleService.toVehicleDto(vehicle);
//        return ResponseEntity.ok(new ApiResponse("Vehicle activated successfully", vehicleDto));
//    }
    @GetMapping("/project/{projectId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getVehiclesByProjectId(@PathVariable Long projectId) {
        List<VehicleDto> vehicles = vehicleService.getVehiclesByProjectId(projectId);
        return ResponseEntity.ok(new ApiResponse("success", vehicles));
    }

    @PatchMapping("/{vehicleId}/assign/{projectId}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> assignVehicleToProject(@PathVariable Long vehicleId,
                                                              @PathVariable Long projectId) {
        VehicleDto vehicleDto = vehicleService.assignVehicleToProject(vehicleId, projectId);
        return ResponseEntity.ok(new ApiResponse("Vehicle assigned to project successfully", vehicleDto));
    }
}