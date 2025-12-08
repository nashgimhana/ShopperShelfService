package com.ecommerce.shoppershelfservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProductMetadataRequest {

    @NotBlank
    private String productId;

    @NotBlank
    private String category;

    @NotBlank
    private String brand;
}
