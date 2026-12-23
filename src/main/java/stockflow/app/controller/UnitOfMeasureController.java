package stockflow.app.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import stockflow.app.dto.uom.CreateCustomUnitRequest;
import stockflow.app.dto.uom.RenameUnitOfMeasureRequest;
import stockflow.app.dto.uom.UnitOfMeasureResponse;
import stockflow.app.model.UnitOfMeasure;
import stockflow.app.service.UnitOfMeasureService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/organizations/{organizationId}/units")
public class UnitOfMeasureController {

    private final UnitOfMeasureService unitOfMeasureService;
    
    private UnitOfMeasureResponse toResponse(UnitOfMeasure uom) {
        return new UnitOfMeasureResponse(
                uom.getId(),
                uom.getOrganization() == null
                    ? null
                    : uom.getOrganization().getId(),
                uom.getCode(),
                uom.getName(),
                uom.isAllowFractional()
                );
    }

    @PostMapping
    public ResponseEntity<UnitOfMeasureResponse> createCustomUnit(
            @PathVariable("organizationId") UUID organizationId,
            @Valid @RequestBody CreateCustomUnitRequest request) {
        UnitOfMeasure uom = unitOfMeasureService.createCustomUnit(
                organizationId,
                request.code(),
                request.name(),
                request.allowFractional());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UnitOfMeasureResponse.from(uom));
    }
    @GetMapping
    public ResponseEntity<List<UnitOfMeasureResponse>> getAvailableUnits(
            @PathVariable("organizationId") UUID organizationId) {
            List<UnitOfMeasure> uoms = unitOfMeasureService.getAvailableUnits(organizationId);
            List<UnitOfMeasureResponse> responses = uoms.stream()
                .map(this::toResponse)
                .toList();
            return ResponseEntity.ok(responses);
            }
    @PatchMapping("/{unitId}")
    public ResponseEntity<UnitOfMeasureResponse> renameUnit(
            @PathVariable("organizationId") UUID organizationId,
            @PathVariable("unitId") UUID unitId,
            @Valid @RequestBody RenameUnitOfMeasureRequest request) {
            UnitOfMeasure uom = unitOfMeasureService.renameCustomUnit(
                    organizationId,
                    unitId,
                    request.name()
                    );
            return ResponseEntity.ok(UnitOfMeasureResponse.from(uom));
            }
}
