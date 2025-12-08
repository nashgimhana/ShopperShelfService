package com.ecommerce.shoppershelfservice.controller;

import com.ecommerce.shoppershelfservice.dto.ProductMetadataRequest;
import com.ecommerce.shoppershelfservice.dto.ShopperShelfRequest;
import com.ecommerce.shoppershelfservice.service.ProductMetadataService;
import com.ecommerce.shoppershelfservice.service.ShopperShelfService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InternalControllerTest {

    @Mock
    private ShopperShelfService shelfService;

    @Mock
    private ProductMetadataService metadataService;

    @InjectMocks
    private InternalController internalController;

    private ShopperShelfRequest shelfRequest;
    private ProductMetadataRequest metadataRequest;

    @BeforeEach
    void setUp() {

        shelfRequest = new ShopperShelfRequest();
        shelfRequest.setShopperId("shopper123");
        
        metadataRequest = new ProductMetadataRequest();
        metadataRequest.setProductId("prod123");
        metadataRequest.setCategory("Electronics");
        metadataRequest.setBrand("Sony");
    }

    @Test
    void updateShelf_WithValidRequest_ReturnsSuccess() {
        ResponseEntity<?> response = internalController.updateShelf(shelfRequest);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Shopper shelf updated successfully", response.getBody());
        verify(shelfService).updateShopperShelf(shelfRequest);
    }

    @Test
    void upsertMetadata_WithValidRequest_ReturnsSuccess() {

        ResponseEntity<?> response = internalController.upsertMetadata(metadataRequest);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Product metadata saved", response.getBody());
        verify(metadataService).upsertMetadata(metadataRequest);
    }
}
