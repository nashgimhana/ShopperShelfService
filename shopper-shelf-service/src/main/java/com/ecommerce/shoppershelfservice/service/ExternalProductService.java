package com.ecommerce.shoppershelfservice.service;

import com.ecommerce.shoppershelfservice.dto.ExternalProductResponse;

public interface ExternalProductService {
    ExternalProductResponse getProducts(String shopperId, String category, String brand, Integer limit);
}
