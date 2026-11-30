package stockflow.app.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import stockflow.app.enums.LocationStatus;
import stockflow.app.enums.LocationType;

import java.time.Instant;
import java.util.UUID;

@Builder
@Entity
@Table(name = "warehouse_location",
    uniqueConstraints = {
        @UniqueConstraint(
                name = "uq_warehouseLocation_warehouse_code",
                columnNames = {"warehouse_id", "code"}
        )
    }
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class WarehouseLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", nullable = true)
    private WarehouseLocation parent;
    @Column(name = "code", length = 50, nullable = false)
    private String code;
    @Column(name = "name", length = 150, nullable = false)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "location_type", nullable = false)
    private LocationType locationType;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private LocationStatus status = LocationStatus.ACTIVE;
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
