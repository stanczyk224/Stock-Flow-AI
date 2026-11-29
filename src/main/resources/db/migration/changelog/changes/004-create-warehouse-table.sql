--liquibase formatted sql

--changeset stockflow:create-warehouse

CREATE TABLE warehouse (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    organization_id UUID NOT NULL,

    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,

    warehouse_type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    country_code CHAR(2) NOT NULL,
    region VARCHAR(150),
    city VARCHAR(150),

    address_line VARCHAR(255) NOT NULL,
    address_line_2 VARCHAR(255),
    postal_code VARCHAR(20),

    latitude NUMERIC(10, 7),
    longitude NUMERIC(10, 7),

    timezone VARCHAR(64) NOT NULL DEFAULT 'UTC',

    volume_capacity_m3 NUMERIC(14, 3),
    pallet_capacity INTEGER,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    created_by UUID,
    updated_by UUID,

    CONSTRAINT fk_warehouse_organization
    FOREIGN KEY (organization_id)
    REFERENCES organization(id)
    ON DELETE RESTRICT,

    CONSTRAINT uq_warehouse_id_org
    UNIQUE (id, organization_id),

    CONSTRAINT uq_warehouse_org_code
    UNIQUE (organization_id, code),

    CONSTRAINT chk_warehouse_country_code
    CHECK (country_code ~ '^[A-Z]{2}$'),

    CONSTRAINT chk_warehouse_latitude
    CHECK (latitude BETWEEN -90 AND 90),

    CONSTRAINT chk_warehouse_longitude
    CHECK (longitude BETWEEN -180 AND 180),

    CONSTRAINT chk_warehouse_coordinates_pair
    CHECK (
    (latitude IS NULL AND longitude IS NULL)
    OR
    (latitude IS NOT NULL AND longitude IS NOT NULL)
),

    CONSTRAINT chk_warehouse_type
    CHECK (
    warehouse_type IN (
        'GENERAL',
        'DISTRIBUTION_CENTER',
        'FULFILLMENT_CENTER',
        'COLD_STORAGE',
        'BONDED',
        'CROSS_DOCK'
    )
),

    CONSTRAINT chk_warehouse_status
    CHECK (
    status IN (
        'ACTIVE',
        'INACTIVE',
        'SUSPENDED',
        'ARCHIVED'
    )
),

    CONSTRAINT chk_warehouse_capacities
    CHECK (
    (volume_capacity_m3 IS NULL OR volume_capacity_m3 >= 0)
    AND
    (pallet_capacity IS NULL OR pallet_capacity >= 0)
)
);

CREATE INDEX idx_warehouse_status
ON warehouse(organization_id, status);