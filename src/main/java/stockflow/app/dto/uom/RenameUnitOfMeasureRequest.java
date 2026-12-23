package stockflow.app.dto.uom;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenameUnitOfMeasureRequest(
        @NotBlank
        @Size(max = 100)
        String name
        ){}
