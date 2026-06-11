CREATE TABLE IF NOT EXISTS supplier (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    contact_person VARCHAR(50),
    phone VARCHAR(30),
    email VARCHAR(100),
    address VARCHAR(500),
    qualification_number VARCHAR(64),
    is_qualified BOOLEAN DEFAULT FALSE,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP,
    created_by VARCHAR(64),
    updated_at TIMESTAMP,
    updated_by VARCHAR(64)
);

CREATE TABLE IF NOT EXISTS material (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    cas_number VARCHAR(32),
    molecular_formula VARCHAR(64),
    category VARCHAR(32) NOT NULL,
    hazard_level VARCHAR(32),
    temp_zone VARCHAR(32),
    storage_condition TEXT,
    unit VARCHAR(16),
    specification VARCHAR(128),
    supplier_id BIGINT,
    msds_document_id BIGINT,
    low_stock_threshold INT,
    requisition_limit_per_month INT,
    requisition_frequency_per_week INT,
    requires_dual_person BOOLEAN DEFAULT FALSE,
    barcode VARCHAR(64),
    tags VARCHAR(512),
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP,
    created_by VARCHAR(64),
    updated_at TIMESTAMP,
    updated_by VARCHAR(64)
);

CREATE TABLE IF NOT EXISTS storage_location (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(64) NOT NULL,
    name VARCHAR(128) NOT NULL,
    building VARCHAR(64),
    room VARCHAR(64),
    cabinet VARCHAR(64),
    temp_zone VARCHAR(32) NOT NULL,
    capacity DECIMAL(12,2),
    current_usage DECIMAL(12,2),
    hazard_level_allowed VARCHAR(32),
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP,
    created_by VARCHAR(64),
    updated_at TIMESTAMP,
    updated_by VARCHAR(64)
);
