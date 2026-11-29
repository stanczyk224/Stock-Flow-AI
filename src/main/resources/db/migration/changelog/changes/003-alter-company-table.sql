--liquibase formatted sql

--changeset stockflow:add-company-composite-unique

ALTER TABLE company
ADD CONSTRAINT uq_company_id_org
UNIQUE (id, organization_id);