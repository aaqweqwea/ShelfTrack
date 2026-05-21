package shelftrack.service;

import java.time.LocalDateTime;
import java.util.List;
import shelftrack.model.StockOperation;
import shelftrack.repository.StockOperationRepository;

public class StockOperationService {

    private final StockOperationRepository stockOperationRepository;

    public StockOperationService(StockOperationRepository stockOperationRepository) {
        this.stockOperationRepository = stockOperationRepository;
    }

    public StockOperation addOperation(int productId, int changeValue, String reason) {
        StockOperation stockOperation = new StockOperation();
        stockOperation.setProductId(productId);
        stockOperation.setChangeValue(changeValue);
        stockOperation.setReason(reason);
        stockOperation.setOperationDate(LocalDateTime.now().toString());
        return stockOperationRepository.save(stockOperation);
    }

    public List<StockOperation> getOperationsByProduct(int productId) {
        return stockOperationRepository.findByProductId(productId);
    }

    public List<StockOperation> getAllOperations() {
        return stockOperationRepository.findAllWithProductName();
    }
}
