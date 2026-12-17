package stockflow.app.validation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import stockflow.app.enums.LocationStatus;
import stockflow.app.enums.LocationType;
import stockflow.app.model.WarehouseLocation;
import stockflow.app.repository.WarehouseLocationRepository;

import java.util.EnumSet;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WarehouseLocationValidator {

    private final WarehouseLocationRepository locationRepository;

    public void validateParent(
            UUID warehouseId,
            LocationType childType,
            UUID parentId,
            UUID currentLocationId
    ) {
        // Only ZONE can be a root location.
        if (parentId == null) {
            if (childType != LocationType.ZONE) {
                throw new IllegalArgumentException(
                        "Only ZONE locations can be root locations"
                );
            }
            return;
        }

        // A location cannot be its own parent.
        if (parentId.equals(currentLocationId)) {
            throw new IllegalArgumentException(
                    "A location cannot be its own parent"
            );
        }

        // Parent must belong to the same warehouse.
        WarehouseLocation parent = locationRepository
                .findByIdAndWarehouse_Id(parentId, warehouseId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Parent location does not exist in this warehouse"
                ));

        // Validate the parent-child type combination.
        if (!isAllowedParent(childType, parent.getLocationType())) {
            throw new IllegalArgumentException(
                    parent.getLocationType()
                            + " cannot be the parent of "
                            + childType
            );
        }

        // Prevent circular hierarchy references.
        validateNoCycle(parent, currentLocationId);
    }

    private boolean isAllowedParent(
            LocationType child,
            LocationType parent
    ) {
        return switch (child) {
            case ZONE -> false;

            case AISLE ->
                    parent == LocationType.ZONE;

            case RACK ->
                    EnumSet.of(
                            LocationType.ZONE,
                            LocationType.AISLE
                    ).contains(parent);

            case SHELF ->
                    EnumSet.of(
                            LocationType.ZONE,
                            LocationType.AISLE,
                            LocationType.RACK
                    ).contains(parent);

            case BIN ->
                    EnumSet.of(
                            LocationType.ZONE,
                            LocationType.AISLE,
                            LocationType.RACK,
                            LocationType.SHELF
                    ).contains(parent);
        };
    }

    private void validateNoCycle(
            WarehouseLocation parent,
            UUID currentLocationId
    ) {
        WarehouseLocation ancestor = parent;

        while (ancestor != null) {

            if (ancestor.getId().equals(currentLocationId)) {
                throw new IllegalArgumentException(
                        "This parent assignment would create a hierarchy cycle"
                );
            }

            ancestor = ancestor.getParent();
        }
    }

    public void validateOperationalAvailability(
            WarehouseLocation location
    ) {
        WarehouseLocation current = location;

        // A child cannot be used if it or any of its ancestors
        // is inactive or blocked.
        while (current != null) {

            if (current.getStatus() != LocationStatus.ACTIVE) {
                throw new IllegalStateException(
                        "Location " + current.getCode()
                                + " is not available for warehouse operations"
                );
            }

            current = current.getParent();
        }
    }
}
