package com.ecommerce.shoppershelfservice.IntegrationTest;

import com.ecommerce.shoppershelfservice.TestConfig;
import com.ecommerce.shoppershelfservice.dto.ExternalProductResponse;
import com.ecommerce.shoppershelfservice.entity.ProductMetadata;
import com.ecommerce.shoppershelfservice.entity.ShopperProduct;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestConfig.class)
class ExternalControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private HttpEntity<Void> getAuthenticatedRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", "test-external-api-key");
        return new HttpEntity<>(headers);
    }

    @BeforeEach
    void setupData() {
        createTestData(5, 100);
    }

    @Test
    void getProducts_shouldReturnProductsForShopper() {
        String shopperId = "test-shopper-1";
        createTestDataForShopper(shopperId, 10);

        String url = String.format("%s/api/external?shopperId=%s", getBaseUrl(), shopperId);
        var response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                getAuthenticatedRequest(),
                ExternalProductResponse.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10, response.getBody().getProducts().size());
    }

    @ParameterizedTest
    @ValueSource(ints = {10, 20, 50})
    void getProducts_shouldRespectLimitParameter(int limit) {

        String shopperId = "test-shopper-2";
        createTestDataForShopper(shopperId, 50);

        String url = String.format("%s/api/external?shopperId=%s&limit=%d",
                getBaseUrl(), shopperId, limit);
        var response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                getAuthenticatedRequest(),
                ExternalProductResponse.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(Math.min(limit, 50), response.getBody().getProducts().size());
    }

    @RepeatedTest(5)
    void getProducts_shouldHandleConcurrentRequests() throws Exception {
        int threadCount = 10;
        String shopperId = "concurrent-shopper";
        createTestDataForShopper(shopperId, 1000);

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        String url = String.format("%s/api/external?shopperId=%s&limit=100",
                getBaseUrl(), shopperId);

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", "test-external-api-key");
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        var futures = IntStream.range(0, 100)
                .mapToObj(i -> CompletableFuture.supplyAsync(() ->
                        restTemplate.exchange(
                                url,
                                HttpMethod.GET,
                                requestEntity,
                                ExternalProductResponse.class
                        ), executor))
                .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(futures).get(10, TimeUnit.SECONDS);

        for (CompletableFuture<?> future : futures) {
            @SuppressWarnings("unchecked")
            ResponseEntity<ExternalProductResponse> response =
                    (ResponseEntity<ExternalProductResponse>) future.get();
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertTrue(response.getBody().getProducts().size() <= 100);
        }
    }

    private void createTestDataForShopper(String shopperId, int productCount) {
        var products = IntStream.range(0, productCount)
                .mapToObj(i -> new ProductMetadata(
                        "p" + i,
                        testData.randomCategory(),
                        testData.randomBrand()
                ))
                .toList();

        productMetadataRepository.saveAll(products);

        OffsetDateTime now = OffsetDateTime.now();
        var shopperProducts = products.stream()
                .map(p -> new ShopperProduct(
                        shopperId,
                        p.getProductId(),
                        testData.randomScore(),
                        now,
                        now
                ))
                .toList();

        shopperProductsRepository.saveAll(shopperProducts);
    }
}