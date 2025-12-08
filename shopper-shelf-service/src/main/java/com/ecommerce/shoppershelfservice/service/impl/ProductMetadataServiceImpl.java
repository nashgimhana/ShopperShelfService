package com.ecommerce.shoppershelfservice.service.impl;

import com.ecommerce.shoppershelfservice.dto.ProductMetadataRequest;
import com.ecommerce.shoppershelfservice.entity.ProductMetadata;
import com.ecommerce.shoppershelfservice.exception.BadRequestException;
import com.ecommerce.shoppershelfservice.repository.ProductMetadataRepository;
import com.ecommerce.shoppershelfservice.service.ProductMetadataService;
import org.springframework.stereotype.Service;

@Service
public class ProductMetadataServiceImpl implements ProductMetadataService {

    private final ProductMetadataRepository repo;

    public ProductMetadataServiceImpl(ProductMetadataRepository repo) {
        this.repo = repo;
    }

    @Override
    public void upsertMetadata(ProductMetadataRequest request) {

        if (request.getProductId() == null || request.getProductId().isBlank()) {
            throw new BadRequestException("productId is required");
        }

        if (request.getCategory() == null || request.getCategory().isBlank()) {
            throw new BadRequestException("category is required");
        }

        if (request.getBrand() == null || request.getBrand().isBlank()) {
            throw new BadRequestException("brand is required");
        }

        ProductMetadata product = new ProductMetadata(
                request.getProductId(),
                request.getCategory(),
                request.getBrand()
        );

        repo.save(product);
    }
}
