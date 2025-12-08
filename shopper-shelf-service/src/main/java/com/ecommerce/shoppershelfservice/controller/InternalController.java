package com.ecommerce.shoppershelfservice.controller;

import com.ecommerce.shoppershelfservice.dto.ProductMetadataRequest;
import com.ecommerce.shoppershelfservice.dto.ShopperShelfRequest;
import com.ecommerce.shoppershelfservice.service.ProductMetadataService;
import com.ecommerce.shoppershelfservice.service.ShopperShelfService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal")
public class InternalController {

    private final ShopperShelfService shelfService;
    private final ProductMetadataService metadataService;

    public InternalController(ShopperShelfService shelfService,
                              ProductMetadataService metadataService) {
        this.shelfService = shelfService;
        this.metadataService = metadataService;
    }

    @PostMapping("/shopper-shelf")
    public ResponseEntity<?> updateShelf(@Valid @RequestBody ShopperShelfRequest request) {
        shelfService.updateShopperShelf(request);
        return ResponseEntity.ok("Shopper shelf updated successfully");
    }

    @PostMapping("/product-metadata")
    public ResponseEntity<?> upsertMetadata(@Valid @RequestBody ProductMetadataRequest request) {
        metadataService.upsertMetadata(request);
        return ResponseEntity.ok("Product metadata saved");
    }
}