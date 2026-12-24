package stockflow.app.exception;

import java.util.UUID;

public class UnitOfMeasureNotFoundException extends RuntimeException {
    public UnitOfMeasureNotFoundException(UUID unitId, UUID organizationId) {
        super("Unit with id " + unitId + " and organization id " + organizationId + " not found");
    }

    public UnitOfMeasureNotFoundException(UUID unitId) {
        super("Global unit of measure not found: " + unitId);
    }
}
