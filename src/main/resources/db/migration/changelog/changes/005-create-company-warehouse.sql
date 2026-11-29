--liquibase formatted sql

--changeset stockflow:create-company-warehouse

CREATE TABLE company_warehouse (
    company_id UUID NOT NULL,
    warehouse_id UUID NOT NULL,
    organization_id UUID NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_company_warehouse
    PRIMARY KEY (company_id, warehouse_id),

    CONSTRAINT fk_company_warehouse_company
    FOREIGN KEY (company_id, organization_id)
    REFERENCES company(id, organization_id)
    ON DELETE CASCADE,

    CONSTRAINT fk_company_warehouse_warehouse
    FOREIGN KEY (warehouse_id, organization_id)
    REFERENCES warehouse(id, organization_id)
    ON DELETE CASCADE
);

CREATE INDEX idx_company_warehouse_warehouse_id
ON company_warehouse(warehouse_id);

CREATE INDEX idx_company_warehouse_organization_id
ON company_warehouse(organization_id);