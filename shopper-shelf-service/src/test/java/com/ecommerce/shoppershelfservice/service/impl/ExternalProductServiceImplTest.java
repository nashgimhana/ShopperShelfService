package com.ecommerce.shoppershelfservice.service.impl;

import com.ecommerce.shoppershelfservice.cache.CacheService;
import com.ecommerce.shoppershelfservice.dto.ExternalProductResponse;
import com.ecommerce.shoppershelfservice.dto.ProductResponse;
import com.ecommerce.shoppershelfservice.exception.BadRequestException;
import com.ecommerce.shoppershelfservice.repository.ShopperProductsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExternalProductServiceImplTest {

    @Mock
    private ShopperProductsRepository repository;

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private ExternalProductServiceImpl productService;

    private final String shopperId = "shopper123";
    private final String category = "Electronics";
    private final String brand = "Sony";
    private final int limit = 10;

    @Test
    void getProducts_WithValidParameters_ReturnsProductsFromCache() {

        List<ProductResponse> cachedProducts = List.of(
                new ProductResponse("prod1", category, brand, 0.95),
                new ProductResponse("prod2", category, brand, 0.90)
        );
        when(cacheService.getShopperProducts(eq(shopperId), eq(category), eq(brand), eq(limit)))
                .thenReturn(cachedProducts);

        ExternalProductResponse response = productService.getProducts(shopperId, category, brand, limit);

        assertNotNull(response);
        assertEquals(shopperId, response.getShopperId());
        assertEquals(2, response.getProducts().size());
        verify(repository, never()).findProductsForShopper(any(), any(), any(), anyInt());
        verify(cacheService, never()).storeShopperProducts(any(), any(), any(), anyInt(), any());
    }

    @Test
    void getProducts_WithCacheMiss_ReturnsProductsFromDatabase() {
        when(cacheService.getShopperProducts(eq(shopperId), eq(category), eq(brand), eq(limit)))
                .thenReturn(null);

        List<Map<String, Object>> dbResults = List.of(
                Map.of(
                        "productId", "prod1",
                        "category", category,
                        "brand", brand,
                        "relevancyScore", 0.95
                ),
                Map.of(
                        "productId", "prod2",
                        "category", category,
                        "brand", brand,
                        "relevancyScore", 0.90
                )
        );
        when(repository.findProductsForShopper(eq(shopperId), eq(category), eq(brand), eq(limit)))
                .thenReturn(dbResults);

        ExternalProductResponse response = productService.getProducts(shopperId, category, brand, limit);

        assertNotNull(response);
        assertEquals(shopperId, response.getShopperId());
        assertEquals(2, response.getProducts().size());
        verify(cacheService).storeShopperProducts(eq(shopperId), eq(category), eq(brand), eq(limit), anyList());
    }

    @Test
    void getProducts_WithNullShopperId_ThrowsBadRequestException() {
        assertThrows(BadRequestException.class, () -> productService.getProducts(null, category, brand, limit));
    }

    @Test
    void getProducts_WithBlankShopperId_ThrowsBadRequestException() {
        assertThrows(BadRequestException.class, () -> productService.getProducts(" ", category, brand, limit));
    }

    @Test
    void getProducts_WithNullLimit_UsesDefaultLimit() {
        when(cacheService.getShopperProducts(eq(shopperId), eq(category), eq(brand), eq(10)))
                .thenReturn(List.of(new ProductResponse("prod1", category, brand, 0.95)));

        ExternalProductResponse response = productService.getProducts(shopperId, category, brand, null);

        assertNotNull(response);
        assertEquals(1, response.getProducts().size());
    }

    @Test
    void getProducts_WithZeroLimit_UsesDefaultLimit() {

        when(cacheService.getShopperProducts(eq(shopperId), eq(category), eq(brand), eq(10)))
                .thenReturn(List.of(new ProductResponse("prod1", category, brand, 0.95)));

        ExternalProductResponse response = productService.getProducts(shopperId, category, brand, 0);

        assertNotNull(response);
        assertEquals(1, response.getProducts().size());
    }

    @Test
    void getProducts_WithNegativeLimit_UsesDefaultLimit() {

        when(cacheService.getShopperProducts(eq(shopperId), eq(category), eq(brand), eq(10)))
                .thenReturn(List.of(new ProductResponse("prod1", category, brand, 0.95)));

        ExternalProductResponse response = productService.getProducts(shopperId, category, brand, -5);

        assertNotNull(response);
        assertEquals(1, response.getProducts().size());
    }

    @Test
    void getProducts_WithLimitExceedingMax_IsCapped() {
        when(cacheService.getShopperProducts(eq(shopperId), eq(category), eq(brand), eq(100)))
                .thenReturn(null);

        List<Map<String, Object>> dbResults = List.of(
                Map.of(
                        "productId", "prod1",
                        "category", category,
                        "brand", brand,
                        "relevancyScore", 0.95
                )
        );

        when(repository.findProductsForShopper(eq(shopperId), eq(category), eq(brand), eq(100)))
                .thenReturn(dbResults);

        ExternalProductResponse response = productService.getProducts(shopperId, category, brand, 500);

        assertNotNull(response);
        assertEquals(1, response.getProducts().size());
        verify(repository).findProductsForShopper(eq(shopperId), eq(category), eq(brand), eq(100));
        verify(cacheService).storeShopperProducts(eq(shopperId), eq(category), eq(brand), eq(100), anyList());
    }

    @Test
    void getProducts_BlankFiltersAreTreatedAsAbsent() {
        when(cacheService.getShopperProducts(eq(shopperId), isNull(), isNull(), eq(10)))
                .thenReturn(null);

        List<Map<String, Object>> dbResults = List.of(
                Map.of(
                        "productId", "prod1",
                        "category", category,
                        "brand", brand,
                        "relevancyScore", 0.95
                )
        );

        when(repository.findProductsForShopper(eq(shopperId), isNull(), isNull(), eq(10)))
                .thenReturn(dbResults);

        productService.getProducts(shopperId, " ", "", null);

        verify(cacheService).getShopperProducts(eq(shopperId), isNull(), isNull(), eq(10));
        verify(repository).findProductsForShopper(eq(shopperId), isNull(), isNull(), eq(10));
        verify(cacheService).storeShopperProducts(eq(shopperId), isNull(), isNull(), eq(10), anyList());
    }
}
