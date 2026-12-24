package stockflow.app.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import stockflow.app.dto.uom.CreateUnitOfMeasureRequest;
import stockflow.app.dto.uom.RenameUnitOfMeasureRequest;
import stockflow.app.dto.uom.UnitOfMeasureResponse;
import stockflow.app.model.UnitOfMeasure;
import stockflow.app.service.UnitOfMeasureService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/units")
public class AdminUnitOfMeasureController {
    private final UnitOfMeasureService unitOfMeasureService;

    @GetMapping
    public ResponseEntity<List<UnitOfMeasureResponse>> getGlobalUnit() {
        List<UnitOfMeasure> uoms = unitOfMeasureService.getGlobalUnits();

        List<UnitOfMeasureResponse> responses = uoms.stream()
                .map(UnitOfMeasureResponse::from)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<UnitOfMeasureResponse> createGlobalUnit(
            @Valid @RequestBody CreateUnitOfMeasureRequest request) {

        UnitOfMeasure uom = unitOfMeasureService.createGlobalUnit(request.code(), request.name(),
                request.allowFractional());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UnitOfMeasureResponse.from(uom));
    }

    @PatchMapping("/{unitId}")
    public ResponseEntity<UnitOfMeasureResponse> renameGlobalUnit(
            @PathVariable("unitId") UUID unitId,
            @Valid @RequestBody RenameUnitOfMeasureRequest request) {
        UnitOfMeasure uom = unitOfMeasureService.renameGlobalUnit(unitId, request.name());
        return ResponseEntity.ok(UnitOfMeasureResponse.from(uom));
    }

    @DeleteMapping("/{unitId}")
    public ResponseEntity<Void> deleteGlobalUnit(
            @PathVariable("unitId") UUID unitId) {
        unitOfMeasureService.deleteGlobalUnit(unitId);

        return ResponseEntity.noContent().build();
    }

}
