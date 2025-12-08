package com.ecommerce.shoppershelfservice.service.impl;

import com.ecommerce.shoppershelfservice.cache.CacheService;
import com.ecommerce.shoppershelfservice.dto.ShopperShelfRequest;
import com.ecommerce.shoppershelfservice.entity.ShopperProduct;
import com.ecommerce.shoppershelfservice.exception.BadRequestException;
import com.ecommerce.shoppershelfservice.repository.ShopperProductsRepository;
import com.ecommerce.shoppershelfservice.service.ShopperShelfService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Slf4j
public class ShopperShelfServiceImpl implements ShopperShelfService {

    private final ShopperProductsRepository repo;
    private final CacheService cache;

    public ShopperShelfServiceImpl(ShopperProductsRepository repo, CacheService cache) {
        this.repo = repo;
        this.cache = cache;
    }

    @Transactional
    @Override
    public void updateShopperShelf(ShopperShelfRequest request) {

        if (request.getShopperId() == null || request.getShopperId().isBlank()) {
            log.error("Shelf update failed: shopperId is required");
            throw new BadRequestException("shopperId is required");
        }

        if (request.getProducts() == null || request.getProducts().isEmpty()) {
            log.error("Shelf update failed: shelf cannot be empty");
            throw new BadRequestException("shelf cannot be empty");
        }

        repo.deleteByShopperId(request.getShopperId());
        log.debug("Deleted existing products for shopperId: {}", request.getShopperId());

        OffsetDateTime now = OffsetDateTime.now();

        List<ShopperProduct> records = request.getProducts().stream()
                .map(product -> new ShopperProduct(
                        request.getShopperId(),
                        product.getProductId(),
                        product.getRelevancyScore(),
                        now,
                        now
                ))
                .toList();

        repo.saveAll(records);
        log.debug("Saved {} new products for shopperId: {}", records.size(), request.getShopperId());

        cache.evictShopper(request.getShopperId());
        log.debug("Evicted cache for shopperId: {}", request.getShopperId());
    }
}
