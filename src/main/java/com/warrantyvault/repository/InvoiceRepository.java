
package com.warrantyvault.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.warrantyvault.entity.Invoice;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    List<Invoice> findByProductId(Long productId);

    Optional<Invoice> findByProductIdAndDocumentType(
            Long productId, String documentType);
}
