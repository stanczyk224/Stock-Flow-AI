package stockflow.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import stockflow.app.model.WarehouseLocation;

import java.util.Optional;
import java.util.UUID;

public interface WarehouseLocationRepository
        extends JpaRepository<WarehouseLocation, UUID> {

    Optional<WarehouseLocation> findByIdAndWarehouse_Id(
            UUID id,
            UUID warehouseId
    );
}