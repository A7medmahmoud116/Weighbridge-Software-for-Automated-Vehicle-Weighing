package com.example.demo.controller.user;

import com.example.demo.dto.UserDto;
import com.example.demo.request.LoginRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.user.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("${api.prefix}/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final IUserService userService;

    // Add User
    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('ADMIN','USERMANAGEMENT')")
    public ResponseEntity<ApiResponse> addUser(@RequestBody UserDto userDto) {
        UserDto savedUser = userService.AddUser(userDto);
        return ResponseEntity.ok(new ApiResponse("User created successfully", savedUser));
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest loginRequest) {
        String token = userService.login(loginRequest);
        return ResponseEntity.ok(new ApiResponse("Login successful", token));
    }

    // Get user by username
    @GetMapping("/by-username/{username}")
    @PreAuthorize("hasAnyRole('ADMIN','USERMANAGEMENT')")
    public ResponseEntity<ApiResponse> getUser(@PathVariable String username) {
        UserDto user = userService.getUser(username);
        return ResponseEntity.ok(new ApiResponse("User fetched successfully", user));
    }

    // Get user by id
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USERMANAGEMENT')")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable Long id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(new ApiResponse("User fetched successfully", user));
    }

    // Update user
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USERMANAGEMENT')")
    public ResponseEntity<ApiResponse> updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
        UserDto updatedUser = userService.updateUser(id, userDto);
        return ResponseEntity.ok(new ApiResponse("User updated successfully", updatedUser));
    }

    // get all users
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USERMANAGEMENT')")
    public ResponseEntity<ApiResponse> getAllUsers(){
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(new ApiResponse("success", users));
    }

    // Delete user
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USERMANAGEMENT')")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(new ApiResponse("User deleted successfully", null));
    }

    // =================== Role Management Endpoints ===================

    // Add role to user
    @PostMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasAnyRole('ADMIN','ROLES')")
    public ResponseEntity<ApiResponse> addRoleToUser(
            @PathVariable Long userId,
            @PathVariable String roleName) {
        UserDto updatedUser = userService.addRoleToUser(userId, roleName);
        return ResponseEntity.ok(new ApiResponse("Role added successfully to user", updatedUser));
    }

    // Remove role from user
    @DeleteMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasAnyRole('ADMIN','ROLES')")
    public ResponseEntity<ApiResponse> removeRoleFromUser(
            @PathVariable Long userId,
            @PathVariable String roleName) {
        UserDto updatedUser = userService.removeRoleFromUser(userId, roleName);
        return ResponseEntity.ok(new ApiResponse("Role removed successfully from user", updatedUser));
    }

    // Get user roles
    @GetMapping("/{userId}/roles")
    @PreAuthorize("hasAnyRole('ADMIN','ROLES')")
    public ResponseEntity<ApiResponse> getUserRoles(@PathVariable Long userId) {
        Set<String> roles = userService.getUserRoles(userId);
        return ResponseEntity.ok(new ApiResponse("User roles fetched successfully", roles));
    }

    // Deactivate user (soft delete)
    @DeleteMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN','USERMANAGEMENT')")
    public ResponseEntity<ApiResponse> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok(new ApiResponse("User deactivated successfully (soft delete)", null));
    }

    // Activate user
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN','USERMANAGEMENT')")
    public ResponseEntity<ApiResponse> activateUser(@PathVariable Long id) {
        userService.activateUser(id);
        return ResponseEntity.ok(new ApiResponse("User activated successfully", null));
    }

    // Get all active users
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','USERMANAGEMENT')")
    public ResponseEntity<ApiResponse> getActiveUsers() {
        return ResponseEntity.ok(new ApiResponse("Active users fetched successfully", userService.getAllActiveUsers()));
    }

    // Get all inactive users
    @GetMapping("/inactive")
    @PreAuthorize("hasAnyRole('ADMIN','USERMANAGEMENT')")
    public ResponseEntity<ApiResponse> getInactiveUsers() {
        return ResponseEntity.ok(new ApiResponse("Inactive users fetched successfully", userService.getAllInactiveUsers()));
    }
}