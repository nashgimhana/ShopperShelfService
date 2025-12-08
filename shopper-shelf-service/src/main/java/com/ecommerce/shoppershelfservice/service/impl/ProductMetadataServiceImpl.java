package com.ecommerce.shoppershelfservice.service.impl;

import com.ecommerce.shoppershelfservice.dto.ProductMetadataRequest;
import com.ecommerce.shoppershelfservice.entity.ProductMetadata;
import com.ecommerce.shoppershelfservice.exception.BadRequestException;
import com.ecommerce.shoppershelfservice.repository.ProductMetadataRepository;
import com.ecommerce.shoppershelfservice.service.ProductMetadataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProductMetadataServiceImpl implements ProductMetadataService {

    private final ProductMetadataRepository repo;

    public ProductMetadataServiceImpl(ProductMetadataRepository repo) {
        this.repo = repo;
    }

    @Override
    public void upsertMetadata(ProductMetadataRequest request) {

        if (request.getProductId() == null || request.getProductId().isBlank()) {
            log.error("Product metadata update failed: productId is required");
            throw new BadRequestException("productId is required");
        }

        if (request.getCategory() == null || request.getCategory().isBlank()) {
            log.error("Product metadata update failed: category is required");
            throw new BadRequestException("category is required");
        }

        if (request.getBrand() == null || request.getBrand().isBlank()) {
            log.error("Product metadata update failed: brand is required");
            throw new BadRequestException("brand is required");
        }

        ProductMetadata product = new ProductMetadata(
                request.getProductId(),
                request.getCategory(),
                request.getBrand()
        );

        repo.save(product);
        log.debug("Product metadata updated successfully");
    }
}
