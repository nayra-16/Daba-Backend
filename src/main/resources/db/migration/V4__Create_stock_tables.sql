-- =============================================
-- V4__Create_stock_tables.sql
-- Stock, Raw Materials, Movements, Inventories and Alerts tables
-- =============================================

-- =============================================
-- 1. Raw Materials (Matières Premières)
-- =============================================
CREATE TABLE IF NOT EXISTS raw_materials (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    reference VARCHAR(100) UNIQUE,
    supplier VARCHAR(200),
    quantity_available DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    quantity_minimum DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    unit VARCHAR(50) NOT NULL,
    unit_price DOUBLE PRECISION,
    date_reception DATE,
    date_peremption DATE,
    location VARCHAR(200),
    observations TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_raw_materials_category ON raw_materials(category);
CREATE INDEX IF NOT EXISTS idx_raw_materials_reference ON raw_materials(reference);

-- =============================================
-- 2. Stocks (Finished Products Stock)
-- =============================================
CREATE TABLE IF NOT EXISTS stocks (
    id BIGSERIAL PRIMARY KEY,
    finished_product_id BIGINT REFERENCES finished_products(id) ON DELETE SET NULL,
    product_id BIGINT REFERENCES products(id) ON DELETE SET NULL,
    product_name VARCHAR(255) NOT NULL,
    lot_number VARCHAR(100) NOT NULL,
    category VARCHAR(100) NOT NULL,
    quantity_available INTEGER NOT NULL DEFAULT 0,
    quantity_reserved INTEGER DEFAULT 0,
    quantity_minimum INTEGER NOT NULL DEFAULT 0,
    weight_kg DOUBLE PRECISION DEFAULT 0.0,
    unit VARCHAR(50) NOT NULL,
    unit_price DOUBLE PRECISION,
    date_entree DATE,
    date_peremption DATE,
    location VARCHAR(200),
    observations TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_stocks_finished_product ON stocks(finished_product_id);
CREATE INDEX IF NOT EXISTS idx_stocks_product ON stocks(product_id);
CREATE INDEX IF NOT EXISTS idx_stocks_lot_number ON stocks(lot_number);

-- =============================================
-- 3. Stock Movements (Historique des Mouvements)
-- =============================================
CREATE TABLE IF NOT EXISTS stock_movements (
    id BIGSERIAL PRIMARY KEY,
    stock_id BIGINT NOT NULL REFERENCES stocks(id) ON DELETE CASCADE,
    movement_type VARCHAR(20) NOT NULL,
    quantity INTEGER NOT NULL,
    weight_kg DOUBLE PRECISION,
    movement_date DATE NOT NULL,
    movement_time TIME,
    reference VARCHAR(100),
    reason VARCHAR(500),
    responsible VARCHAR(200) NOT NULL,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    observations TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_stock_movements_stock ON stock_movements(stock_id);
CREATE INDEX IF NOT EXISTS idx_stock_movements_type ON stock_movements(movement_type);
CREATE INDEX IF NOT EXISTS idx_stock_movements_date ON stock_movements(movement_date);
CREATE INDEX IF NOT EXISTS idx_stock_movements_user ON stock_movements(user_id);

-- =============================================
-- 4. Inventories (Suivi des Inventaires)
-- =============================================
CREATE TABLE IF NOT EXISTS inventories (
    id BIGSERIAL PRIMARY KEY,
    stock_id BIGINT NOT NULL REFERENCES stocks(id) ON DELETE CASCADE,
    inventory_date DATE NOT NULL,
    theoretical_quantity INTEGER NOT NULL,
    actual_quantity INTEGER NOT NULL,
    gap INTEGER,
    responsible VARCHAR(200) NOT NULL,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    status VARCHAR(50) NOT NULL,
    observations TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_inventories_stock ON inventories(stock_id);
CREATE INDEX IF NOT EXISTS idx_inventories_date ON inventories(inventory_date);
CREATE INDEX IF NOT EXISTS idx_inventories_user ON inventories(user_id);

-- =============================================
-- 5. Stock Alerts (Alertes Automatiques)
-- =============================================
CREATE TABLE IF NOT EXISTS stock_alerts (
    id BIGSERIAL PRIMARY KEY,
    stock_id BIGINT REFERENCES stocks(id) ON DELETE CASCADE,
    raw_material_id BIGINT REFERENCES raw_materials(id) ON DELETE CASCADE,
    alert_type VARCHAR(100) NOT NULL,
    alert_level VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    threshold_value DOUBLE PRECISION,
    current_value DOUBLE PRECISION,
    alert_date DATE NOT NULL,
    resolved BOOLEAN NOT NULL DEFAULT FALSE,
    resolved_by VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_stock_alerts_stock ON stock_alerts(stock_id);
CREATE INDEX IF NOT EXISTS idx_stock_alerts_raw_material ON stock_alerts(raw_material_id);
CREATE INDEX IF NOT EXISTS idx_stock_alerts_resolved ON stock_alerts(resolved);
