package com.ecommerce.shoppershelfservice.controller;

import com.ecommerce.shoppershelfservice.dto.ExternalProductResponse;
import com.ecommerce.shoppershelfservice.dto.ProductResponse;
import com.ecommerce.shoppershelfservice.service.ExternalProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExternalControllerTest {

    @Mock
    private ExternalProductService productService;

    @InjectMocks
    private ExternalController externalController;

    private ExternalProductResponse mockResponse;

    @BeforeEach
    void setUp() {
        mockResponse = new ExternalProductResponse("shopper123", List.of(
                new ProductResponse("prod1", "Electronics", "Sony", 0.95),
                new ProductResponse("prod2", "Electronics", "Samsung", 0.90)
        ));
    }

    @Test
    void getProducts_WithAllParameters_ReturnsOk() {
        when(productService.getProducts(anyString(), any(), any(), any()))
                .thenReturn(mockResponse);

        ResponseEntity<ExternalProductResponse> response = externalController.getProducts(
                "shopper123", "Electronics", "Sony", 10);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().getProducts().size());
        assertEquals("shopper123", response.getBody().getShopperId());
    }

    @Test
    void getProducts_WithOnlyRequiredParameters_ReturnsOk() {

        when(productService.getProducts(anyString(), any(), any(), any()))
                .thenReturn(mockResponse);

        ResponseEntity<ExternalProductResponse> response = externalController.getProducts(
                "shopper123", null, null, null);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
    }
}
