package com.example.demo.controller.image;

import com.example.demo.dto.VehicleImageDto;
import com.example.demo.model.images.VehicleImage;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.image.VehicleImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("${api.prefix}/vehicle/image")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VehicleImageController {
    private final VehicleImageService vehicleImageService;

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ApiResponse> saveImages(@RequestParam List<MultipartFile> files,
                                                  @RequestParam Long vehicleId) {
        List<VehicleImageDto> imageDtos = vehicleImageService.saveImages(files, vehicleId);
        return ResponseEntity.ok(new ApiResponse("Upload success!", imageDtos));
    }

    @GetMapping("/download/{imageId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Resource> downloadImage(@PathVariable Long imageId) throws SQLException {
        VehicleImage image = vehicleImageService.getImageById(imageId);
        ByteArrayResource resource = new ByteArrayResource(
                image.getImage().getBytes(1, (int) image.getImage().length())
        );

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + image.getFileName() + "\"")
                .body(resource);
    }

    @PutMapping("/update/{imageId}")
    @PreAuthorize("hasAnyRole('ADMIN','UPDATE')")
    public ResponseEntity<ApiResponse> updateImage(@PathVariable Long imageId,
                                                   @RequestParam MultipartFile file) {
        vehicleImageService.updateImage(file, imageId);
        return ResponseEntity.ok(new ApiResponse("Update success!", null));
    }

    @DeleteMapping("/delete/{imageId}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteImage(@PathVariable Long imageId) {
        vehicleImageService.deleteImageById(imageId);
        return ResponseEntity.ok(new ApiResponse("Delete success!", null));
    }

    @GetMapping("/{vehicleId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getImagesByVehicleId(@PathVariable Long vehicleId) {
        List<VehicleImage> images = vehicleImageService.getImagesByVehicleId(vehicleId);
        return ResponseEntity.ok(new ApiResponse("success", images));
    }
}
