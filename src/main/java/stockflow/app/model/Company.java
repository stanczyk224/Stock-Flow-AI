
package stockflow.app.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import stockflow.app.enums.CompanyStatus;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "company",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_company_id_org",
                        columnNames = {"id", "organization_id"}
                ),
                @UniqueConstraint(
                        name = "uq_company_org_code",
                        columnNames = {"organization_id", "code"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "legal_name", nullable = false)
    private String legalName;

    @Column(name = "display_name", nullable = false, length = 150)
    private String displayName;

    @Column(name = "trade_name", length = 150)
    private String tradeName;

    @Column(name = "tax_id", length = 50)
    private String taxId;

    @Column(name = "registration_number", length = 100)
    private String registrationNumber;

    @Column(name = "legal_address", length = 500)
    private String legalAddress;

    @Column(name = "website")
    private String website;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "contact_phone", length = 30)
    private String contactPhone;

    @Column(name = "contact_person", length = 150)
    private String contactPerson;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "country_code", nullable = false)
    private String countryCode;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "default_currency", nullable = false)
    private String defaultCurrency = "USD";

    @Column(name = "timezone", length = 64, nullable = false)
    private String timezone;

    @Column(name = "locale", length = 10, nullable = false)
    private String locale;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private CompanyStatus status = CompanyStatus.ACTIVE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "updated_by")
    private UUID updatedBy;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getOrganizationId() {
        return organization != null ? organization.getId() : null;
    }
}
