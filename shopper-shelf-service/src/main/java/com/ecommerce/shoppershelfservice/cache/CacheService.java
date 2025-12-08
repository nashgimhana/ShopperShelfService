package com.ecommerce.shoppershelfservice.cache;

import com.ecommerce.shoppershelfservice.dto.ProductResponse;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CacheService {

    private final Map<String, List<ProductResponse>> cache = new HashMap<>();

    private String makeKey(String shopperId, String category, String brand, int limit) {
        return shopperId + "|" + category + "|" + brand + "|" + limit;
    }

    public List<ProductResponse> getShopperProducts(String shopperId, String category, String brand, int limit) {
        return cache.get(makeKey(shopperId, category, brand, limit));
    }

    public void storeShopperProducts(String shopperId, String category, String brand, int limit, List<ProductResponse> results) {
        cache.put(makeKey(shopperId, category, brand, limit), results);
    }

    public void evictShopper(String shopperId) {
        System.out.println("[CACHE] Evicted shopper cache: " + shopperId);
    }
}