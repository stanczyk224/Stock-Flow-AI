package stockflow.app.validation;

public final class DomainValidator {

    private DomainValidator() {
    }

    public static void validateRequiredString(
            String value,
            int maxLength,
            String fieldName) {

        if (value == null || value.isBlank() || value.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " must contain between 1 and "
                            + maxLength + " characters and must not be blank");
        }
    }

    public static <T> void validateRequiredObject(
            T value,
            String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(
                    fieldName + " must not be null");
        }
    }
}
