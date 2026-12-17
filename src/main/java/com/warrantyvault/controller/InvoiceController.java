
package com.warrantyvault.controller;

import java.net.MalformedURLException;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.warrantyvault.dto.InvoiceResponse;
import com.warrantyvault.entity.User;
import com.warrantyvault.repository.UserRepository;
import com.warrantyvault.service.InvoiceService;

@RestController
@RequestMapping("/api/products/{productId}/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final UserRepository userRepository;

    public InvoiceController(
            InvoiceService invoiceService,
            UserRepository userRepository) {
        this.invoiceService = invoiceService;
        this.userRepository = userRepository;
    }

    // Get logged-in user's ID using their email
    private Long getLoggedInUserId(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return user.getId();
    }

    // Upload invoice
    @PostMapping
    public ResponseEntity<InvoiceResponse> uploadInvoice(
            @PathVariable Long productId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        InvoiceResponse response =
                invoiceService.uploadInvoice(productId, userId, file);

        return ResponseEntity.ok(response);
    }

    // Get invoice details
    @GetMapping("/{invoiceId}")
    public ResponseEntity<InvoiceResponse> getInvoice(
            @PathVariable Long productId,
            @PathVariable Long invoiceId,
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                invoiceService.getInvoice(invoiceId, userId));
    }

    // Delete invoice
    @DeleteMapping("/{invoiceId}")
    public ResponseEntity<String> deleteInvoice(
            @PathVariable Long productId,
            @PathVariable Long invoiceId,
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        invoiceService.deleteInvoice(invoiceId, userId);

        return ResponseEntity.ok("Invoice deleted successfully");
    }

    // Upload or replace warranty copy
    @PostMapping("/warranty")
    public ResponseEntity<InvoiceResponse> uploadWarrantyCopy(
            @PathVariable Long productId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        InvoiceResponse response =
                invoiceService.uploadWarrantyCopy(productId, userId, file);

        return ResponseEntity.ok(response);
    }

    // Get warranty copy details
    @GetMapping("/warranty")
    public ResponseEntity<InvoiceResponse> getWarrantyCopy(
            @PathVariable Long productId,
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                invoiceService.getWarrantyCopy(productId, userId));
    }

    // View or download warranty document
    @GetMapping("/warranty/file")
    public ResponseEntity<Resource> viewWarrantyCopy(
            @PathVariable Long productId,
            Authentication authentication)
            throws MalformedURLException {

        Long userId = getLoggedInUserId(authentication);

        InvoiceResponse document =
                invoiceService.getWarrantyCopy(productId, userId);

        Resource file = invoiceService.getInvoiceFile(
                productId, document.getId(), userId);

        String fileName = document.getInvoiceFileName();

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;

        if (fileName != null) {
            String lowerName = fileName.toLowerCase();

            if (lowerName.endsWith(".pdf")) {
                mediaType = MediaType.APPLICATION_PDF;
            } else if (lowerName.endsWith(".jpg")
                    || lowerName.endsWith(".jpeg")) {
                mediaType = MediaType.IMAGE_JPEG;
            } else if (lowerName.endsWith(".png")) {
                mediaType = MediaType.IMAGE_PNG;
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(fileName)
                                .build()
                                .toString())
                .body(file);
    }
 // View or download purchase invoice
    @GetMapping("/{invoiceId}/file")
    public ResponseEntity<Resource> viewInvoice(
            @PathVariable Long productId,
            @PathVariable Long invoiceId,
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        InvoiceResponse document = invoiceService.getInvoice(invoiceId, userId);

        Resource file = invoiceService.getInvoiceFile(
                productId, invoiceId, userId);

        String fileName = document.getInvoiceFileName();

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;

        if (fileName != null) {
            String lowerName = fileName.toLowerCase();

            if (lowerName.endsWith(".pdf")) {
                mediaType = MediaType.APPLICATION_PDF;
            } else if (lowerName.endsWith(".jpg")
                    || lowerName.endsWith(".jpeg")) {
                mediaType = MediaType.IMAGE_JPEG;
            } else if (lowerName.endsWith(".png")) {
                mediaType = MediaType.IMAGE_PNG;
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(fileName)
                                .build()
                                .toString())
                .body(file);
    }
 // Get purchase invoice details for a product
    @GetMapping("/current")
    public ResponseEntity<InvoiceResponse> getProductInvoice(
            @PathVariable Long productId,
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                invoiceService.getProductInvoice(productId, userId)
        );
    }
}
