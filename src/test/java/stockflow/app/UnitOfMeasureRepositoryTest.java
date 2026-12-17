package stockflow.app;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import stockflow.app.repository.UnitOfMeasureRepository;
import org.junit.jupiter.api.Test;
import stockflow.app.model.UnitOfMeasure;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import java.util.List;
import stockflow.app.model.Organization;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
public class UnitOfMeasureRepositoryTest {
    @Autowired
    private UnitOfMeasureRepository unitOfMeasureRepository;
    @Autowired
    private TestEntityManager entityManager;

    @Test
    void save_shouldPersistGlobalUnit() {
        UnitOfMeasure uom = UnitOfMeasure.createGlobal("L", "Liter", true);
        UnitOfMeasure saved = unitOfMeasureRepository.saveAndFlush(uom);
        assertNotNull(saved.getId());
    }

    @Test
    void findAvailableUnits_shouldReturnGlobalAndOrganizationUnits() {
        // Arrange: create two organizations
        Organization orgA = new Organization();
        orgA.setName("Organization A");
        orgA.setCode("ORG-A");
        orgA.setActive(true);
        entityManager.persistAndFlush(orgA);

        Organization orgB = new Organization();
        orgB.setName("Organization B");
        orgB.setCode("ORG-B");
        orgB.setActive(true);
        entityManager.persistAndFlush(orgB);

        // Arrange: create three UOMs
        UnitOfMeasure global = UnitOfMeasure.createGlobal(
                "KG", "Kilogram", true);

        UnitOfMeasure customA = UnitOfMeasure.createCustom(
                orgA, "BOX", "Box", false);

        UnitOfMeasure customB = UnitOfMeasure.createCustom(
                orgB, "PALLET", "Pallet", false);

        unitOfMeasureRepository.saveAllAndFlush(
                List.of(global, customA, customB));

        entityManager.clear();

        // Act: execute our custom repository query
        List<UnitOfMeasure> result = unitOfMeasureRepository.findAvailableUnits(orgA.getId());

        // Assert: verify the returned records
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(u -> u.getCode().equals("KG")));
        assertTrue(result.stream().anyMatch(u -> u.getCode().equals("BOX")));
        assertFalse(result.stream().anyMatch(u -> u.getCode().equals("PALLET")));
    }
}
