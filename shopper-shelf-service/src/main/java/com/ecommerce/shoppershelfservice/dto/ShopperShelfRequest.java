package com.ecommerce.shoppershelfservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ShopperShelfRequest {
    @NotBlank
    private String shopperId;

    @NotEmpty
    private List<ShelfItem> products;
}
