--liquibase formatted sql

--changeset stockflow:008-rename-constraint-uom

ALTER TABLE unit_of_measure RENAME CONSTRAINT uq_code_organization_id TO uq_unit_of_measure_organization_code;