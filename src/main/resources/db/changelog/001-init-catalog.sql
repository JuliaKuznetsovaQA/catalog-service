--liquibase formatted sql

--changeset kuznetsova:1
CREATE TABLE categories (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE products (
                          id BIGSERIAL PRIMARY KEY,
                          title VARCHAR(255) NOT NULL,
                          description TEXT,
                          price NUMERIC(19, 2) NOT NULL,
                          stock_quantity INTEGER NOT NULL,
                          category_id BIGINT NOT NULL REFERENCES categories(id)
);

CREATE INDEX idx_product_price ON products (price);
CREATE INDEX idx_product_category_price ON products (category_id, price);
