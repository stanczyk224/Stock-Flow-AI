package stockflow.app.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import stockflow.app.model.Product;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    boolean existsByOrganizationIdAndSku(UUID organizationId, String sku);

    Optional<Product> findByIdAndOrganizationId(UUID id, UUID organizationId);

    List<Product> findByOrganizationId(UUID organizationId);

}
