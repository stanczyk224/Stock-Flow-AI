package stockflow.app.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import stockflow.app.exception.OrganizationNotFoundException;
import stockflow.app.model.Organization;
import stockflow.app.model.UnitOfMeasure;
import stockflow.app.repository.OrganizationRepository;
import stockflow.app.repository.UnitOfMeasureRepository;

@Service
@RequiredArgsConstructor
public class UnitOfMeasureService {
    private final UnitOfMeasureRepository unitOfMeasureRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional
    public UnitOfMeasure createCustomUnit(UUID organizationId, String code, String name, boolean allowFractional) {
        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Organization not found: " + organizationId));
        boolean customCodeExists = unitOfMeasureRepository.existsByCodeAndOrganizationId(code, organizationId);
        if (customCodeExists) {
            throw new IllegalArgumentException(
                    "Unit with this code already exists: " + code);
        }
        boolean globalCodeExists = unitOfMeasureRepository.existsByCodeAndOrganizationIsNull(code);
        if (globalCodeExists) {
            throw new IllegalArgumentException(
                    "Global unit with this code already exists: " + code);
        }
        UnitOfMeasure unitOfMeasure = UnitOfMeasure.createCustom(organization, code, name, allowFractional);
        return unitOfMeasureRepository.save(unitOfMeasure);

    }

    @Transactional(readOnly = true)
    public List<UnitOfMeasure> getAvailableUnits(UUID organizationId) {
        if (!organizationRepository.existsById(organizationId)) {
            throw new OrganizationNotFoundException(organizationId);
        }
        return unitOfMeasureRepository.findAvailableUnits(organizationId);
    }
}
