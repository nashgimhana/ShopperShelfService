package com.ecommerce.shoppershelfservice.service;

import com.ecommerce.shoppershelfservice.dto.ProductMetadataRequest;

public interface ProductMetadataService {
    void upsertMetadata(ProductMetadataRequest request);
}