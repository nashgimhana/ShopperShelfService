package com.ecommerce.shoppershelfservice.entity;

import lombok.Data;
import java.io.Serializable;

@Data
public class ShopperProductId implements Serializable {
    private static final long serialVersionUID = 1L;
    private String shopperId;
    private String productId;
}
