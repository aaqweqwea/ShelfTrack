package shelftrack.repository;

import java.util.List;
import java.util.Optional;
import shelftrack.model.Supplier;

public interface SupplierRepository {

    Supplier save(Supplier supplier);

    boolean update(Supplier supplier);

    boolean deleteById(int id);

    Optional<Supplier> findById(int id);

    List<Supplier> findAll();

    List<Supplier> searchByKeyword(String keyword);

    List<Supplier> findAllSortedByFirstName();

    List<Supplier> findAllSortedByLastName();
}
