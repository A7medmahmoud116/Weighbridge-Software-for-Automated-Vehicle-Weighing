package com.example.demo.controller.pdf;

import com.example.demo.dto.TransactionDto;
import com.example.demo.service.pdf.PdfService;
import com.example.demo.service.weighing_transaction.IWeighingTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpHeaders;
@RestController
@RequestMapping("${api.prefix}/pdf")
@RequiredArgsConstructor
public class PdfController {
    private final PdfService pdfService;
    private final IWeighingTransactionService transactionService;

    @GetMapping(value = "/transaction/{id}/view", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<byte[]> viewTransactionPdf(@PathVariable Long id) {
        try {
            TransactionDto dto = transactionService.getTransactionById(id);
            byte[] pdfBytes = pdfService.generateTransactionPdf(dto);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=transaction_" + id + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping(value = "/transaction/{id}/download", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<byte[]> downloadTransactionPdf(@PathVariable Long id) {
        try {
            TransactionDto dto = transactionService.getTransactionById(id);
            byte[] pdfBytes = pdfService.generateTransactionPdf(dto);

            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transaction_" + id + ".pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
}
