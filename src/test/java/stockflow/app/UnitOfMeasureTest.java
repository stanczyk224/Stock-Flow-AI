package stockflow.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import stockflow.app.model.UnitOfMeasure;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import stockflow.app.model.Organization;
class UnitOfMeasureTest {
    private UnitOfMeasure uom;

    @BeforeEach
    void setUp() {
        uom = UnitOfMeasure.createGlobal("KG", "Kilogram", true);
    }

    @Test
    void createGlobal_shouldCreateUnitWithoutOrganization() {
        UnitOfMeasure uom = UnitOfMeasure.createGlobal(
                "KG", "Kilogram", true);

        assertNull(uom.getOrganization());
        assertEquals("KG", uom.getCode());
        assertEquals("Kilogram", uom.getName());
        assertTrue(uom.isAllowFractional());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "ABCDEFGHIJKLMNOPQRSTU" })
    void createGlobal_shouldRejectInvalidCode(String code) {
        assertThrows(
                IllegalArgumentException.class,
                () -> UnitOfMeasure.createGlobal(code, "Kilogram", true));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "    " })
    void createGlobal_shouldRejectInvalidName(String name) {
        assertThrows(
                IllegalArgumentException.class,
                () -> UnitOfMeasure.createGlobal("KG", name, true));

    }

    @Test
    void createGlobal_shouldRejectNameExceedingMaximumLength() {
        String name = "A".repeat(101);
        assertThrows(
                IllegalArgumentException.class,
                () -> UnitOfMeasure.createGlobal("KG", name, true));
    }

    @Test
    void createGlobal_shouldAcceptNameWithMaximumLength() {
        String name = "A".repeat(100);
        uom.rename(name);
        assertEquals(name, uom.getName());
    }

    @Test
    void createCustom_shouldRejectNullOrganization() {
        assertThrows(
                NullPointerException.class,
                () -> UnitOfMeasure.createCustom(null, "BOX", "box", false));
    }

    @Test
    void createCustom_shouldCreateUnitWithOrganization() {
        Organization organization = new Organization();

        UnitOfMeasure uom = UnitOfMeasure.createCustom(
                organization, "BOX", "Box", false);

        assertSame(organization, uom.getOrganization());
        assertEquals("BOX", uom.getCode());
        assertEquals("Box", uom.getName());
        assertFalse(uom.isAllowFractional());
    }
    @Test
    void rename_shouldUpdateName() {
        uom.rename("kilogram (kg)");
        assertEquals("kilogram (kg)", uom.getName());
    }
}
