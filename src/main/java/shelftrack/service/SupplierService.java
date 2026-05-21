package shelftrack.service;

import java.util.List;
import shelftrack.model.Supplier;
import shelftrack.repository.ProductRepository;
import shelftrack.repository.SupplierRepository;
import shelftrack.service.exception.DeleteRestrictedException;
import shelftrack.service.exception.EntityNotFoundException;
import shelftrack.service.exception.ValidationException;

public class SupplierService {

    private static final String FIRST_NAME_REQUIRED = "Ім’я постачальника є обов’язковим";
    private static final String LAST_NAME_REQUIRED = "Прізвище постачальника є обов’язковим";
    private static final String SUPPLIER_HAS_PRODUCTS = "Постачальник має пов’язані товари";
    private static final String RECORD_NOT_FOUND = "Запис не знайдено";

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public SupplierService(SupplierRepository supplierRepository, ProductRepository productRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    public Supplier createSupplier(Supplier supplier) {
        validateSupplier(supplier);
        return supplierRepository.save(supplier);
    }

    public Supplier updateSupplier(Supplier supplier) {
        validateSupplier(supplier);
        requireExistingSupplier(supplier.getId());

        if (!supplierRepository.update(supplier)) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
        return supplier;
    }

    public void deleteSupplier(int supplierId) {
        requireExistingSupplier(supplierId);

        if (!productRepository.findBySupplierId(supplierId).isEmpty()) {
            throw new DeleteRestrictedException(SUPPLIER_HAS_PRODUCTS);
        }

        if (!supplierRepository.deleteById(supplierId)) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
    }

    public Supplier getSupplierById(int supplierId) {
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new EntityNotFoundException(RECORD_NOT_FOUND));
    }

    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    public List<Supplier> searchSuppliers(String keyword) {
        return supplierRepository.searchByKeyword(normalizeKeyword(keyword));
    }

    public List<Supplier> sortByFirstName() {
        return supplierRepository.findAllSortedByFirstName();
    }

    public List<Supplier> sortByLastName() {
        return supplierRepository.findAllSortedByLastName();
    }

    private void validateSupplier(Supplier supplier) {
        if (supplier == null || isBlank(supplier.getFirstName())) {
            throw new ValidationException(FIRST_NAME_REQUIRED);
        }
        if (isBlank(supplier.getLastName())) {
            throw new ValidationException(LAST_NAME_REQUIRED);
        }
    }

    private void requireExistingSupplier(Integer supplierId) {
        if (supplierId == null || supplierRepository.findById(supplierId).isEmpty()) {
            throw new EntityNotFoundException(RECORD_NOT_FOUND);
        }
    }

    private String normalizeKeyword(String keyword) {
        return keyword == null ? "" : keyword.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
