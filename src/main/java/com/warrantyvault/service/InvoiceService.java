
package com.warrantyvault.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.warrantyvault.dto.InvoiceResponse;

public interface InvoiceService {

    InvoiceResponse uploadInvoice(
            Long productId,
            Long userId,
            MultipartFile file);

    InvoiceResponse uploadWarrantyCopy(
            Long productId,
            Long userId,
            MultipartFile file);

    InvoiceResponse getWarrantyCopy(
            Long productId,
            Long userId);

    Resource getInvoiceFile(
            Long productId,
            Long documentId,
            Long userId);

    void deleteInvoice(
            Long invoiceId,
            Long userId);

	InvoiceResponse getInvoice(Long invoiceId, Long userId);
	InvoiceResponse getProductInvoice(Long productId, Long userId);
}
