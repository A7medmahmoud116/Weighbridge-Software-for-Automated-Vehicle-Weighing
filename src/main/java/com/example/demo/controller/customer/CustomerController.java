package com.example.demo.controller.customer;

import com.example.demo.dto.CustomerDto;
import com.example.demo.request.CustomerRequest;
import com.example.demo.request.CustomerUpdateRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.customer.ICustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/customers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CustomerController {

    private final ICustomerService customerService;

    @GetMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','REPORTS','ACTIVE')")
    public ResponseEntity<ApiResponse> getAllCustomers() {
        List<CustomerDto> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(new ApiResponse("Success!", customers));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getAllActiveCustomers() {
        List<CustomerDto> customers = customerService.getAllActiveCustomers();
        return ResponseEntity.ok(new ApiResponse("Success!", customers));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getCustomerById(@PathVariable Long id) {
        CustomerDto customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(new ApiResponse("Success!", customer));
    }

    @GetMapping("/name")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getCustomerByName(@RequestParam String name) {
        CustomerDto customer = customerService.getCustomerByName(name);
        return ResponseEntity.ok(new ApiResponse("Success!", customer));
    }

    @PostMapping("")
    @PreAuthorize("hasAnyRole('ADMIN','ADD')")
    public ResponseEntity<ApiResponse> addCustomer(@RequestBody CustomerRequest request) {
        CustomerDto customer = customerService.addCustomer(request);
        return ResponseEntity.ok(new ApiResponse("Customer added successfully!", customer));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> updateCustomer(
            @PathVariable Long id,
            @RequestBody CustomerUpdateRequest request) {
        CustomerDto customer = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(new ApiResponse("Customer updated successfully!", customer));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok(new ApiResponse("Customer deleted successfully!", null));
    }

    @PatchMapping("/inactive/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> inActiveCustomerById(@PathVariable Long id) {
        customerService.inActiveCustomerById(id);
        return ResponseEntity.ok(new ApiResponse("Customer inactivated successfully!", null));
    }

    @PatchMapping("/active/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACTIVE')")
    public ResponseEntity<ApiResponse> activeCustomerById(@PathVariable Long id) {
        customerService.activeCustomerById(id);
        return ResponseEntity.ok(new ApiResponse("Customer activated successfully!", null));
    }
}
