package com.example.demo.controller.supplier;

import com.example.demo.dto.SupplierDto;
import com.example.demo.request.SupplierRequest;
import com.example.demo.request.SupplierUpdateRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.supplier.ISupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/suppliers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SupplierController {
    private final ISupplierService supplierService;

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE','REPORTS')")
    public ResponseEntity<ApiResponse> getAllSuppliers() {
        List<SupplierDto> suppliers = supplierService.getAllSuppliers();
        return ResponseEntity.ok(new ApiResponse("Success!", suppliers));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getAllActiveSuppliers() {
        List<SupplierDto> suppliers = supplierService.getAllActiveSuppliers();
        return ResponseEntity.ok(new ApiResponse("Success!", suppliers));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getSupplierById(@PathVariable Long id) {
        SupplierDto supplier = supplierService.getSupplierById(id);
        return ResponseEntity.ok(new ApiResponse("Success!", supplier));
    }

    @GetMapping("/name")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getSupplierByName(@RequestParam String name) {
        SupplierDto supplier = supplierService.getSupplierByName(name);
        return ResponseEntity.ok(new ApiResponse("Success!", supplier));
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ADD')")
    public ResponseEntity<ApiResponse> addSupplier(@RequestBody SupplierRequest request) {
        SupplierDto supplier = supplierService.addSupplier(request);
        return ResponseEntity.ok(new ApiResponse("Supplier added successfully!", supplier));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> updateSupplier(
            @PathVariable Long id,
            @RequestBody SupplierUpdateRequest request) {
        SupplierDto supplier = supplierService.updateSupplier(id, request);
        return ResponseEntity.ok(new ApiResponse("Supplier updated successfully!", supplier));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteSupplier(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
        return ResponseEntity.ok(new ApiResponse("Supplier deleted successfully!", null));
    }

    @PatchMapping("/inactive/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> inActiveSupplierById(@PathVariable Long id) {
        supplierService.inActiveSupplierById(id);
        return ResponseEntity.ok(new ApiResponse("Supplier inactivated successfully!", null));
    }

    @PatchMapping("/active/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> activeSupplierById(@PathVariable Long id) {
        supplierService.activeSupplierById(id);
        return ResponseEntity.ok(new ApiResponse("Supplier activated successfully!", null));
    }
}
