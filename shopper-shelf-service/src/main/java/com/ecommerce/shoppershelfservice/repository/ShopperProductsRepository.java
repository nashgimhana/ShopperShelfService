package com.ecommerce.shoppershelfservice.repository;

import com.ecommerce.shoppershelfservice.entity.ShopperProduct;
import com.ecommerce.shoppershelfservice.entity.ShopperProductId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface ShopperProductsRepository extends JpaRepository<ShopperProduct, ShopperProductId> {
    void deleteByShopperId(String shopperId);

    @Query(value = """
                SELECT sp.product_id AS productId,
                       sp.relevancy_score AS relevancyScore,
                       pm.category AS category,
                       pm.brand AS brand
                FROM shopper_products sp
                JOIN product_metadata pm
                  ON sp.product_id = pm.product_id
                WHERE sp.shopper_id = :shopperId
                  AND (:category IS NULL OR pm.category = :category)
                  AND (:brand IS NULL OR pm.brand = :brand)
                ORDER BY sp.relevancy_score DESC
                LIMIT :limit
            """, nativeQuery = true)
    List<Map<String, Object>> findProductsForShopper(
            @Param("shopperId") String shopperId,
            @Param("category") String category,
            @Param("brand") String brand,
            @Param("limit") int limit
    );

}
