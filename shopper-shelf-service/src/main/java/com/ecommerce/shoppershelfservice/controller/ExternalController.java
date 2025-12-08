package com.ecommerce.shoppershelfservice.controller;

import com.ecommerce.shoppershelfservice.dto.ExternalProductResponse;
import com.ecommerce.shoppershelfservice.service.ExternalProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/api/external")
public class ExternalController {

    private final ExternalProductService service;

    public ExternalController(ExternalProductService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ExternalProductResponse> getProducts(
            @RequestParam String shopperId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Integer limit
    ) {
        log.info("Received request for products for shopperId: {}", shopperId);
        return ResponseEntity.ok(service.getProducts(shopperId, category, brand, limit));
    }
}
