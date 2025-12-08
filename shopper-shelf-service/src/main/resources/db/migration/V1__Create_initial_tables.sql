-- Product metadata table to store product information
CREATE TABLE IF NOT EXISTS product_metadata
(
    product_id
    VARCHAR
(
    255
) PRIMARY KEY,
    category VARCHAR
(
    100
) NOT NULL,
    brand VARCHAR
(
    100
) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
                             );

CREATE TABLE IF NOT EXISTS shopper_products
(
    shopper_id
    VARCHAR
(
    255
) NOT NULL,
    product_id VARCHAR
(
    255
) NOT NULL,
    relevancy_score DOUBLE PRECISION,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                             PRIMARY KEY (shopper_id, product_id),
    CONSTRAINT fk_product
    FOREIGN KEY
(
    product_id
)
    REFERENCES product_metadata
(
    product_id
)
                         ON DELETE CASCADE
    );



CREATE INDEX IF NOT EXISTS idx_shopper_id ON shopper_products (shopper_id);
CREATE INDEX IF NOT EXISTS idx_category ON product_metadata (category);
CREATE INDEX IF NOT EXISTS idx_brand ON product_metadata (brand);
