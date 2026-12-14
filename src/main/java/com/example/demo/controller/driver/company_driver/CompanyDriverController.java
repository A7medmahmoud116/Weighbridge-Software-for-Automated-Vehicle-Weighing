package com.example.demo.controller.driver.company_driver;

import com.example.demo.dto.CompanyDriverDto;
import com.example.demo.request.CompanyDriverRequest;
import com.example.demo.request.CompanyDriverUpdateRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.drivers.company_driver.ICompanyDriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/company-drivers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CompanyDriverController {

    private final ICompanyDriverService companyDriverService;

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE','REPORTS')")
    public ResponseEntity<ApiResponse> getAllCompanyDrivers() {
        List<CompanyDriverDto> drivers = companyDriverService.getAllCompanyDrivers();
        return ResponseEntity.ok(new ApiResponse("Success!", drivers));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getAllActiveCompanyDrivers() {
        List<CompanyDriverDto> drivers = companyDriverService.getAllActiveCompanyDrivers();
        return ResponseEntity.ok(new ApiResponse("Success!", drivers));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getCompanyDriverById(@PathVariable Long id) {
        CompanyDriverDto driver = companyDriverService.getCompanyDriverById(id);
        return ResponseEntity.ok(new ApiResponse("Success!", driver));
    }

    @GetMapping("/name")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getCompanyDriverByName(@RequestParam String name) {
        CompanyDriverDto driver = companyDriverService.getCompanyDriverByName(name);
        return ResponseEntity.ok(new ApiResponse("Success!", driver));
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ADD')")
    public ResponseEntity<ApiResponse> addCompanyDriver(@RequestBody CompanyDriverRequest request) {
        CompanyDriverDto driver = companyDriverService.addCompanyDriver(request);
        return ResponseEntity.ok(new ApiResponse("Company driver added successfully!", driver));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> updateCompanyDriver(
            @PathVariable Long id,
            @RequestBody CompanyDriverUpdateRequest request) {
        CompanyDriverDto driver = companyDriverService.updateCompanyDriver(id, request);
        return ResponseEntity.ok(new ApiResponse("Company driver updated successfully!", driver));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteCompanyDriver(@PathVariable Long id) {
        companyDriverService.deleteCompanyDriver(id);
        return ResponseEntity.ok(new ApiResponse("Company driver deleted successfully!", null));
    }

    @PatchMapping("/inactive/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> inActiveCompanyDriverById(@PathVariable Long id) {
        companyDriverService.inActiveCompanyDriverById(id);
        return ResponseEntity.ok(new ApiResponse("Company driver inactivated successfully!", null));
    }

    @PatchMapping("/active/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> activeCompanyDriverById(@PathVariable Long id) {
        companyDriverService.activeCompanyDriverById(id);
        return ResponseEntity.ok(new ApiResponse("Company driver activated successfully!", null));
    }
}
