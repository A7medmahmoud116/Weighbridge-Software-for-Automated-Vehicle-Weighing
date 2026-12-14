package com.example.demo.service.image;

import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.images.Image;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.sql.SQLException;

@RequiredArgsConstructor
@Service
public abstract class BaseImageService <T extends Image>{

    protected final JpaRepository<T, Long> repository;

    public T getImageById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Image with id: " + id + " not found"));
    }

    public void deleteImageById(Long id) {
        repository.findById(id)
                .ifPresentOrElse(repository::delete,
                        () -> { throw new ResourceNotFoundException("Image with id: " + id + " not found"); });
    }

    public T updateImage(MultipartFile file, Long imageId) {
        T image = getImageById(imageId);
        try {
            image.setFileName(file.getOriginalFilename());
            image.setFileType(file.getContentType());
            image.setImage(new SerialBlob(file.getBytes()));
            return repository.save(image);
        } catch (IOException | SQLException e) {
            throw new RuntimeException("Failed to update image: " + e.getMessage());
        }
    }
}
