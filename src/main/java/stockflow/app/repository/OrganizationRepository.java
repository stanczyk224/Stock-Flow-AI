package stockflow.app.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import stockflow.app.model.Organization;

public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

}
