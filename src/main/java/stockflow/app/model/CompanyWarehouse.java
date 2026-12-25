package stockflow.app.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "company_warehouse")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CompanyWarehouse {

    @EmbeddedId 
    @EqualsAndHashCode.Include
    private CompanyWarehouseId id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("companyId")
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("warehouseId")
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    public static CompanyWarehouse link(Company company, Warehouse warehouse) {
        if (company == null || warehouse == null) {
            throw new IllegalArgumentException(
                    "Company and Warehouse must not be null"
            );
        }

        if (!company.getOrganizationId().equals(warehouse.getOrganizationId())) {
            throw new IllegalArgumentException(
                    "Company and Warehouse must belong to the same organization"
            );
        }

        return CompanyWarehouse.builder()
                .id(new CompanyWarehouseId(company.getId(), warehouse.getId()))
                .organizationId(company.getOrganizationId())
                .company(company)
                .warehouse(warehouse)
                .build();
    }
}
