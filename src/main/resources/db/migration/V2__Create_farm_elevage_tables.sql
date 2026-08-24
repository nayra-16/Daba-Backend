
-- =============================================
-- V2__Create_farm_elevage_tables.sql
-- =============================================

-- Farms table
CREATE TABLE IF NOT EXISTS farms (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address TEXT,
    phone VARCHAR(20),
    email VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

-- Poulaillers table
CREATE TABLE IF NOT EXISTS poulaillers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    capacity INTEGER,
    description TEXT,
    farm_id BIGINT NOT NULL REFERENCES farms(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

-- Lots table
CREATE TABLE IF NOT EXISTS lots (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL,
    arrival_date DATE,
    status VARCHAR(50),
    farm_id BIGINT NOT NULL REFERENCES farms(id) ON DELETE CASCADE,
    poulailler_id BIGINT REFERENCES poulaillers(id) ON DELETE SET NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

-- Animals table
CREATE TABLE IF NOT EXISTS animals (
    id BIGSERIAL PRIMARY KEY,
    tag VARCHAR(100),
    type VARCHAR(50) NOT NULL,
    sexe VARCHAR(10),
    birth_date DATE,
    weight DOUBLE PRECISION,
    lot_id BIGINT NOT NULL REFERENCES lots(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

-- Vaccinations table
CREATE TABLE IF NOT EXISTS vaccinations (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    vaccination_date DATE NOT NULL,
    description TEXT,
    lot_id BIGINT NOT NULL REFERENCES lots(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

-- Alimentations table
CREATE TABLE IF NOT EXISTS alimentations (
    id BIGSERIAL PRIMARY KEY,
    feed_date DATE NOT NULL,
    quantity DOUBLE PRECISION NOT NULL,
    feed_type VARCHAR(100),
    lot_id BIGINT NOT NULL REFERENCES lots(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

-- Historiques table
CREATE TABLE IF NOT EXISTS historiques (
    id BIGSERIAL PRIMARY KEY,
    action VARCHAR(255) NOT NULL,
    event_date TIMESTAMP NOT NULL,
    details TEXT,
    lot_id BIGINT REFERENCES lots(id) ON DELETE SET NULL,
    animal_id BIGINT REFERENCES animals(id) ON DELETE SET NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);
