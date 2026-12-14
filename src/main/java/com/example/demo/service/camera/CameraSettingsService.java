package com.example.demo.service.camera;

import com.example.demo.dto.CameraSettingsDto;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.CameraSettings;
import com.example.demo.repository.CameraSettingsRepository;
import com.example.demo.request.UpdateCameraRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CameraSettingsService implements ICameraSettingsService{
    private final CameraSettingsRepository cameraSettingsRepository;
    private final ModelMapper modelMapper;
    @Override
    public CameraSettingsDto getCameraSettings() {
        CameraSettings cameraSettings = cameraSettingsRepository.findById(1L)
                .orElseThrow(() -> new ResourceNotFoundException("CameraSettings not found"));
        return modelMapper.map(cameraSettings, CameraSettingsDto.class);
    }
    @Override
    public CameraSettingsDto updateCameraSettings(UpdateCameraRequest cameraSettingsDto) {
        CameraSettings cameraSettings = cameraSettingsRepository.findById(1L)
                .orElseThrow(() -> new ResourceNotFoundException("CameraSettings not found"));
        cameraSettings.setIp(cameraSettingsDto.getIp());
        cameraSettings.setUsername(cameraSettingsDto.getUsername());
        cameraSettings.setPassword(cameraSettingsDto.getPassword());
        cameraSettingsRepository.save(cameraSettings);
        return modelMapper.map(cameraSettings, CameraSettingsDto.class);
    }
}
