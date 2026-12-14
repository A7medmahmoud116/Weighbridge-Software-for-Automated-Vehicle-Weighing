package com.example.demo.controller.camera_settings;

import com.example.demo.dto.CameraSettingsDto;
import com.example.demo.request.UpdateCameraRequest;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.camera.ICameraSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${api.prefix}/camera")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CameraSettingsController {
    private final ICameraSettingsService cameraSettingsService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER','CAMERASETTINGS')")
    public ResponseEntity<ApiResponse> getCameraSettings() {
        CameraSettingsDto cameraSettingsDto = cameraSettingsService.getCameraSettings();
        return ResponseEntity.ok(new ApiResponse("Success!", cameraSettingsDto));
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN','CAMERASETTINGS')")
    public ResponseEntity<ApiResponse> updateCameraSettings(@RequestBody UpdateCameraRequest updateCameraRequest) {
        CameraSettingsDto cameraSettingsDto = cameraSettingsService.updateCameraSettings(updateCameraRequest);
        return ResponseEntity.ok(new ApiResponse("Success!", cameraSettingsDto));
    }
}
