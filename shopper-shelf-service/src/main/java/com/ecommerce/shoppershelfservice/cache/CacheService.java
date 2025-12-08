package com.ecommerce.shoppershelfservice.cache;

import com.ecommerce.shoppershelfservice.dto.ProductResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class CacheService {

    private final Map<String, List<ProductResponse>> cache = new ConcurrentHashMap<>();

    private String makeKey(String shopperId, String category, String brand, int limit) {
        log.debug("Making key for shopperId: {}", shopperId);
        return shopperId + "|" + category + "|" + brand + "|" + limit;
    }

    public List<ProductResponse> getShopperProducts(String shopperId, String category, String brand, int limit) {
        log.debug("Getting cached products for shopperId: {}", shopperId);
        return cache.get(makeKey(shopperId, category, brand, limit));
    }

    public void storeShopperProducts(String shopperId, String category, String brand, int limit, List<ProductResponse> results) {
        log.debug("Storing cached products for shopperId: {}", shopperId);
        cache.put(makeKey(shopperId, category, brand, limit), results);
    }

    public void evictShopper(String shopperId) {
        if (shopperId == null) {
            log.debug("ShopperId is null, skipping eviction");
            return;
        }

        String prefix = shopperId + "|";
        log.debug("Evicting cached products for shopperId: {}", shopperId);
        cache.keySet().removeIf(key -> key.startsWith(prefix));
    }
}
