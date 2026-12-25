package stockflow.app.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.*;
import stockflow.app.enums.ProductStatus;
import stockflow.app.enums.TrackingType;

@Entity
@Table(name = "product")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false, updatable = false)
    private Organization organization;

    @Column(name = "sku", nullable = false, length = 100)
    @Size(max = 100)
    private String sku;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "base_uom_id", nullable = false)
    private UnitOfMeasure baseUom;

    @Column(name = "tracking_type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private TrackingType trackingType;

    @Column(name = "expiration_tracking_required", nullable = false)
    private boolean expirationTrackingRequired;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "created_by", updatable = false)
    private UUID createdBy;

    @Column(name = "updated_by")
    private UUID updatedBy;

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

    private static void validateName(String name) {
        if (name == null || name.isBlank() || name.length() > 255) {
            throw new IllegalArgumentException(
                    "Product name must contain between 1 and 255 characters and must not be blank");
        }
    }

    private static void validateSku(String sku) {
        if (sku == null || sku.isBlank() || sku.length() > 100)
            throw new IllegalArgumentException(
                    "Product sku must contain between 1 and 100 characters and must not be blank");
    }

    private static void validateTracking(
            TrackingType trackingType,
            boolean expirationTrackingRequired) {
        if (trackingType == null) {
            throw new IllegalArgumentException(
                    "Product tracking type must not be null");
        }
        if (expirationTrackingRequired && trackingType == TrackingType.NONE) {
            throw new IllegalArgumentException(
                    "Expiration tracking requires LOT, SERIAL or LOT_AND_SERIAL tracking type");
        }
    }

    private static void validateBaseUom(
            Organization organization,
            UnitOfMeasure baseUom) {

        Organization owner = baseUom.getOrganization();

        if (owner == null) {
            return;
        }

        UUID productOrgId = organization.getId();
        UUID uomOrgId = owner.getId();

        if (productOrgId == null
                || uomOrgId == null
                || !productOrgId.equals(uomOrgId)) {
            throw new IllegalArgumentException(
                    "Base unit of measure must be global or belong to the product's organization");
        }
    }

    private Product(
            Organization organization,
            String sku,
            String name,
            UnitOfMeasure baseUom,
            TrackingType trackingType,
            boolean expirationTrackingRequired) {
        validateName(name);
        validateSku(sku);
        validateTracking(trackingType, expirationTrackingRequired);
        if (organization == null) {
            throw new IllegalArgumentException(
                    "Product organization must not be null");
        }
        if (baseUom == null) {
            throw new IllegalArgumentException(
                    "Product base unit of measure must not be null");
        }
        validateBaseUom(organization, baseUom);

        this.organization = organization;
        this.sku = sku;
        this.name = name;
        this.baseUom = baseUom;
        this.status = ProductStatus.ACTIVE;
        this.trackingType = trackingType;
        this.expirationTrackingRequired = expirationTrackingRequired;
    }

    public void rename(String name) {
        validateName(name);
        this.name = name;
    }

    public void changeSku(String sku) {
        validateSku(sku);
        this.sku = sku;
    }

    public void discontinue() {
        if(this.status == ProductStatus.DISCONTINUED) {
            return;
        }
        this.status = ProductStatus.DISCONTINUED;
    }

    public void reactivate() {
        if(this.status == ProductStatus.ACTIVE) {
            return;
        }
        this.status = ProductStatus.ACTIVE;
    }

    public static Product createProduct(
            Organization organization,
            String sku,
            String name,
            UnitOfMeasure baseUom,
            TrackingType trackingType,
            boolean expirationTrackingRequired) {
        return new Product(organization, sku, name, baseUom, trackingType, expirationTrackingRequired);
    }
}
