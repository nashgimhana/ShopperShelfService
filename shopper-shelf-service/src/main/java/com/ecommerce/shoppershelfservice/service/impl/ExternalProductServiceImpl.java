package com.ecommerce.shoppershelfservice.service.impl;

import com.ecommerce.shoppershelfservice.cache.CacheService;
import com.ecommerce.shoppershelfservice.dto.ExternalProductResponse;
import com.ecommerce.shoppershelfservice.dto.ProductResponse;
import com.ecommerce.shoppershelfservice.exception.BadRequestException;
import com.ecommerce.shoppershelfservice.repository.ShopperProductsRepository;
import com.ecommerce.shoppershelfservice.service.ExternalProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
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
            log.error("Invalid shopperId");
            throw new BadRequestException("shopperId is required");
        }

        int max = (limit == null || limit <= 0)
                ? DEFAULT_LIMIT
                : Math.min(limit, MAX_LIMIT);

        List<ProductResponse> cached = cache.getShopperProducts(shopperId, category, brand, max);
        if (cached != null) {
            log.debug("Returning cached products for shopperId: {}", shopperId);
            return new ExternalProductResponse(shopperId, cached);
        }

        var rows = repo.findProductsForShopper(shopperId, category, brand, max);

        List<ProductResponse> results = rows.stream()
                .map(row -> new ProductResponse(
                        row.get("productId").toString(),
                        row.get("category").toString(),
                        row.get("brand").toString(),
                        Double.valueOf(row.get("relevancyScore").toString())
                ))
                .toList();

        cache.storeShopperProducts(shopperId, category, brand, max, results);
        log.debug("Cached products for shopperId: {}", shopperId);

        return new ExternalProductResponse(shopperId, results);
    }
}
