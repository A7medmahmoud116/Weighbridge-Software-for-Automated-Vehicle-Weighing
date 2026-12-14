package com.example.demo.controller.image;
import com.example.demo.dto.TransactionImageDto;
import com.example.demo.model.images.TransactionImage;
import com.example.demo.response.ApiResponse;
import com.example.demo.service.image.TransactionImageService;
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

@RestController
@RequestMapping("${api.prefix}/transaction/image")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TransactionImageController {

    private final TransactionImageService transactionImageService;

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<ApiResponse> saveImage(@RequestParam MultipartFile file,
                                                 @RequestParam Long transactionId) {
        TransactionImageDto imageDto = transactionImageService.saveImage(file, transactionId);
        return ResponseEntity.ok(new ApiResponse("Upload success!", imageDto));
    }

    @GetMapping("/download/{imageId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Resource> downloadImage(@PathVariable Long imageId) throws SQLException {
        TransactionImage image = transactionImageService.getImageById(imageId);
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
        transactionImageService.updateImage(file, imageId);
        return ResponseEntity.ok(new ApiResponse("Update success!", null));
    }

    @DeleteMapping("/delete/{imageId}")
    @PreAuthorize("hasAnyRole('ADMIN','DELETE')")
    public ResponseEntity<ApiResponse> deleteImage(@PathVariable Long imageId) {
        transactionImageService.deleteImageById(imageId);
        return ResponseEntity.ok(new ApiResponse("Delete success!", null));
    }

    @GetMapping("/{transactionId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','REPORTS')")
    public ResponseEntity<ApiResponse> getImageByTransactionId(@PathVariable Long transactionId) {
        TransactionImage image = transactionImageService.getImageByTransactionId(transactionId);
        return ResponseEntity.ok(new ApiResponse("success", image));
    }
}