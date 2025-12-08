package com.ecommerce.shoppershelfservice.repository;

import com.ecommerce.shoppershelfservice.entity.ProductMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductMetadataRepository extends JpaRepository<ProductMetadata, String> {}
