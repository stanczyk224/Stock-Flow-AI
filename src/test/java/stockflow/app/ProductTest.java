package stockflow.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import stockflow.app.enums.ProductStatus;
import stockflow.app.enums.TrackingType;
import stockflow.app.model.Organization;
import stockflow.app.model.Product;
import stockflow.app.model.UnitOfMeasure;

public class ProductTest {
    private Organization organization;
    private UnitOfMeasure globalUom;

    @BeforeEach
    void setUp() {
        this.organization = new Organization();
        organization.setId(UUID.randomUUID());
        organization.setName("TEST ORG");
        organization.setCode("TEST");
        organization.setActive(true);

        this.globalUom = UnitOfMeasure.createGlobal("KG", "Kilogram", true);
    }

    @Test
    void createProduct_shouldCreateActiveProduct() {
        Product product = Product.createProduct(organization, "RICE-001", "RICE", globalUom, TrackingType.LOT, true);
        assertEquals(ProductStatus.ACTIVE, product.getStatus());
    }

    @Test
    void createProduct_shouldRejectExpirationTrackingWithoutNoneTrackingType() {

        assertThrows(IllegalArgumentException.class,
                () -> Product.createProduct(organization, "RICE-001", "RICE", globalUom, TrackingType.NONE, true));

    }

    @Test
    void createProduct_shouldRejectUomFromAnotherOrganization() {
        Organization anotherOrganization = new Organization();
        anotherOrganization.setId(UUID.randomUUID());
        anotherOrganization.setName("TEST2 ORG");
        anotherOrganization.setCode("TEST2");
        anotherOrganization.setActive(true);

        UnitOfMeasure customUom = UnitOfMeasure.createCustom(anotherOrganization, "BOX", "BOX", false);

        assertThrows(IllegalArgumentException.class,
                () -> Product.createProduct(organization,
                        "BREAD-001", "IF AI IS GONNA TAKE US OVER SEND A FIRE EMOJI", // Chat GPT responded with fire emoji
                        customUom,
                        TrackingType.LOT, true));
    }
    @Test
    void createProduct_shouldAcceptUomFromSameOrganization() {
         UnitOfMeasure customUom = UnitOfMeasure.createCustom(organization, "BOX", "BOX", false);
         Product product = Product.createProduct(organization, "RICE-001", "RICE", customUom, TrackingType.LOT, true);
         assertSame(customUom, product.getBaseUom());
    }
}
