package com.ecommerce.shoppershelfservice.entity;

import lombok.Data;
import java.io.Serializable;

@Data
public class ShopperProductId implements Serializable {
    private String shopperId;
    private String productId;
}
