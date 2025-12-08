package com.ecommerce.shoppershelfservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductResponse {
    private String productId;
    private String category;
    private String brand;
    private Double relevancyScore;
}
