

-- =============================================
-- V3__Create_production_tables.sql
-- Production agricole et industrielle module tables
-- =============================================

-- =============================================
-- 1. Production Lots (agrégat racine)
-- =============================================
CREATE TABLE IF NOT EXISTS production_lots (
    id BIGSERIAL PRIMARY KEY,
    elevage_lot_id BIGINT REFERENCES lots(id) ON DELETE SET NULL,
    elevage_lot_number VARCHAR(100),
    name VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 0,
    weight DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    date_fabrication DATE,
    date_limite DATE,
    responsible VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'RECEPTION',
    quality_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    observations TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_production_lots_status ON production_lots(status);
CREATE INDEX IF NOT EXISTS idx_production_lots_elevage_lot ON production_lots(elevage_lot_id);
CREATE INDEX IF NOT EXISTS idx_production_lots_date_fab ON production_lots(date_fabrication);

-- =============================================
-- 2. Abattage / Slaughter
-- =============================================
CREATE TABLE IF NOT EXISTS production_slaughters (
    id BIGSERIAL PRIMARY KEY,
    production_lot_id BIGINT NOT NULL REFERENCES production_lots(id) ON DELETE CASCADE,
    slaughter_date DATE NOT NULL,
    slaughter_time TIME,
    responsible VARCHAR(255),
    quantity_received INTEGER NOT NULL DEFAULT 0,
    quantity_slaughtered INTEGER NOT NULL DEFAULT 0,
    losses INTEGER NOT NULL DEFAULT 0,
    losses_reason VARCHAR(500),
    observations TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_slaughters_prod_lot ON production_slaughters(production_lot_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_slaughters_prod_lot_unique ON production_slaughters(production_lot_id);

-- =============================================
-- 3. Découpe / Cutting
-- =============================================
CREATE TABLE IF NOT EXISTS production_cuttings (
    id BIGSERIAL PRIMARY KEY,
    production_lot_id BIGINT NOT NULL REFERENCES production_lots(id) ON DELETE CASCADE,
    cutting_date DATE NOT NULL,
    responsible VARCHAR(255),
    pieces JSONB NOT NULL DEFAULT '{}',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_cuttings_prod_lot ON production_cuttings(production_lot_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_cuttings_prod_lot_unique ON production_cuttings(production_lot_id);

-- =============================================
-- 4. Transformation / Processing
-- =============================================
CREATE TABLE IF NOT EXISTS production_processings (
    id BIGSERIAL PRIMARY KEY,
    production_lot_id BIGINT NOT NULL REFERENCES production_lots(id) ON DELETE CASCADE,
    product_name VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 0,
    weight DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    processing_date DATE NOT NULL,
    responsible VARCHAR(255),
    observations TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_processings_prod_lot ON production_processings(production_lot_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_processings_prod_lot_unique ON production_processings(production_lot_id);

-- =============================================
-- 5. Conditionnement / Packaging
-- =============================================
CREATE TABLE IF NOT EXISTS production_packagings (
    id BIGSERIAL PRIMARY KEY,
    production_lot_id BIGINT NOT NULL REFERENCES production_lots(id) ON DELETE CASCADE,
    packaging_type VARCHAR(255),
    quantity INTEGER NOT NULL DEFAULT 0,
    weight DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    packaging_date DATE NOT NULL,
    responsible VARCHAR(255),
    production_lot_number VARCHAR(100) UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_packagings_prod_lot ON production_packagings(production_lot_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_packagings_prod_lot_unique ON production_packagings(production_lot_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_packagings_lot_number ON production_packagings(production_lot_number);

-- =============================================
-- 6. Contrôle qualité / Quality Checks
-- =============================================
CREATE TABLE IF NOT EXISTS production_quality_checks (
    id BIGSERIAL PRIMARY KEY,
    production_lot_id BIGINT NOT NULL REFERENCES production_lots(id) ON DELETE CASCADE,
    visual_control VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    weight_control VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    temperature_control VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    conformity VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    comments TEXT,
    control_date DATE NOT NULL,
    responsible VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_quality_prod_lot ON production_quality_checks(production_lot_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_quality_prod_lot_unique ON production_quality_checks(production_lot_id);
CREATE INDEX IF NOT EXISTS idx_quality_conformity ON production_quality_checks(conformity);

-- =============================================
-- 7. Historique / Events
-- =============================================
CREATE TABLE IF NOT EXISTS production_history_events (
    id BIGSERIAL PRIMARY KEY,
    production_lot_id BIGINT NOT NULL REFERENCES production_lots(id) ON DELETE CASCADE,
    event_date DATE NOT NULL,
    event_time TIME,
    step VARCHAR(50) NOT NULL,
    responsible VARCHAR(255),
    comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_history_prod_lot ON production_history_events(production_lot_id);
CREATE INDEX IF NOT EXISTS idx_history_step ON production_history_events(step);
CREATE INDEX IF NOT EXISTS idx_history_date ON production_history_events(event_date DESC);

-- =============================================
-- 8. Produits finis / Finished Products
-- =============================================
CREATE TABLE IF NOT EXISTS finished_products (
    id BIGSERIAL PRIMARY KEY,
    production_lot_id BIGINT REFERENCES production_lots(id) ON DELETE SET NULL,
    product_name VARCHAR(255) NOT NULL,
    lot_number VARCHAR(100) UNIQUE NOT NULL,
    elevage_lot_number VARCHAR(100),
    date_fabrication DATE,
    date_limite DATE,
    quantity INTEGER NOT NULL DEFAULT 0,
    weight DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    status VARCHAR(50) NOT NULL DEFAULT 'En stock',
    stock INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_finished_product_name ON finished_products(product_name);
CREATE INDEX IF NOT EXISTS idx_finished_lot_number ON finished_products(lot_number);
CREATE INDEX IF NOT EXISTS idx_finished_status ON finished_products(status);
CREATE INDEX IF NOT EXISTS idx_finished_prod_lot ON finished_products(production_lot_id);
