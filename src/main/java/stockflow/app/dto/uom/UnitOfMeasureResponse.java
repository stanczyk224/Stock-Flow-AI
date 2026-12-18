package stockflow.app.dto.uom;

import java.util.UUID;
import stockflow.app.model.UnitOfMeasure;

public record UnitOfMeasureResponse(
        UUID id,
        UUID organizationId,
        String code,
        String name,
        boolean allowFractional) {

    public static UnitOfMeasureResponse from(UnitOfMeasure uom) {
        return new UnitOfMeasureResponse(
                uom.getId(),
                uom.getOrganization() == null
                        ? null
                        : uom.getOrganization().getId(),
                uom.getCode(),
                uom.getName(),
                uom.isAllowFractional());
    }
}
