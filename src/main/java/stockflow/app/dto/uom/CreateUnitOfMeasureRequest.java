package stockflow.app.dto.uom;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUnitOfMeasureRequest(
        @NotBlank
        @Size(max = 20)
        String code,
        @NotBlank
        @Size(max = 100)
        String name,
        @NotNull
        Boolean allowFractional) {
}
