package stockflow.app;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import stockflow.app.exception.UnitOfMeasureCodeConflictException;
import stockflow.app.model.Organization;
import stockflow.app.model.UnitOfMeasure;
import stockflow.app.repository.OrganizationRepository;
import stockflow.app.repository.UnitOfMeasureRepository;
import stockflow.app.service.UnitOfMeasureService;
import static org.junit.jupiter.api.Assertions.assertEquals;
@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class UnitOfMeasureConcurrencyTest {
    @Autowired
    private UnitOfMeasureService unitOfMeasureService;
    @Autowired
    private UnitOfMeasureRepository unitOfMeasureRepository;
    @Autowired
    private OrganizationRepository organizationRepository;

@Test
void createGlobalAndCustomUnitsConcurrently_shouldPreventCodeConflict()
        throws Exception {

    // Arrange
    String code = "TEST_" + UUID.randomUUID().toString().substring(0, 12);

    Organization organization = new Organization();
    organization.setName("TEST Organization");
    organization.setCode(code);

    Organization savedOrg = organizationRepository.save(organization);
    UUID organizationId = savedOrg.getId();

    ExecutorService executor = Executors.newFixedThreadPool(2);
    CountDownLatch readyLatch = new CountDownLatch(2);
    CountDownLatch startLatch = new CountDownLatch(1);

    try {
        // Act
        Future<UnitOfMeasure> globalFuture = executor.submit(() -> {
            readyLatch.countDown();
            startLatch.await();

            return unitOfMeasureService.createGlobalUnit(
                    code, "Global Test Unit", true);
        });

        Future<UnitOfMeasure> customFuture = executor.submit(() -> {
            readyLatch.countDown();
            startLatch.await();

            return unitOfMeasureService.createCustomUnit(
                    organizationId, code, "Custom Test Unit", true);
        });

        assertTrue(readyLatch.await(10, TimeUnit.SECONDS));

        startLatch.countDown();

        int successCount = 0;
        int conflictCount = 0;

        for (Future<UnitOfMeasure> future :
                List.of(globalFuture, customFuture)) {

            try {
                future.get(10, TimeUnit.SECONDS);
                successCount++;
            } catch (ExecutionException e) {
                if (e.getCause() instanceof
                        UnitOfMeasureCodeConflictException) {
                    conflictCount++;
                } else {
                    throw e;
                }
            }
        }

        // Assert
        assertEquals(1, successCount);
        assertEquals(1, conflictCount);

        long persistedCount = unitOfMeasureRepository.findAll()
                .stream()
                .filter(unit -> code.equals(unit.getCode()))
                .count();

        assertEquals(1L, persistedCount);

    } finally {
        executor.shutdownNow();

        assertTrue(
                executor.awaitTermination(10, TimeUnit.SECONDS),
                "Executor did not terminate"
        );

        // Cleanup
        List<UnitOfMeasure> testUnits = unitOfMeasureRepository.findAll()
                .stream()
                .filter(unit -> code.equals(unit.getCode()))
                .toList();

        unitOfMeasureRepository.deleteAll(testUnits);
        organizationRepository.deleteById(organizationId);
    }
}
}
