package shelftrack.service;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import shelftrack.model.Product;
import shelftrack.model.Supplier;
import shelftrack.service.exception.DeleteRestrictedException;
import shelftrack.service.exception.ValidationException;
import shelftrack.service.fake.FakeProductRepository;
import shelftrack.service.fake.FakeSupplierRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SupplierServiceTest {

    private FakeSupplierRepository supplierRepository;
    private FakeProductRepository productRepository;
    private SupplierService supplierService;

    @BeforeEach
    void setUp() {
        supplierRepository = new FakeSupplierRepository();
        productRepository = new FakeProductRepository();
        supplierService = new SupplierService(supplierRepository, productRepository);
    }

    @Test
    void shouldCreateSupplierSuccessfully() {
        Supplier supplier = new Supplier(null, "Іван", "Коваль", "TechSupply", "0501234567", null, null);

        Supplier savedSupplier = supplierService.createSupplier(supplier);

        assertNotNull(savedSupplier.getId());
        assertEquals("Іван", savedSupplier.getFirstName());
    }

    @Test
    void shouldRejectBlankSupplierFirstName() {
        Supplier supplier = new Supplier(null, " ", "Коваль", null, null, null, null);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> supplierService.createSupplier(supplier));

        assertEquals("Ім’я постачальника є обов’язковим", exception.getMessage());
    }

    @Test
    void shouldRejectBlankSupplierLastName() {
        Supplier supplier = new Supplier(null, "Іван", " ", null, null, null, null);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> supplierService.createSupplier(supplier));

        assertEquals("Прізвище постачальника є обов’язковим", exception.getMessage());
    }

    @Test
    void shouldRestrictSupplierDeletionWhenProductsExist() {
        Supplier supplier = supplierService.createSupplier(
                new Supplier(null, "Олег", "Марченко", "SupplyHub", null, null, null)
        );
        productRepository.save(new Product(null, 1, supplier.getId(), "Маршрутизатор", "TP-Link", 1800, 5, null));

        DeleteRestrictedException exception = assertThrows(DeleteRestrictedException.class,
                () -> supplierService.deleteSupplier(supplier.getId()));

        assertEquals("Постачальник має пов’язані товари", exception.getMessage());
    }

    @Test
    void shouldSearchSuppliersByKeyword() {
        supplierService.createSupplier(new Supplier(null, "Ірина", "Петренко", "Alpha Trade", null, "alpha@test.ua", null));
        supplierService.createSupplier(new Supplier(null, "Тарас", "Бондар", "Beta Goods", null, "beta@test.ua", null));

        List<Supplier> results = supplierService.searchSuppliers("alpha");

        assertEquals(1, results.size());
        assertEquals("Ірина", results.getFirst().getFirstName());
    }

    @Test
    void shouldSortSuppliersByFirstName() {
        supplierService.createSupplier(new Supplier(null, "Яна", "Коваль", null, null, null, null));
        supplierService.createSupplier(new Supplier(null, "Андрій", "Мельник", null, null, null, null));
        supplierService.createSupplier(new Supplier(null, "Олена", "Бондар", null, null, null, null));

        List<Supplier> sortedSuppliers = supplierService.sortByFirstName();

        assertEquals("Андрій", sortedSuppliers.get(0).getFirstName());
        assertEquals("Олена", sortedSuppliers.get(1).getFirstName());
        assertEquals("Яна", sortedSuppliers.get(2).getFirstName());
    }

    @Test
    void shouldSortSuppliersByLastName() {
        supplierService.createSupplier(new Supplier(null, "Марія", "Яценко", null, null, null, null));
        supplierService.createSupplier(new Supplier(null, "Андрій", "Білик", null, null, null, null));
        supplierService.createSupplier(new Supplier(null, "Олена", "Коваль", null, null, null, null));

        List<Supplier> sortedSuppliers = supplierService.sortByLastName();

        assertEquals("Білик", sortedSuppliers.get(0).getLastName());
        assertEquals("Коваль", sortedSuppliers.get(1).getLastName());
        assertEquals("Яценко", sortedSuppliers.get(2).getLastName());
    }
}
