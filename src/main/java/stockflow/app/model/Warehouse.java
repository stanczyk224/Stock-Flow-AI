package stockflow.app.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import stockflow.app.enums.WarehouseStatus;
import stockflow.app.enums.WarehouseType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "warehouse",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_warehouse_id_org",
                        columnNames = {"id", "organization_id"}
                ),
                @UniqueConstraint(
                        name = "uq_warehouse_org_code",
                        columnNames = {"organization_id", "code"}
                )
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "code", length = 50, nullable = false)
    private String code;

    @Column(name = "name", length = 150, nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "warehouse_type", length = 30, nullable = false)
    private WarehouseType warehouseType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    @Builder.Default
    private WarehouseStatus status = WarehouseStatus.ACTIVE;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "country_code", nullable = false)
    private String countryCode;

    @Column(name = "region", length = 150)
    private String region;

    @Column(name = "city", length = 150)
    private String city;

    @Column(name = "address_line", length = 255, nullable = false)
    private String addressLine;

    @Column(name = "address_line_2", length = 255)
    private String addressLine2;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "timezone", length = 64, nullable = false)
    @Builder.Default
    private String timezone = "UTC";

    @Column(name = "volume_capacity_m3", precision = 14, scale = 3)
    private BigDecimal volumeCapacityM3;

    @Column(name = "pallet_capacity")
    private Integer palletCapacity;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private UUID createdBy;

    @LastModifiedBy
    @Column(name = "updated_by")
    private UUID updatedBy;
}