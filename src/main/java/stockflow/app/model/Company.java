package stockflow.app.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import stockflow.app.enums.CompanyStatus; // Enums for status

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "company")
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
    @Column(name = "display_name", nullable = false,length = 150)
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
    @Column(name = "country_code", length = 2, nullable = false,
    columnDefinition = "CHAR(2) NOT NULL")
    @JdbcTypeCode(SqlTypes.CHAR)
    private String countryCode;
    @Column(name = "default_currency", length = 3, nullable = false,
    columnDefinition = "CHAR(3) DEFAULT 'USD'")
    @JdbcTypeCode(SqlTypes.CHAR)
    private String defaultCurrency = "USD";
    @Column(name = "timezone", length = 64, nullable = false)
    private String timezone;
    @Column(name = "locale", length = 10, nullable = false)
    private String locale;
    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            length = 20,
            nullable = false,
            columnDefinition = "VARCHAR(20) DEFAULT 'ACTIVE'"
    )
    private CompanyStatus status = CompanyStatus.ACTIVE;
    @Column(name = "created_at", nullable = false, updatable = false,
            columnDefinition = "TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL")
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false,
            columnDefinition = "TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL")
    private Instant updatedAt;
    @Column(name = "created_by")
    private UUID createdBy;
    @Column(name = "updated_by")
    private UUID updatedBy;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }
    @PreUpdate
    protected void onUpdate(){
        this.updatedAt = Instant.now();
    }

}
