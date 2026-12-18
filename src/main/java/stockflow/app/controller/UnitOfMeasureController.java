package stockflow.app.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import stockflow.app.dto.uom.CreateCustomUnitRequest;
import stockflow.app.dto.uom.UnitOfMeasureResponse;
import stockflow.app.model.UnitOfMeasure;
import stockflow.app.service.UnitOfMeasureService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/organizations/{organizationId}/units")
public class UnitOfMeasureController {

    private final UnitOfMeasureService unitOfMeasureService;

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
}
