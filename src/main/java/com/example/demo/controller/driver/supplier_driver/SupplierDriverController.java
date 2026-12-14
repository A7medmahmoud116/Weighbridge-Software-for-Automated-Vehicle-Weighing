package com.example.demo.controller.driver.supplier_driver;

import com.example.demo.dto.SupplierDriverDto;
import com.example.demo.request.SupplierDriverRequest;
import com.example.demo.request.SupplierDriverUpdateRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.drivers.supplier_driver.ISupplierDriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/supplier-drivers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SupplierDriverController {

    private final ISupplierDriverService supplierDriverService;

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE','REPORTS')")
    public ResponseEntity<ApiResponse> getAllSupplierDrivers() {
        List<SupplierDriverDto> drivers = supplierDriverService.getAllSupplierDrivers();
        return ResponseEntity.ok(new ApiResponse("Success!", drivers));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getAllActiveSupplierDrivers() {
        List<SupplierDriverDto> drivers = supplierDriverService.getAllActiveSupplierDrivers();
        return ResponseEntity.ok(new ApiResponse("Success!", drivers));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getSupplierDriverById(@PathVariable Long id) {
        SupplierDriverDto driver = supplierDriverService.getSupplierDriverById(id);
        return ResponseEntity.ok(new ApiResponse("Success!", driver));
    }

    @GetMapping("/name")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getSupplierDriverByName(@RequestParam String name) {
        SupplierDriverDto driver = supplierDriverService.getSupplierDriverByName(name);
        return ResponseEntity.ok(new ApiResponse("Success!", driver));
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ADD')")
    public ResponseEntity<ApiResponse> addSupplierDriver(@RequestBody SupplierDriverRequest request) {
        SupplierDriverDto driver = supplierDriverService.addSupplierDriver(request);
        return ResponseEntity.ok(new ApiResponse("Supplier driver added successfully!", driver));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> updateSupplierDriver(
            @PathVariable Long id,
            @RequestBody SupplierDriverUpdateRequest request) {
        SupplierDriverDto driver = supplierDriverService.updateSupplierDriver(id, request);
        return ResponseEntity.ok(new ApiResponse("Supplier driver updated successfully!", driver));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteSupplierDriver(@PathVariable Long id) {
        supplierDriverService.deleteSupplierDriver(id);
        return ResponseEntity.ok(new ApiResponse("Supplier driver deleted successfully!", null));
    }

    @PatchMapping("/inactive/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> inActiveSupplierDriverById(@PathVariable Long id) {
        supplierDriverService.inActiveSupplierDriverById(id);
        return ResponseEntity.ok(new ApiResponse("Supplier driver inactivated successfully!", null));
    }

    @PatchMapping("/active/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> activeSupplierDriverById(@PathVariable Long id) {
        supplierDriverService.activeSupplierDriverById(id);
        return ResponseEntity.ok(new ApiResponse("Supplier driver activated successfully!", null));
    }
}
