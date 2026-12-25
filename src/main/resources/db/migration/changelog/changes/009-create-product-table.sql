 --liquibase formatted sql

--changeset stockflow:009-create-product-table
CREATE TABLE product(
    id UUID PRIMARY KEY DEFAULT uuidv7(),
    organization_id UUID NOT NULL,
    sku VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    base_uom_id UUID NOT NULL,
    tracking_type VARCHAR(20) NOT NULL,
    expiration_tracking_required BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    created_by UUID,
    updated_by UUID,
    CONSTRAINT uq_organization_sku
    UNIQUE (organization_id, sku),
    CONSTRAINT chk_product_expiration_tracking
        CHECK ( expiration_tracking_required = false
        OR tracking_type <> 'NONE'),
    CONSTRAINT fk_product_organization
    FOREIGN KEY(organization_id) REFERENCES organization(id),
    CONSTRAINT fk_product_base_uom
    FOREIGN KEY(base_uom_id) REFERENCES unit_of_measure(id)
    ON DELETE RESTRICT,
    CONSTRAINT chk_product_status CHECK (status IN ('ACTIVE', 'DISCONTINUED')),
    CONSTRAINT chk_product_tracking_type CHECK (tracking_type IN (
            'NONE', 'LOT', 'SERIAL', 'LOT_AND_SERIAL'
    ))
);
