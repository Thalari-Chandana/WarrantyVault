
package com.warrantyvault.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.warrantyvault.dto.InvoiceResponse;
import com.warrantyvault.entity.Invoice;
import com.warrantyvault.entity.Product;
import com.warrantyvault.repository.InvoiceRepository;
import com.warrantyvault.repository.ProductRepository;
import com.warrantyvault.service.InvoiceService;

@Service
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;

    private final Path uploadDirectory =
            Paths.get("uploads", "invoices").toAbsolutePath().normalize();

    public InvoiceServiceImpl(
            InvoiceRepository invoiceRepository,
            ProductRepository productRepository) {

        this.invoiceRepository = invoiceRepository;
        this.productRepository = productRepository;
    }

    // Upload normal invoice
    @Override
    public InvoiceResponse uploadInvoice(
            Long productId, Long userId, MultipartFile file) {

        Product product = getUserProduct(productId, userId);
        validateFile(file);

        return saveNewDocument(product, file, "INVOICE");
    }

    // Upload or replace warranty copy
    @Override
    public InvoiceResponse uploadWarrantyCopy(
            Long productId, Long userId, MultipartFile file) {

        Product product = getUserProduct(productId, userId);
        validateFile(file);

        Invoice existing = invoiceRepository
                .findByProductIdAndDocumentType(productId, "WARRANTY")
                .orElse(null);

        String oldFilePath = null;

        if (existing != null) {
            oldFilePath = existing.getInvoiceFilePath();
        }

        String originalName = getOriginalFileName(file);
        String storedName = createStoredFileName(originalName);

        try {
            Files.createDirectories(uploadDirectory);

            Path destination = uploadDirectory.resolve(storedName).normalize();

            if (!destination.startsWith(uploadDirectory)) {
                throw new RuntimeException("Invalid file path");
            }

            Files.copy(file.getInputStream(), destination);

            Invoice invoice;

            if (existing == null) {
                invoice = new Invoice();
            } else {
                invoice = existing;
            }

            invoice.setInvoiceFileName(originalName);
            invoice.setInvoiceFilePath(destination.toString());
            invoice.setDocumentType("WARRANTY");
            invoice.setProduct(product);

            Invoice savedInvoice = invoiceRepository.save(invoice);

            // Delete old file only after the new file has been saved.
            if (oldFilePath != null) {
                deletePhysicalFile(oldFilePath);
            }

            return convertToResponse(savedInvoice);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Could not save warranty copy", e);
        }
    }

    // Get warranty copy details
    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getWarrantyCopy(Long productId, Long userId) {

        getUserProduct(productId, userId);

        Invoice invoice = invoiceRepository
                .findByProductIdAndDocumentType(productId, "WARRANTY")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Warranty copy not found"
                ));
        return convertToResponse(invoice);
    }

    // Get actual invoice or warranty file
    @Override
    @Transactional(readOnly = true)
    public Resource getInvoiceFile(
            Long productId, Long documentId, Long userId) {

        getUserProduct(productId, userId);

        Invoice invoice = invoiceRepository.findById(documentId)
                .orElseThrow(() ->
                        new RuntimeException("Document not found"));

        if (!invoice.getProduct().getId().equals(productId)) {
            throw new RuntimeException("Document does not belong to this product");
        }

        if (!invoice.getProduct().getUser().getId().equals(userId)) {
            throw new RuntimeException("You cannot access this document");
        }

        Path filePath = Paths.get(invoice.getInvoiceFilePath())
                .toAbsolutePath().normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            throw new RuntimeException("Invalid document path");
        }

        if (!Files.exists(filePath)) {
            throw new RuntimeException("Document file not found");
        }

        return new FileSystemResource(filePath);
    }

    // Get invoice details
    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoice(Long invoiceId, Long userId) {

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new RuntimeException("Invoice not found"));

        if (!invoice.getProduct().getUser().getId().equals(userId)) {
            throw new RuntimeException("You cannot access this invoice");
        }

        return convertToResponse(invoice);
    }

    // Delete invoice
    @Override
    public void deleteInvoice(Long invoiceId, Long userId) {

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new RuntimeException("Invoice not found"));

        if (!invoice.getProduct().getUser().getId().equals(userId)) {
            throw new RuntimeException("You cannot access this invoice");
        }

        String filePath = invoice.getInvoiceFilePath();

        invoiceRepository.delete(invoice);

        deletePhysicalFile(filePath);
    }

    // Check product ownership
    private Product getUserProduct(Long productId, Long userId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        if (!product.getUser().getId().equals(userId)) {
            throw new RuntimeException("You cannot access this product");
        }

        return product;
    }

    // Validate uploaded file
    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a file");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equals("application/pdf")
                || contentType.equals("image/jpeg")
                || contentType.equals("image/png"))) {

            throw new RuntimeException(
                    "Only PDF, JPG and PNG files are allowed");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException(
                    "Maximum file size is 5 MB");
        }
    }

    private String getOriginalFileName(MultipartFile file) {

        String originalName = file.getOriginalFilename();

        if (originalName == null || originalName.isBlank()) {
            throw new RuntimeException("Invalid file name");
        }

        return Paths.get(originalName).getFileName().toString();
    }

    private String createStoredFileName(String originalName) {

        String extension = originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf("."))
                : "";

        return UUID.randomUUID() + extension;
    }

    // Save a new document
    private InvoiceResponse saveNewDocument(
            Product product, MultipartFile file, String documentType) {

        String originalName = getOriginalFileName(file);
        String storedName = createStoredFileName(originalName);

        try {
            Files.createDirectories(uploadDirectory);

            Path destination = uploadDirectory.resolve(storedName).normalize();

            if (!destination.startsWith(uploadDirectory)) {
                throw new RuntimeException("Invalid file path");
            }

            Files.copy(file.getInputStream(), destination);

            Invoice invoice = new Invoice();
            invoice.setInvoiceFileName(originalName);
            invoice.setInvoiceFilePath(destination.toString());
            invoice.setDocumentType(documentType);
            invoice.setProduct(product);

            return convertToResponse(invoiceRepository.save(invoice));

        } catch (IOException e) {
            throw new RuntimeException("Could not save document", e);
        }
    }

    // Delete physical file
    private void deletePhysicalFile(String filePath) {

        if (filePath == null || filePath.isBlank()) {
            return;
        }

        try {
            Path path = Paths.get(filePath).toAbsolutePath().normalize();

            if (path.startsWith(uploadDirectory) && Files.exists(path)) {
                Files.delete(path);
            }

        } catch (IOException e) {
            throw new RuntimeException("Could not delete document file", e);
        }
    }

    // Convert entity into response
    private InvoiceResponse convertToResponse(Invoice invoice) {

        InvoiceResponse response = new InvoiceResponse();

        response.setId(invoice.getId());
        response.setInvoiceFileName(invoice.getInvoiceFileName());
        response.setInvoiceFilePath(invoice.getInvoiceFilePath());
        response.setUploadedAt(invoice.getUploadedAt());
        response.setDocumentType(invoice.getDocumentType());

        return response;
    }
 // Get purchase invoice for a product
    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getProductInvoice(Long productId, Long userId) {

        getUserProduct(productId, userId);

        Invoice invoice = invoiceRepository
                .findByProductIdAndDocumentType(productId, "INVOICE")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Purchase invoice not found"
                ));

        return convertToResponse(invoice);
    }
}
