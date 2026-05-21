package shelftrack.repository;

import java.util.List;
import java.util.Optional;
import shelftrack.model.Product;

public interface ProductRepository {

    Product save(Product product);

    boolean update(Product product);

    boolean deleteById(int id);

    Optional<Product> findById(int id);

    List<Product> findAll();

    List<Product> findByCategoryId(int categoryId);

    List<Product> findBySupplierId(int supplierId);

    List<Product> searchByKeyword(String keyword);

    List<Product> findAllSortedByName();

    List<Product> findAllSortedByBrand();

    List<Product> findAllSortedByPrice();
}
