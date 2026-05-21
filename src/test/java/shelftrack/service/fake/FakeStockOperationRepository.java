package shelftrack.service.fake;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import shelftrack.model.StockOperation;
import shelftrack.repository.StockOperationRepository;

public class FakeStockOperationRepository implements StockOperationRepository {

    private final Map<Integer, StockOperation> storage = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public StockOperation save(StockOperation stockOperation) {
        StockOperation storedOperation = copy(stockOperation);
        storedOperation.setId(nextId++);
        storage.put(storedOperation.getId(), storedOperation);
        return copy(storedOperation);
    }

    @Override
    public boolean update(StockOperation stockOperation) {
        if (stockOperation.getId() == null || !storage.containsKey(stockOperation.getId())) {
            return false;
        }
        storage.put(stockOperation.getId(), copy(stockOperation));
        return true;
    }

    @Override
    public boolean deleteById(int id) {
        return storage.remove(id) != null;
    }

    @Override
    public Optional<StockOperation> findById(int id) {
        return Optional.ofNullable(storage.get(id)).map(this::copy);
    }

    @Override
    public List<StockOperation> findAll() {
        return storage.values().stream().map(this::copy).toList();
    }

    @Override
    public List<StockOperation> findByProductId(int productId) {
        return storage.values().stream()
                .filter(operation -> operation.getProductId() == productId)
                .map(this::copy)
                .toList();
    }

    @Override
    public List<StockOperation> findAllWithProductName() {
        return storage.values().stream().map(this::copy).toList();
    }

    private StockOperation copy(StockOperation stockOperation) {
        return new StockOperation(
                stockOperation.getId(),
                stockOperation.getProductId(),
                stockOperation.getChangeValue(),
                stockOperation.getReason(),
                stockOperation.getOperationDate(),
                stockOperation.getProductName()
        );
    }
}
