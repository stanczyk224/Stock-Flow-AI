package stockflow.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import stockflow.app.model.UnitOfMeasure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UnitOfMeasureRepository extends JpaRepository<UnitOfMeasure, UUID> {
    @Query("""
            SELECT u
            FROM UnitOfMeasure u
            WHERE u.organization.id = :organizationId
               OR u.organization IS NULL
            """)
    List<UnitOfMeasure> findAvailableUnits(
            @Param("organizationId") UUID organizationId);

    @Query("""
            SELECT u
            FROM UnitOfMeasure u
            WHERE u.id = :unitId
                AND (
                     u.organization.id = :organizationId
                     OR u.organization IS NULL
                  )
            """)
    Optional<UnitOfMeasure> findAvailableUnit(
            @Param("unitId") UUID unitId,
            @Param("organizationId") UUID organizationId);

    List<UnitOfMeasure> findByOrganizationIsNull();

    boolean existsByCodeAndOrganizationIsNull(String code);

    Optional<UnitOfMeasure> findByIdAndOrganizationId(
            UUID id,
            UUID organizationId);

    boolean existsByCodeAndOrganizationId(String code, UUID organizationId);

    Optional<UnitOfMeasure> findByIdAndOrganizationIsNull(UUID id);

    boolean existsByCode(String code);

    @Query(nativeQuery = true, value = """
                SELECT pg_advisory_xact_lock(:lockKey)
            """)
    void acquireCodeLock(@Param("lockKey") long lockKey);
}
