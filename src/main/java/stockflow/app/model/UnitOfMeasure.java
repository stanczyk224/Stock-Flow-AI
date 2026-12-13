package stockflow.app.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "unit_of_measure")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UnitOfMeasure {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", updatable = false)
    private Organization organization;

    @Column(name = "code", nullable = false, length = 20, updatable = false)
    private String code;

    @Setter
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "allow_fractional", nullable = false, updatable = false)
    private boolean allowFractional;

    private UnitOfMeasure(
            Organization organization,
            String code,
            String name,
            boolean allowFractional
    ) {
        if(code == null || code.isBlank()) throw new IllegalArgumentException();

        if(name == null || name.isBlank()) throw new IllegalArgumentException();


        this.organization = organization;
        this.code = code;
        this.name = name;
        this.allowFractional = allowFractional;
    }

    public static UnitOfMeasure createGlobal(
            String code,
            String name,
            boolean allowFractional
    ) {
        return new UnitOfMeasure(null, code, name, allowFractional);
    }
    public static UnitOfMeasure createCustom (
            Organization organization,
            String code,
            String name,
            boolean allowFractional
    ) {
        Objects.requireNonNull(organization, "Organization must not be null");
        return new UnitOfMeasure(organization, code, name, allowFractional);
    }
}