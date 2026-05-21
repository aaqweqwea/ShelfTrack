package shelftrack.repository;

import java.util.List;
import java.util.Optional;
import shelftrack.model.StockOperation;

public interface StockOperationRepository {

    StockOperation save(StockOperation stockOperation);

    boolean update(StockOperation stockOperation);

    boolean deleteById(int id);

    Optional<StockOperation> findById(int id);

    List<StockOperation> findAll();

    List<StockOperation> findByProductId(int productId);

    List<StockOperation> findAllWithProductName();
}
