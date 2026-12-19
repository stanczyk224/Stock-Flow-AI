package stockflow.app.dto;

public record ErrorResponse(
        int status,
        String message
) {}
