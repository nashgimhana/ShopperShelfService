package com.ecommerce.shoppershelfservice.IntegrationTest;

import com.ecommerce.shoppershelfservice.TestConfig;
import com.ecommerce.shoppershelfservice.dto.ProductMetadataRequest;
import com.ecommerce.shoppershelfservice.dto.ShelfItem;
import com.ecommerce.shoppershelfservice.dto.ShopperShelfRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestConfig.class)
class InternalControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private HttpEntity<?> getAuthenticatedRequest(Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", "test-internal-api-key");
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    @Test
    void updateShelf_shouldUpdateShopperShelf() {
        String shopperId = "test-shopper-1";
        var shelfItem = new ShelfItem();
        shelfItem.setProductId("prod-123");
        shelfItem.setRelevancyScore(0.85);

        var request = new ShopperShelfRequest();
        request.setShopperId(shopperId);
        request.setProducts(List.of(shelfItem));

        var response = restTemplate.exchange(
                getBaseUrl() + "/api/internal/shopper-shelf",
                HttpMethod.POST,
                getAuthenticatedRequest(request),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Shopper shelf updated successfully", response.getBody());
    }


    @Test
    void upsertMetadata_shouldSaveProductMetadata() {
        var request = new ProductMetadataRequest();
        request.setProductId("prod-456");
        request.setCategory("electronics");
        request.setBrand("Samsung");

        var response = restTemplate.exchange(
                getBaseUrl() + "/api/internal/product-metadata",
                HttpMethod.POST,
                getAuthenticatedRequest(request),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Product metadata saved", response.getBody());
    }

    @Test
    void upsertMetadata_shouldReturnBadRequestForInvalidData() {
        var request = new ProductMetadataRequest();
        request.setProductId("prod-789");
        request.setBrand("Samsung");

        var response = restTemplate.exchange(
                getBaseUrl() + "/api/internal/product-metadata",
                HttpMethod.POST,
                getAuthenticatedRequest(request),
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}