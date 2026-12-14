package com.example.demo.controller.cargo_type;

import com.example.demo.dto.CargoTypeDto;
import com.example.demo.request.CargoTypeRequest;
import com.example.demo.request.CargoTypeUpdateRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.cargo_type.ICargoTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/cargo-types")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CargoTypeController {

    private final ICargoTypeService cargoTypeService;

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE','REPORTS')")
    public ResponseEntity<ApiResponse> getAllCargoTypes() {
        List<CargoTypeDto> cargoTypes = cargoTypeService.getAllCargoTypes();
        return ResponseEntity.ok(new ApiResponse("Success!", cargoTypes));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getAllActiveCargoTypes() {
        List<CargoTypeDto> cargoTypes = cargoTypeService.getAllActiveCargoTypes();
        return ResponseEntity.ok(new ApiResponse("Success!", cargoTypes));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getCargoTypeById(@PathVariable Long id) {
        CargoTypeDto cargoType = cargoTypeService.getCargoTypeById(id);
        return ResponseEntity.ok(new ApiResponse("Success!", cargoType));
    }

    @GetMapping("/name")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getCargoTypeByName(@RequestParam String name) {
        CargoTypeDto cargoType = cargoTypeService.getCargoTypeByName(name);
        return ResponseEntity.ok(new ApiResponse("Success!", cargoType));
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ADD')")
    public ResponseEntity<ApiResponse> addCargoType(@RequestBody CargoTypeRequest request) {
        CargoTypeDto cargoType = cargoTypeService.addCargoType(request);
        return ResponseEntity.ok(new ApiResponse("Cargo type added successfully!", cargoType));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> updateCargoType(
            @PathVariable Long id,
            @RequestBody CargoTypeUpdateRequest request) {
        CargoTypeDto cargoType = cargoTypeService.updateCargoType(id, request);
        return ResponseEntity.ok(new ApiResponse("Cargo type updated successfully!", cargoType));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteCargoType(@PathVariable Long id) {
        cargoTypeService.deleteCargoType(id);
        return ResponseEntity.ok(new ApiResponse("Cargo type deleted successfully!", null));
    }

    @PatchMapping("/inactive/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> inActiveCargoTypeById(@PathVariable Long id) {
        cargoTypeService.inActiveCargoTypeById(id);
        return ResponseEntity.ok(new ApiResponse("Cargo type inactivated successfully!", null));
    }

    @PatchMapping("/active/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> activeCargoTypeById(@PathVariable Long id) {
        cargoTypeService.activeCargoTypeById(id);
        return ResponseEntity.ok(new ApiResponse("Cargo type activated successfully!", null));
    }
}
