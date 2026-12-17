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

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "allow_fractional", nullable = false, updatable = false)
    private boolean allowFractional;

    private UnitOfMeasure(
            Organization organization,
            String code,
            String name,
            boolean allowFractional) {
        validateCode(code); 
        validateName(name);

        this.organization = organization;
        this.code = code;
        this.name = name;
        this.allowFractional = allowFractional;
    }

    private static void validateCode(String code) {
        if (code == null || code.isBlank() || code.length() > 20)
            throw new IllegalArgumentException(
                    "UOM code must contain between 1 and 20 characters and must not be blank");
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank() || name.length() > 100)
            throw new IllegalArgumentException(
                    "UOM name must contain between 1 and 100 characters and must not be blank");
    }

    public void rename(String name) {
        validateName(name);
        this.name = name;
    }

    public static UnitOfMeasure createGlobal(
            String code,
            String name,
            boolean allowFractional) {
        return new UnitOfMeasure(null, code, name, allowFractional);
    }

    public static UnitOfMeasure createCustom(
            Organization organization,
            String code,
            String name,
            boolean allowFractional) {
        Objects.requireNonNull(organization, "Organization must not be null");

        return new UnitOfMeasure(organization, code, name, allowFractional);
    }
}
