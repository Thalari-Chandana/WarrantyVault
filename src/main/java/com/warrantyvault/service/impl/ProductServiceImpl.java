
package com.warrantyvault.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.warrantyvault.dto.ProductRequest;
import com.warrantyvault.dto.ProductResponse;
import com.warrantyvault.entity.Product;
import com.warrantyvault.entity.User;
import com.warrantyvault.repository.ProductRepository;
import com.warrantyvault.repository.UserRepository;
import com.warrantyvault.service.ProductService;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductServiceImpl(
            ProductRepository productRepository,
            UserRepository userRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ProductResponse addProduct(ProductRequest request, Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = new Product();

        product.setProductName(request.getProductName());
        product.setBrand(request.getBrand());
        product.setModelNumber(request.getModelNumber());
        product.setPurchaseDate(request.getPurchaseDate());
        product.setPurchasePrice(request.getPurchasePrice());
        product.setWarrantyDurationMonths(
                request.getWarrantyDurationMonths());
        product.setDescription(request.getDescription());

        LocalDate expiryDate = request.getPurchaseDate()
                .plusMonths(request.getWarrantyDurationMonths());

        product.setWarrantyExpiryDate(expiryDate);
        product.setUser(user);

        Product savedProduct = productRepository.save(product);

        return convertToResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByUser(Long userId) {

        return productRepository.findByUserId(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId, Long userId) {

        Product product = getOwnedProduct(productId, userId);

        return convertToResponse(product);
    }

    @Override
    public ProductResponse updateProduct(
            Long productId,
            ProductRequest request,
            Long userId) {

        Product product = getOwnedProduct(productId, userId);

        product.setProductName(request.getProductName());
        product.setBrand(request.getBrand());
        product.setModelNumber(request.getModelNumber());
        product.setPurchaseDate(request.getPurchaseDate());
        product.setPurchasePrice(request.getPurchasePrice());
        product.setWarrantyDurationMonths(
                request.getWarrantyDurationMonths());
        product.setDescription(request.getDescription());

        LocalDate expiryDate = request.getPurchaseDate()
                .plusMonths(request.getWarrantyDurationMonths());

        product.setWarrantyExpiryDate(expiryDate);

        return convertToResponse(productRepository.save(product));
    }

    @Override
    public void deleteProduct(Long productId, Long userId) {

        Product product = getOwnedProduct(productId, userId);

        productRepository.delete(product);
    }

    private Product getOwnedProduct(Long productId, Long userId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getUser().getId().equals(userId)) {
            throw new RuntimeException("You cannot access this product");
        }

        return product;
    }

    private ProductResponse convertToResponse(Product product) {

        ProductResponse response = new ProductResponse();

        response.setId(product.getId());
        response.setProductName(product.getProductName());
        response.setBrand(product.getBrand());
        response.setModelNumber(product.getModelNumber());
        response.setPurchaseDate(product.getPurchaseDate());
        response.setPurchasePrice(product.getPurchasePrice());
        response.setWarrantyDurationMonths(
                product.getWarrantyDurationMonths());
        response.setWarrantyExpiryDate(product.getWarrantyExpiryDate());
        response.setDescription(product.getDescription());

        return response;
    }
}
