package stockflow.app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stockflow.app.enums.LocationStatus;
import stockflow.app.model.WarehouseLocation;
import stockflow.app.repository.WarehouseLocationRepository;
import stockflow.app.validation.WarehouseLocationValidator;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class WarehouseLocationService {

    private final WarehouseLocationRepository locationRepository;
    private final WarehouseLocationValidator locationValidator;

    public WarehouseLocation changeParent(
            UUID locationId,
            UUID newParentId
    ) {
        WarehouseLocation location = locationRepository
                .findById(locationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Location not found"
                ));

        UUID warehouseId = location.getWarehouse().getId();

        locationValidator.validateParent(
                warehouseId,
                location.getLocationType(),
                newParentId,
                location.getId()
        );

        WarehouseLocation newParent = null;

        if (newParentId != null) {
            newParent = locationRepository
                    .findByIdAndWarehouse_Id(newParentId, warehouseId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Parent location not found"
                    ));
        }

        location.setParent(newParent);

        return locationRepository.save(location);
    }

    public WarehouseLocation changeStatus(
            UUID locationId,
            LocationStatus newStatus
    ) {
        WarehouseLocation location = locationRepository
                .findById(locationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Location not found"
                ));

        // No inventory check here.
        // Existing stock remains in this location.
        location.setStatus(newStatus);

        return locationRepository.save(location);
    }
}
