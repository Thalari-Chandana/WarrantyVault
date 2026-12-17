
package com.warrantyvault.service;

import java.util.List;

import com.warrantyvault.dto.ProductRequest;
import com.warrantyvault.dto.ProductResponse;

public interface ProductService {

    ProductResponse addProduct(ProductRequest request, Long userId);

    List<ProductResponse> getProductsByUser(Long userId);

    ProductResponse getProductById(Long productId, Long userId);

    ProductResponse updateProduct(Long productId, ProductRequest request, Long userId);

    void deleteProduct(Long productId, Long userId);
}
