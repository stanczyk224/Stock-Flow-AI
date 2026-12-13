--liquibase formatted sql

--changeset stockflow:007-create-unit-of-measure-table

CREATE TABLE unit_of_measure(
    id UUID NOT NULL,
    organization_id UUID,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    allow_fractional BOOLEAN NOT NULL,
    CONSTRAINT pk_unit_of_measure PRIMARY KEY (id),
    CONSTRAINT fk_unit_of_measure_organization
    FOREIGN KEY (organization_id)
    REFERENCES organization(id),
    CONSTRAINT uq_code_organization_id
    UNIQUE NULLS NOT DISTINCT (organization_id, code)
);