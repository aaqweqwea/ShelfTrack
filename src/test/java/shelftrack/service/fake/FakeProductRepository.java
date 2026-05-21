package shelftrack.service.fake;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import shelftrack.model.Product;
import shelftrack.repository.ProductRepository;

public class FakeProductRepository implements ProductRepository {

    private final Map<Integer, Product> storage = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Product save(Product product) {
        Product storedProduct = copy(product);
        storedProduct.setId(nextId++);
        storage.put(storedProduct.getId(), storedProduct);
        return copy(storedProduct);
    }

    @Override
    public boolean update(Product product) {
        if (product.getId() == null || !storage.containsKey(product.getId())) {
            return false;
        }
        storage.put(product.getId(), copy(product));
        return true;
    }

    @Override
    public boolean deleteById(int id) {
        return storage.remove(id) != null;
    }

    @Override
    public Optional<Product> findById(int id) {
        return Optional.ofNullable(storage.get(id)).map(this::copy);
    }

    @Override
    public List<Product> findAll() {
        return storage.values().stream().map(this::copy).toList();
    }

    @Override
    public List<Product> findByCategoryId(int categoryId) {
        return storage.values().stream()
                .filter(product -> product.getCategoryId() == categoryId)
                .map(this::copy)
                .toList();
    }

    @Override
    public List<Product> findBySupplierId(int supplierId) {
        return storage.values().stream()
                .filter(product -> product.getSupplierId() != null && product.getSupplierId() == supplierId)
                .map(this::copy)
                .toList();
    }

    @Override
    public List<Product> searchByKeyword(String keyword) {
        String normalized = normalize(keyword);
        return storage.values().stream()
                .filter(product -> contains(product.getName(), normalized)
                        || contains(product.getBrand(), normalized)
                        || contains(product.getDescription(), normalized))
                .map(this::copy)
                .toList();
    }

    @Override
    public List<Product> findAllSortedByName() {
        return storage.values().stream()
                .sorted((left, right) -> normalize(left.getName()).compareTo(normalize(right.getName())))
                .map(this::copy)
                .toList();
    }

    @Override
    public List<Product> findAllSortedByBrand() {
        return storage.values().stream()
                .sorted((left, right) -> {
                    int compareBrand = normalize(left.getBrand()).compareTo(normalize(right.getBrand()));
                    if (compareBrand != 0) {
                        return compareBrand;
                    }
                    return normalize(left.getName()).compareTo(normalize(right.getName()));
                })
                .map(this::copy)
                .toList();
    }

    @Override
    public List<Product> findAllSortedByPrice() {
        return storage.values().stream()
                .sorted((left, right) -> {
                    int comparePrice = Double.compare(left.getPrice(), right.getPrice());
                    if (comparePrice != 0) {
                        return comparePrice;
                    }
                    return normalize(left.getName()).compareTo(normalize(right.getName()));
                })
                .map(this::copy)
                .toList();
    }

    private boolean contains(String source, String keyword) {
        return normalize(source).contains(keyword);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    private Product copy(Product product) {
        return new Product(
                product.getId(),
                product.getCategoryId(),
                product.getSupplierId(),
                product.getName(),
                product.getBrand(),
                product.getPrice(),
                product.getQuantity(),
                product.getDescription()
        );
    }
}
