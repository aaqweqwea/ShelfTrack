package shelftrack.service;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import shelftrack.model.StockOperation;
import shelftrack.service.fake.FakeStockOperationRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class StockOperationServiceTest {

    private FakeStockOperationRepository stockOperationRepository;
    private StockOperationService stockOperationService;

    @BeforeEach
    void setUp() {
        stockOperationRepository = new FakeStockOperationRepository();
        stockOperationService = new StockOperationService(stockOperationRepository);
    }

    @Test
    void shouldAddOperationSuccessfully() {
        StockOperation savedOperation = stockOperationService.addOperation(5, 7, "Надходження");

        assertNotNull(savedOperation.getId());
        assertEquals(5, savedOperation.getProductId());
        assertEquals(7, savedOperation.getChangeValue());
        assertEquals("Надходження", savedOperation.getReason());
        assertNotNull(savedOperation.getOperationDate());
    }

    @Test
    void shouldReturnAllOperationsByProduct() {
        stockOperationService.addOperation(2, 3, "Надходження");
        stockOperationService.addOperation(2, -1, "Коригування");
        stockOperationService.addOperation(4, 8, "Надходження");

        List<StockOperation> operations = stockOperationService.getOperationsByProduct(2);

        assertEquals(2, operations.size());
    }
}
