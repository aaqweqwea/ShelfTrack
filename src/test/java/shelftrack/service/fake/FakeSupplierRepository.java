package shelftrack.service.fake;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import shelftrack.model.Supplier;
import shelftrack.repository.SupplierRepository;

public class FakeSupplierRepository implements SupplierRepository {

    private final Map<Integer, Supplier> storage = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Supplier save(Supplier supplier) {
        Supplier storedSupplier = copy(supplier);
        storedSupplier.setId(nextId++);
        storage.put(storedSupplier.getId(), storedSupplier);
        return copy(storedSupplier);
    }

    @Override
    public boolean update(Supplier supplier) {
        if (supplier.getId() == null || !storage.containsKey(supplier.getId())) {
            return false;
        }
        storage.put(supplier.getId(), copy(supplier));
        return true;
    }

    @Override
    public boolean deleteById(int id) {
        return storage.remove(id) != null;
    }

    @Override
    public Optional<Supplier> findById(int id) {
        return Optional.ofNullable(storage.get(id)).map(this::copy);
    }

    @Override
    public List<Supplier> findAll() {
        return storage.values().stream().map(this::copy).toList();
    }

    @Override
    public List<Supplier> searchByKeyword(String keyword) {
        String normalized = normalize(keyword);
        return storage.values().stream()
                .filter(supplier -> contains(supplier.getFirstName(), normalized)
                        || contains(supplier.getLastName(), normalized)
                        || contains(supplier.getCompanyName(), normalized)
                        || contains(supplier.getPhone(), normalized)
                        || contains(supplier.getEmail(), normalized)
                        || contains(supplier.getNote(), normalized))
                .map(this::copy)
                .toList();
    }

    @Override
    public List<Supplier> findAllSortedByFirstName() {
        return storage.values().stream()
                .sorted((left, right) -> {
                    int compareByFirstName = normalize(left.getFirstName()).compareTo(normalize(right.getFirstName()));
                    if (compareByFirstName != 0) {
                        return compareByFirstName;
                    }
                    return normalize(left.getLastName()).compareTo(normalize(right.getLastName()));
                })
                .map(this::copy)
                .toList();
    }

    @Override
    public List<Supplier> findAllSortedByLastName() {
        return storage.values().stream()
                .sorted((left, right) -> {
                    int compareByLastName = normalize(left.getLastName()).compareTo(normalize(right.getLastName()));
                    if (compareByLastName != 0) {
                        return compareByLastName;
                    }
                    return normalize(left.getFirstName()).compareTo(normalize(right.getFirstName()));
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

    private Supplier copy(Supplier supplier) {
        return new Supplier(
                supplier.getId(),
                supplier.getFirstName(),
                supplier.getLastName(),
                supplier.getCompanyName(),
                supplier.getPhone(),
                supplier.getEmail(),
                supplier.getNote()
        );
    }
}
