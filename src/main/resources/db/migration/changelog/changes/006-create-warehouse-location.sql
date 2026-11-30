--liquibase formatted sql

--changeset stockflow:006-create-warehouse-location

CREATE TABLE warehouse_location(
    id UUID NOT NULL,
    warehouse_id UUID NOT NULL,
    parent_id UUID,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    location_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    CONSTRAINT pk_warehouse_location PRIMARY KEY (id),
    CONSTRAINT fk_warehouse_location_warehouse
    FOREIGN KEY (warehouse_id)
    REFERENCES warehouse(id),
    CONSTRAINT uq_warehouse_location_warehouse_code
    UNIQUE (warehouse_id, code),
    CONSTRAINT uq_warehouse_location_id_warehouse
    UNIQUE (id, warehouse_id),
    CONSTRAINT fk_warehouse_location_parent
    FOREIGN KEY (parent_id, warehouse_id)
    REFERENCES warehouse_location(id, warehouse_id)
);