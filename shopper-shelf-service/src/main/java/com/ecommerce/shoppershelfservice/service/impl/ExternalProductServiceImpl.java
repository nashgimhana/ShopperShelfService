package com.ecommerce.shoppershelfservice.service.impl;

import com.ecommerce.shoppershelfservice.cache.CacheService;
import com.ecommerce.shoppershelfservice.dto.ExternalProductResponse;
import com.ecommerce.shoppershelfservice.dto.ProductResponse;
import com.ecommerce.shoppershelfservice.exception.BadRequestException;
import com.ecommerce.shoppershelfservice.repository.ShopperProductsRepository;
import com.ecommerce.shoppershelfservice.service.ExternalProductService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExternalProductServiceImpl implements ExternalProductService {

    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 100;

    private final ShopperProductsRepository repo;
    private final CacheService cache;

    public ExternalProductServiceImpl(ShopperProductsRepository repo, CacheService cache) {
        this.repo = repo;
        this.cache = cache;
    }

    @Override
    public ExternalProductResponse getProducts(String shopperId, String category, String brand, Integer limit) {

        if (shopperId == null || shopperId.isBlank()) {
            throw new BadRequestException("shopperId is required");
        }

        String normalizedCategory = (category == null || category.isBlank()) ? null : category;
        String normalizedBrand = (brand == null || brand.isBlank()) ? null : brand;

        int max = (limit == null || limit <= 0)
                ? DEFAULT_LIMIT
                : Math.min(limit, MAX_LIMIT);

        List<ProductResponse> cached = cache.getShopperProducts(shopperId, normalizedCategory, normalizedBrand, max);
        if (cached != null) {
            return new ExternalProductResponse(shopperId, cached);
        }

        var rows = repo.findProductsForShopper(shopperId, normalizedCategory, normalizedBrand, max);

        List<ProductResponse> results = rows.stream()
                .map(row -> new ProductResponse(
                        row.get("productId").toString(),
                        row.get("category").toString(),
                        row.get("brand").toString(),
                        Double.valueOf(row.get("relevancyScore").toString())
                ))
                .toList();

        cache.storeShopperProducts(shopperId, normalizedCategory, normalizedBrand, max, results);

        return new ExternalProductResponse(shopperId, results);
    }
}
