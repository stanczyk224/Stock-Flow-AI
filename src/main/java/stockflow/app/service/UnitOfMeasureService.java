package stockflow.app.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import stockflow.app.exception.OrganizationNotFoundException;
import stockflow.app.exception.UnitOfMeasureCodeConflictException;
import stockflow.app.exception.UnitOfMeasureNotFoundException;
import stockflow.app.model.Organization;
import stockflow.app.model.UnitOfMeasure;
import stockflow.app.repository.OrganizationRepository;
import stockflow.app.repository.UnitOfMeasureRepository;

@Service
@RequiredArgsConstructor
public class UnitOfMeasureService {

    private final UnitOfMeasureRepository unitOfMeasureRepository;
    private final OrganizationRepository organizationRepository;

    @Transactional(readOnly = true)
    public List<UnitOfMeasure> getGlobalUnits() {
        return unitOfMeasureRepository.findByOrganizationIsNull();
    }

    @Transactional
    public UnitOfMeasure createCustomUnit(
            UUID organizationId,
            String code,
            String name,
            boolean allowFractional) {

        long lockKey = code.hashCode();

        unitOfMeasureRepository.acquireCodeLock(lockKey);

        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(() -> new OrganizationNotFoundException(organizationId));

        boolean customCodeExists = unitOfMeasureRepository
                .existsByCodeAndOrganizationId(code, organizationId);

        if (customCodeExists) {
            throw new UnitOfMeasureCodeConflictException(
                    "Unit with this code already exists: " + code);
        }

        boolean globalCodeExists = unitOfMeasureRepository
                .existsByCodeAndOrganizationIsNull(code);

        if (globalCodeExists) {
            throw new UnitOfMeasureCodeConflictException(
                    "Global unit with this code already exists: " + code);
        }

        UnitOfMeasure unitOfMeasure = UnitOfMeasure.createCustom(
                organization, code, name, allowFractional);

        return unitOfMeasureRepository.save(unitOfMeasure);
    }

    @Transactional(readOnly = true)
    public List<UnitOfMeasure> getAvailableUnits(UUID organizationId) {
        if (!organizationRepository.existsById(organizationId)) {
            throw new OrganizationNotFoundException(organizationId);
        }

        return unitOfMeasureRepository.findAvailableUnits(organizationId);
    }

    @Transactional
    public UnitOfMeasure renameCustomUnit(
            UUID organizationId,
            UUID unitId,
            String newName) {

        UnitOfMeasure uom = unitOfMeasureRepository
                .findByIdAndOrganizationId(unitId, organizationId)
                .orElseThrow(() -> new UnitOfMeasureNotFoundException(unitId, organizationId));

        uom.rename(newName);

        return uom;
    }

    @Transactional
    public UnitOfMeasure renameGlobalUnit(UUID unitId, String newName) {
        UnitOfMeasure uom = unitOfMeasureRepository.findByIdAndOrganizationIsNull(unitId)
                .orElseThrow(() -> new UnitOfMeasureNotFoundException(unitId));
        uom.rename(newName);

        return uom;
    }

    @Transactional
    public UnitOfMeasure createGlobalUnit(
            String code,
            String name,
            boolean allowFractional) {
        long lockKey = code.hashCode();

        unitOfMeasureRepository.acquireCodeLock(lockKey);

        if (unitOfMeasureRepository.existsByCode(code)) {
            throw new UnitOfMeasureCodeConflictException("Unit with code: " + code + " already exists");
        }
        UnitOfMeasure uom = UnitOfMeasure.createGlobal(code, name, allowFractional);
        return unitOfMeasureRepository.save(uom);

    }

    @Transactional
    public void deleteGlobalUnit(UUID unitId) {
        UnitOfMeasure uom = unitOfMeasureRepository.findByIdAndOrganizationIsNull(unitId)
            .orElseThrow(() -> new UnitOfMeasureNotFoundException(unitId));
        unitOfMeasureRepository.delete(uom);
    }

    @Transactional
    public void deleteCustomUnit(UUID organizationId, UUID unitId) {
        UnitOfMeasure uom = unitOfMeasureRepository.findByIdAndOrganizationId(unitId, organizationId)
            .orElseThrow(() -> new UnitOfMeasureNotFoundException(unitId, organizationId));
        unitOfMeasureRepository.delete(uom);
    }
}
