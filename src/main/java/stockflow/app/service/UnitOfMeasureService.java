package stockflow.app.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import stockflow.app.model.Organization;
import stockflow.app.model.UnitOfMeasure;
import stockflow.app.repository.OrganizationRepository;
import stockflow.app.repository.UnitOfMeasureRepository;

@Service
@RequiredArgsConstructor
public class UnitOfMeasureService {
    private final UnitOfMeasureRepository unitOfMeasureRepository;
    private final OrganizationRepository organizationRepository;

    public UnitOfMeasure createCustomUnit(UUID organizationId, String code, String name, boolean allowFractional) {
        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Organization not found: " + organizationId));
        
        UnitOfMeasure unitOfMeasure = UnitOfMeasure.createCustom(organization, code, name, allowFractional);
        return unitOfMeasureRepository.save(unitOfMeasure);

    }

}
