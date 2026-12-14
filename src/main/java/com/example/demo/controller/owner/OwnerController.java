package com.example.demo.controller.owner;

import com.example.demo.dto.OwnerDto;
import com.example.demo.request.AddOwnerRequest;
import com.example.demo.request.UpdateOwnerRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.owner.IOwnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/owners")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OwnerController {

    private final IOwnerService ownerService;

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE','REPORTS')")
    public ResponseEntity<ApiResponse> getAllOwners() {
        List<OwnerDto> owners = ownerService.getAllOwners();
        return ResponseEntity.ok(new ApiResponse("Success!", owners));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getAllActiveOwners() {
        List<OwnerDto> owners = ownerService.getAllActiveOwners();
        return ResponseEntity.ok(new ApiResponse("Success!", owners));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getOwnerById(@PathVariable Long id) {
        OwnerDto owner = ownerService.getOwnerById(id);
        return ResponseEntity.ok(new ApiResponse("Success!", owner));
    }

    @GetMapping("/name")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getOwnerByName(@RequestParam String name) {
        OwnerDto owner = ownerService.getOwnerByName(name);
        return ResponseEntity.ok(new ApiResponse("Success!", owner));
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ADD')")
    public ResponseEntity<ApiResponse> addOwner(@RequestBody AddOwnerRequest request) {
        OwnerDto owner = ownerService.addOwner(request);
        return ResponseEntity.ok(new ApiResponse("Owner added successfully!", owner));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> updateOwner(
            @PathVariable Long id,
            @RequestBody UpdateOwnerRequest request) {
        OwnerDto owner = ownerService.updateOwner(id, request);
        return ResponseEntity.ok(new ApiResponse("Owner updated successfully!", owner));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteOwner(@PathVariable Long id) {
        ownerService.deleteOwner(id);
        return ResponseEntity.ok(new ApiResponse("Owner deleted successfully!", null));
    }

    @PatchMapping("/inactive/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> inActiveOwnerById(@PathVariable Long id) {
        ownerService.inActiveOwnerById(id);
        return ResponseEntity.ok(new ApiResponse("Owner inactivated successfully!", null));
    }

    @PatchMapping("/active/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> activeOwnerById(@PathVariable Long id) {
        ownerService.activeOwnerById(id);
        return ResponseEntity.ok(new ApiResponse("Owner activated successfully!", null));
    }
}
