package com.example.demo.service.image;

import com.example.demo.dto.TransactionImageDto;
import com.example.demo.model.WeighingTransaction;
import com.example.demo.model.images.TransactionImage;
import com.example.demo.repository.TransactionImageRepository;
import com.example.demo.service.weighing_transaction.IWeighingTransactionService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.sql.SQLException;

@Service
public class TransactionImageService extends BaseImageService<TransactionImage> {

    private final IWeighingTransactionService transactionService;
    private final TransactionImageRepository transactionImageRepository;

    public TransactionImageService(TransactionImageRepository transactionImageRepository,
                                   IWeighingTransactionService transactionService) {
        super(transactionImageRepository);
        this.transactionService = transactionService;
        this.transactionImageRepository = transactionImageRepository;
    }

    public TransactionImageDto saveImage(MultipartFile file, Long transactionId) {
        WeighingTransaction transaction = transactionService.getTransactionEntityById(transactionId);

        try {
            TransactionImage image = new TransactionImage();
            image.setFileName(file.getOriginalFilename());
            image.setFileType(file.getContentType());
            image.setImage(new SerialBlob(file.getBytes()));
            image.setWeighingTransaction(transaction);

            TransactionImage savedImage = transactionImageRepository.save(image);
            savedImage.setDownloadUrl("/api/v1/transaction/image/download/" + savedImage.getId());
            transactionImageRepository.save(savedImage);

            TransactionImageDto dto = new TransactionImageDto();
            dto.setId(savedImage.getId());
            dto.setFileName(savedImage.getFileName());
            dto.setDownloadUrl(savedImage.getDownloadUrl());

            return dto;

        } catch (IOException | SQLException e) {
            throw new RuntimeException("Failed to save transaction image: " + e.getMessage());
        }
    }

    public TransactionImage getImageByTransactionId(Long transactionId) {
        return transactionImageRepository.findByWeighingTransaction_Id(transactionId)
                .orElseThrow(() -> new RuntimeException("No image found for transaction id: " + transactionId));
    }
}