package com.example.demo.service.image;

import com.example.demo.dto.VehicleImageDto;
import com.example.demo.model.vehicle.Vehicle;
import com.example.demo.model.images.VehicleImage;
import com.example.demo.repository.VehicleImageRepository;
import com.example.demo.service.vehicle.IVehicleService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class VehicleImageService extends BaseImageService<VehicleImage>{

    private final IVehicleService vehicleService;
    private final VehicleImageRepository vehicleImageRepository;

    public VehicleImageService(VehicleImageRepository vehicleImageRepository,
                               IVehicleService vehicleService) {
        super(vehicleImageRepository);
        this.vehicleService = vehicleService;
        this.vehicleImageRepository = vehicleImageRepository;
    }

    public List<VehicleImageDto> saveImages(List<MultipartFile> files, Long vehicleId) {
        Vehicle vehicle = vehicleService.getVehicleById(vehicleId);
        List<VehicleImageDto> savedImageDtos = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                VehicleImage image = new VehicleImage();
                image.setFileName(file.getOriginalFilename());
                image.setFileType(file.getContentType());
                image.setImage(new SerialBlob(file.getBytes()));
                image.setVehicle(vehicle);

                VehicleImage savedImage = vehicleImageRepository.save(image);
                savedImage.setDownloadUrl("/api/v1/vehicle/image/download/" + savedImage.getId());
                vehicleImageRepository.save(savedImage);

                VehicleImageDto dto = new VehicleImageDto();
                dto.setId(savedImage.getId());
                dto.setFileName(savedImage.getFileName());
                dto.setDownloadUrl(savedImage.getDownloadUrl());
                savedImageDtos.add(dto);

            } catch (IOException | SQLException e) {
                throw new RuntimeException("Failed to save image: " + e.getMessage());
            }
        }
        return savedImageDtos;
    }

    public List<VehicleImage> getImagesByVehicleId(Long vehicleId) {
        return vehicleImageRepository.findByVehicle_VehicleId(vehicleId);
    }
}
