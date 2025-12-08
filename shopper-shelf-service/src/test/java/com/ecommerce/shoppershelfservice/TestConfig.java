package com.ecommerce.shoppershelfservice;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ActiveProfiles;

import java.util.Random;

@TestConfiguration
@ActiveProfiles("test")
public class TestConfig {
    @Bean
    public Random random() {
        return new Random();
    }

    @Bean
    public TestDataGenerator testDataGenerator() {
        return new TestDataGenerator();
    }

    public static class TestDataGenerator {
        private static final String[] CATEGORIES = {"electronics", "clothing", "home", "books", "sports"};
        private static final String[] BRANDS = {"Sony", "Samsung", "Nike", "Adidas", "Apple", "Dell"};

        public String randomCategory() {
            return CATEGORIES[new Random().nextInt(CATEGORIES.length)];
        }

        public String randomBrand() {
            return BRANDS[new Random().nextInt(BRANDS.length)];
        }

        public String randomShopperId() {
            return "shopper-" + RandomStringUtils.randomAlphanumeric(8);
        }

        public String randomProductId() {
            return "prod-" + RandomStringUtils.randomAlphanumeric(8);
        }

        public double randomScore() {
            return Math.round(new Random().nextDouble() * 100) / 100.0;
        }
    }
}