package com.ecommerce.shoppershelfservice.service.impl;

import com.ecommerce.shoppershelfservice.cache.CacheService;
import com.ecommerce.shoppershelfservice.dto.ShopperShelfRequest;
import com.ecommerce.shoppershelfservice.entity.ShopperProduct;
import com.ecommerce.shoppershelfservice.exception.BadRequestException;
import com.ecommerce.shoppershelfservice.repository.ShopperProductsRepository;
import com.ecommerce.shoppershelfservice.service.ShopperShelfService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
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
            throw new BadRequestException("shopperId is required");
        }

        if (request.getProducts() == null || request.getProducts().isEmpty()) {
            throw new BadRequestException("shelf cannot be empty");
        }

        repo.deleteByShopperId(request.getShopperId());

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

        cache.evictShopper(request.getShopperId());
    }
}
