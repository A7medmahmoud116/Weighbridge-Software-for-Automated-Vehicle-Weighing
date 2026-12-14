package com.example.demo.service.camera;

import com.example.demo.dto.CameraSettingsDto;
import com.example.demo.request.UpdateCameraRequest;

public interface ICameraSettingsService {
    CameraSettingsDto getCameraSettings();
    CameraSettingsDto updateCameraSettings(UpdateCameraRequest cameraSettingsDto);
}
