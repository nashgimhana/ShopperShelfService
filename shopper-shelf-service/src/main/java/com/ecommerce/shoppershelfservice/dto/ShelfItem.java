package com.ecommerce.shoppershelfservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ShelfItem {

    @NotBlank
    private String productId;

    private Double relevancyScore;
}
