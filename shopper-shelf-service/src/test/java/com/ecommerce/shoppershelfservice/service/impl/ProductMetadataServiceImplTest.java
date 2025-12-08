package com.ecommerce.shoppershelfservice.service.impl;

import com.ecommerce.shoppershelfservice.dto.ProductMetadataRequest;
import com.ecommerce.shoppershelfservice.entity.ProductMetadata;
import com.ecommerce.shoppershelfservice.exception.BadRequestException;
import com.ecommerce.shoppershelfservice.repository.ProductMetadataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductMetadataServiceImplTest {

    @Mock
    private ProductMetadataRepository repository;

    @InjectMocks
    private ProductMetadataServiceImpl metadataService;

    private ProductMetadataRequest request;
    private final String productId = "prod123";
    private final String category = "Electronics";
    private final String brand = "Sony";

    @BeforeEach
    void setUp() {
        request = new ProductMetadataRequest();
        request.setProductId(productId);
        request.setCategory(category);
        request.setBrand(brand);
    }

    @Test
    void upsertMetadata_WithValidRequest_SavesToRepository() {
        metadataService.upsertMetadata(request);

        ArgumentCaptor<ProductMetadata> captor = ArgumentCaptor.forClass(ProductMetadata.class);
        verify(repository).save(captor.capture());
        
        ProductMetadata savedMetadata = captor.getValue();
        assertNotNull(savedMetadata);
        assertEquals(productId, savedMetadata.getProductId());
        assertEquals(category, savedMetadata.getCategory());
        assertEquals(brand, savedMetadata.getBrand());
    }

    @Test
    void upsertMetadata_WithNullProductId_ThrowsException() {
        request.setProductId(null);

        BadRequestException exception = assertThrows(BadRequestException.class,
            () -> metadataService.upsertMetadata(request));
        
        assertEquals("productId is required", exception.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void upsertMetadata_WithBlankProductId_ThrowsException() {
        request.setProductId(" ");

        BadRequestException exception = assertThrows(BadRequestException.class,
            () -> metadataService.upsertMetadata(request));
        
        assertEquals("productId is required", exception.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void upsertMetadata_WithNullCategory_ThrowsException() {
        request.setCategory(null);

        BadRequestException exception = assertThrows(BadRequestException.class,
            () -> metadataService.upsertMetadata(request));
        
        assertEquals("category is required", exception.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void upsertMetadata_WithBlankCategory_ThrowsException() {
        request.setCategory(" ");

        BadRequestException exception = assertThrows(BadRequestException.class,
            () -> metadataService.upsertMetadata(request));
        
        assertEquals("category is required", exception.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void upsertMetadata_WithNullBrand_ThrowsException() {
        request.setBrand(null);

        BadRequestException exception = assertThrows(BadRequestException.class,
            () -> metadataService.upsertMetadata(request));
        
        assertEquals("brand is required", exception.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void upsertMetadata_WithBlankBrand_ThrowsException() {
        request.setBrand(" ");

        BadRequestException exception = assertThrows(BadRequestException.class,
            () -> metadataService.upsertMetadata(request));
        
        assertEquals("brand is required", exception.getMessage());
        verifyNoInteractions(repository);
    }
}
