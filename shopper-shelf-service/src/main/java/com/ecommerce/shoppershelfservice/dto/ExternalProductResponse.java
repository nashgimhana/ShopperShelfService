package com.ecommerce.shoppershelfservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ExternalProductResponse {
    private String shopperId;
    private List<ProductResponse> products;
}
