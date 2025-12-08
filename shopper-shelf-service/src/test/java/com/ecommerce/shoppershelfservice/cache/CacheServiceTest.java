package com.ecommerce.shoppershelfservice.cache;

import com.ecommerce.shoppershelfservice.dto.ProductResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CacheServiceTest {

    private final CacheService cacheService = new CacheService();

    @Test
    void storeAndRetrieveCachedResults() {
        List<ProductResponse> results = List.of(new ProductResponse("p1", "cat", "brand", 1.0));

        cacheService.storeShopperProducts("s1", "cat", "brand", 5, results);

        assertEquals(results, cacheService.getShopperProducts("s1", "cat", "brand", 5));
    }

    @Test
    void evictShopperRemovesAllCachedEntriesForShopper() {
        cacheService.storeShopperProducts("s2", "cat", "brandA", 5,
                List.of(new ProductResponse("p1", "cat", "brandA", 1.0)));
        cacheService.storeShopperProducts("s2", null, null, 10,
                List.of(new ProductResponse("p2", null, null, 2.0)));

        cacheService.evictShopper("s2");

        assertNull(cacheService.getShopperProducts("s2", "cat", "brandA", 5));
        assertNull(cacheService.getShopperProducts("s2", null, null, 10));
    }
}
