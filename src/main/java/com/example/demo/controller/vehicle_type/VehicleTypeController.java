package com.example.demo.controller.vehicle_type;

import com.example.demo.dto.VehicleTypeDto;
import com.example.demo.request.AddVehicleTypeRequest;
import com.example.demo.request.UpdateVehicleTypeRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.vehicle_type.IVehicleTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/vehicle-types")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VehicleTypeController {
    private final IVehicleTypeService vehicleTypeService;

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE','REPORTS')")
    public ResponseEntity<ApiResponse> getAllVehicleTypes() {
        List<VehicleTypeDto> dtoList = vehicleTypeService.getAllVehicleTypes();
        return ResponseEntity.ok(new ApiResponse("success", dtoList));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getAllActiveVehicleTypes() {
        List<VehicleTypeDto> dtoList = vehicleTypeService.getAllActiveVehicleTypes();
        return ResponseEntity.ok(new ApiResponse("success", dtoList));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getVehicleTypeById(@PathVariable Long id) {
        VehicleTypeDto dto = vehicleTypeService.getVehicleTypeById(id);
        return ResponseEntity.ok(new ApiResponse("success", dto));
    }

    @GetMapping("/name")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getVehicleTypeByName(@RequestParam String name) {
        VehicleTypeDto dto = vehicleTypeService.getVehicleTypeByName(name);
        return ResponseEntity.ok(new ApiResponse("success", dto));
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ADD')")
    public ResponseEntity<ApiResponse> addVehicleType(@RequestBody AddVehicleTypeRequest request) {
        VehicleTypeDto dto = vehicleTypeService.addVehicleType(request);
        return ResponseEntity.ok(new ApiResponse("Vehicle type added successfully", dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> updateVehicleType(@PathVariable Long id,
                                                         @RequestBody UpdateVehicleTypeRequest request) {
        VehicleTypeDto dto = vehicleTypeService.updateVehicleType(id, request);
        return ResponseEntity.ok(new ApiResponse("Vehicle type updated successfully", dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteVehicleType(@PathVariable Long id) {
        vehicleTypeService.deleteVehicleType(id);
        return ResponseEntity.ok(new ApiResponse("Vehicle type deleted successfully", null));
    }

    @PatchMapping("/inactive/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> inActiveVehicleTypeById(@PathVariable Long id) {
        vehicleTypeService.inActiveVehicleTypeById(id);
        return ResponseEntity.ok(new ApiResponse("Vehicle type inactivated successfully", null));
    }

    @PatchMapping("/active/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> activeVehicleTypeById(@PathVariable Long id) {
        vehicleTypeService.activeVehicleTypeById(id);
        return ResponseEntity.ok(new ApiResponse("Vehicle type activated successfully", null));
    }
}
