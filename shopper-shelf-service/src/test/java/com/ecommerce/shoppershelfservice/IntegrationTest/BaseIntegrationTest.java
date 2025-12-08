package com.ecommerce.shoppershelfservice.IntegrationTest;

import com.ecommerce.shoppershelfservice.TestConfig;
import com.ecommerce.shoppershelfservice.entity.ProductMetadata;
import com.ecommerce.shoppershelfservice.entity.ShopperProduct;
import com.ecommerce.shoppershelfservice.repository.ProductMetadataRepository;
import com.ecommerce.shoppershelfservice.repository.ShopperProductsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    @LocalServerPort
    protected int port;

    @Autowired
    protected ShopperProductsRepository shopperProductsRepository;

    @Autowired
    protected ProductMetadataRepository productMetadataRepository;

    @Autowired
    protected TestConfig.TestDataGenerator testData;

    @BeforeEach
    void setUp() {
        // Clear existing data
        shopperProductsRepository.deleteAll();
        productMetadataRepository.deleteAll();
    }

    protected void createTestData(int shopperCount, int productsPerShopper) {
        List<ProductMetadata> products = new ArrayList<>();
        List<ShopperProduct> shopperProducts = new ArrayList<>();

        // Create products
        for (int i = 0; i < productsPerShopper * 2; i++) {
            String productId = testData.randomProductId();
            products.add(new ProductMetadata(
                    productId,
                    testData.randomCategory(),
                    testData.randomBrand()
            ));
        }

        // Save all products
        productMetadataRepository.saveAll(products);

        // Create shopper products
        for (int i = 0; i < shopperCount; i++) {
            String shopperId = testData.randomShopperId();
            OffsetDateTime now = OffsetDateTime.now();
            for (int j = 0; j < productsPerShopper; j++) {
                ProductMetadata product = products.get((i + j) % products.size());
                shopperProducts.add(new ShopperProduct(
                        shopperId,
                        product.getProductId(),
                        testData.randomScore(),
                        now,  // createdAt
                        now   // updatedAt
                ));
            }
        }

        // Save all shopper products
        shopperProductsRepository.saveAll(shopperProducts);
    }

    protected String getBaseUrl() {
        return "http://localhost:" + port;
    }
}