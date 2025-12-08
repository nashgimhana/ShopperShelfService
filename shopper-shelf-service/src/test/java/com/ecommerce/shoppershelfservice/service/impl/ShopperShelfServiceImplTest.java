package com.ecommerce.shoppershelfservice.service.impl;

import com.ecommerce.shoppershelfservice.cache.CacheService;
import com.ecommerce.shoppershelfservice.dto.ShelfItem;
import com.ecommerce.shoppershelfservice.dto.ShopperShelfRequest;
import com.ecommerce.shoppershelfservice.entity.ShopperProduct;
import com.ecommerce.shoppershelfservice.exception.BadRequestException;
import com.ecommerce.shoppershelfservice.repository.ShopperProductsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ShopperShelfServiceImplTest {

    @Mock
    private ShopperProductsRepository repository;

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private ShopperShelfServiceImpl shelfService;

    private ShopperShelfRequest request;
    private final String shopperId = "shopper123";
    private final String productId1 = "prod1";
    private final String productId2 = "prod2";

    @BeforeEach
    void setUp() {
        ShelfItem item1 = new ShelfItem();
        item1.setProductId(productId1);
        item1.setRelevancyScore(0.95);

        ShelfItem item2 = new ShelfItem();
        item2.setProductId(productId2);
        item2.setRelevancyScore(0.90);

        request = new ShopperShelfRequest();
        request.setShopperId(shopperId);
        request.setProducts(Arrays.asList(item1, item2));
    }

    @Test
    void updateShopperShelf_WithValidRequest_UpdatesShelfAndClearsCache() {
        shelfService.updateShopperShelf(request);

        verify(repository).deleteByShopperId(shopperId);

        ArgumentCaptor<List<ShopperProduct>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        
        List<ShopperProduct> savedProducts = captor.getValue();
        assertEquals(2, savedProducts.size());
        assertEquals(productId1, savedProducts.get(0).getProductId());
        assertEquals(0.95, savedProducts.get(0).getRelevancyScore());
        assertEquals(productId2, savedProducts.get(1).getProductId());
        assertEquals(0.90, savedProducts.get(1).getRelevancyScore());

        verify(cacheService).evictShopper(shopperId);
    }

    @Test
    void updateShopperShelf_WithNullShopperId_ThrowsException() {
        request.setShopperId(null);

        BadRequestException exception = assertThrows(BadRequestException.class, 
            () -> shelfService.updateShopperShelf(request));
        
        assertEquals("shopperId is required", exception.getMessage());
        verifyNoInteractions(repository, cacheService);
    }

    @Test
    void updateShopperShelf_WithBlankShopperId_ThrowsException() {
        request.setShopperId(" ");

        BadRequestException exception = assertThrows(BadRequestException.class, 
            () -> shelfService.updateShopperShelf(request));
        
        assertEquals("shopperId is required", exception.getMessage());
        verifyNoInteractions(repository, cacheService);
    }

    @Test
    void updateShopperShelf_WithNullProducts_ThrowsException() {
        request.setProducts(null);

        BadRequestException exception = assertThrows(BadRequestException.class, 
            () -> shelfService.updateShopperShelf(request));
        
        assertEquals("shelf cannot be empty", exception.getMessage());
        verifyNoInteractions(repository, cacheService);
    }

    @Test
    void updateShopperShelf_WithEmptyProducts_ThrowsException() {
        request.setProducts(List.of());

        BadRequestException exception = assertThrows(BadRequestException.class, 
            () -> shelfService.updateShopperShelf(request));
        
        assertEquals("shelf cannot be empty", exception.getMessage());
        verifyNoInteractions(repository, cacheService);
    }
}
