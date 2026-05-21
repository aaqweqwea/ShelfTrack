package shelftrack.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;
import shelftrack.model.Category;
import shelftrack.model.Product;
import shelftrack.model.Supplier;
import shelftrack.service.CategoryService;
import shelftrack.service.ProductService;
import shelftrack.service.SupplierService;

public class ProductTabController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final SupplierService supplierService;
    private final Runnable operationRefreshAction;
    private final TableView<Product> tableView = new TableView<>();
    private final TextField searchField = new TextField();
    private final ComboBox<String> sortComboBox = new ComboBox<>();
    private Map<Integer, String> categoryNames = new HashMap<>();
    private Map<Integer, String> supplierNames = new HashMap<>();

    public ProductTabController(
            ProductService productService,
            CategoryService categoryService,
            SupplierService supplierService,
            Runnable operationRefreshAction
    ) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;
        this.operationRefreshAction = operationRefreshAction;
    }

    public Parent createView() {
        configureTable();
        configureSearchControls();

        Button addButton = createActionButton("Додати", this::handleAdd);
        Button editButton = createActionButton("Редагувати", this::handleEdit);
        Button deleteButton = createActionButton("Видалити", this::handleDelete);
        Button cardButton = createActionButton("Картка товару", this::handleViewCard);
        Button quantityButton = createActionButton("Змінити кількість", this::handleChangeQuantity);
        Button refreshButton = createActionButton("Оновити", this::refreshData);

        HBox actions = new HBox(10, addButton, editButton, deleteButton, cardButton, quantityButton, refreshButton);
        actions.getStyleClass().add("action-row");

        Label sectionTitle = new Label("Товари");
        sectionTitle.getStyleClass().add("section-title");

        VBox content = new VBox(14, sectionTitle, createFilterPanel(), tableView, actions);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        content.setPadding(new Insets(18));

        BorderPane root = new BorderPane(content);
        root.getStyleClass().add("tab-panel");
        return root;
    }

    public void refreshData() {
        refreshReferenceData();
        searchField.clear();
        sortComboBox.getSelectionModel().select("Назва");
        tableView.setItems(FXCollections.observableArrayList(productService.sortByName()));
    }

    private void refreshReferenceData() {
        categoryNames = new HashMap<>();
        for (Category category : categoryService.getAllCategories()) {
            categoryNames.put(category.getId(), category.getName());
        }

        supplierNames = new HashMap<>();
        for (Supplier supplier : supplierService.getAllSuppliers()) {
            supplierNames.put(supplier.getId(), supplier.getFirstName() + " " + supplier.getLastName());
        }
    }

    private void configureTable() {
        tableView.getStyleClass().add("data-table");
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tableView.setPlaceholder(new Label("Список порожній"));

        TableColumn<Product, Number> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()));
        idColumn.setMaxWidth(90);

        TableColumn<Product, String> nameColumn = new TableColumn<>("Назва");
        nameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getName())));
        nameColumn.setMinWidth(170);

        TableColumn<Product, String> brandColumn = new TableColumn<>("Бренд");
        brandColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getBrand())));
        brandColumn.setMinWidth(140);

        TableColumn<Product, String> categoryColumn = new TableColumn<>("Категорія");
        categoryColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                categoryNames.getOrDefault(cellData.getValue().getCategoryId(), "—"))
        );
        categoryColumn.setMinWidth(160);

        TableColumn<Product, String> supplierColumn = new TableColumn<>("Постачальник");
        supplierColumn.setCellValueFactory(cellData -> new SimpleStringProperty(resolveSupplierName(cellData.getValue().getSupplierId())));
        supplierColumn.setMinWidth(180);

        TableColumn<Product, String> priceColumn = new TableColumn<>("Ціна");
        priceColumn.setCellValueFactory(cellData -> new SimpleStringProperty(String.format("%.2f", cellData.getValue().getPrice())));
        priceColumn.setMinWidth(110);

        TableColumn<Product, Number> quantityColumn = new TableColumn<>("Кількість");
        quantityColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getQuantity()));
        quantityColumn.setMinWidth(110);

        TableColumn<Product, String> descriptionColumn = new TableColumn<>("Опис");
        descriptionColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getDescription())));
        descriptionColumn.setMinWidth(220);

        tableView.getColumns().setAll(
                idColumn,
                nameColumn,
                brandColumn,
                categoryColumn,
                supplierColumn,
                priceColumn,
                quantityColumn,
                descriptionColumn
        );
    }

    private void configureSearchControls() {
        searchField.setPromptText("Ключове слово");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());

        sortComboBox.setItems(FXCollections.observableArrayList("Назва", "Бренд", "Ціна"));
        sortComboBox.getSelectionModel().select("Назва");
        sortComboBox.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
    }

    private Parent createFilterPanel() {
        Label searchLabel = new Label("Пошук товарів");
        searchLabel.getStyleClass().add("filter-label");

        Label sortLabel = new Label("Сортування");
        sortLabel.getStyleClass().add("filter-label");

        VBox searchBox = new VBox(6, searchLabel, searchField);
        VBox sortBox = new VBox(6, sortLabel, sortComboBox);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox.setHgrow(searchBox, Priority.ALWAYS);

        HBox filters = new HBox(14, searchBox, spacer, sortBox);
        filters.getStyleClass().add("filter-row");
        return filters;
    }

    private void applyFilters() {
        List<Product> products;
        String keyword = searchField.getText();
        boolean hasKeyword = keyword != null && !keyword.isBlank();

        if (hasKeyword) {
            products = productService.searchProducts(keyword);
        } else {
            products = switch (sortComboBox.getValue()) {
                case "Бренд" -> productService.sortByBrand();
                case "Ціна" -> productService.sortByPrice();
                default -> productService.sortByName();
            };
        }

        tableView.setItems(FXCollections.observableArrayList(products));
    }

    private void handleAdd() {
        showProductForm(null).ifPresent(product -> {
            try {
                productService.createProduct(product);
                refreshData();
                operationRefreshAction.run();
                AlertHelper.showInfo(getWindow(), AlertHelper.SAVE_SUCCESS);
            } catch (RuntimeException exception) {
                AlertHelper.showError(getWindow(), exception.getMessage());
            }
        });
    }

    private void handleEdit() {
        Product selectedProduct = getSelectedProduct();
        if (selectedProduct == null) {
            AlertHelper.showError(getWindow(), AlertHelper.RECORD_NOT_SELECTED);
            return;
        }

        showProductForm(selectedProduct).ifPresent(product -> {
            try {
                productService.updateProduct(product);
                refreshData();
                AlertHelper.showInfo(getWindow(), AlertHelper.SAVE_SUCCESS);
            } catch (RuntimeException exception) {
                AlertHelper.showError(getWindow(), exception.getMessage());
            }
        });
    }

    private void handleDelete() {
        Product selectedProduct = getSelectedProduct();
        if (selectedProduct == null) {
            AlertHelper.showError(getWindow(), AlertHelper.RECORD_NOT_SELECTED);
            return;
        }

        if (!AlertHelper.showDeleteConfirmation(getWindow())) {
            return;
        }

        try {
            productService.deleteProduct(selectedProduct.getId());
            refreshData();
            operationRefreshAction.run();
            AlertHelper.showInfo(getWindow(), AlertHelper.DELETE_SUCCESS);
        } catch (RuntimeException exception) {
            AlertHelper.showError(getWindow(), exception.getMessage());
        }
    }

    private void handleViewCard() {
        Product selectedProduct = getSelectedProduct();
        if (selectedProduct == null) {
            AlertHelper.showError(getWindow(), AlertHelper.RECORD_NOT_SELECTED);
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(getWindow());
        dialog.setTitle("Картка товару");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        GridPane gridPane = new GridPane();
        gridPane.setHgap(12);
        gridPane.setVgap(12);
        gridPane.setPadding(new Insets(18));
        gridPane.addRow(0, new Label("ID"), new Label(String.valueOf(selectedProduct.getId())));
        gridPane.addRow(1, new Label("Назва"), new Label(defaultText(selectedProduct.getName())));
        gridPane.addRow(2, new Label("Бренд"), new Label(defaultText(selectedProduct.getBrand())));
        gridPane.addRow(3, new Label("Категорія"), new Label(resolveCategoryName(selectedProduct.getCategoryId())));
        gridPane.addRow(4, new Label("Постачальник"), new Label(resolveSupplierName(selectedProduct.getSupplierId())));
        gridPane.addRow(5, new Label("Ціна"), new Label(String.format("%.2f", selectedProduct.getPrice())));
        gridPane.addRow(6, new Label("Кількість"), new Label(String.valueOf(selectedProduct.getQuantity())));
        gridPane.addRow(7, new Label("Опис"), createWrappedLabel(defaultText(selectedProduct.getDescription())));

        dialog.getDialogPane().setContent(gridPane);
        dialog.showAndWait();
    }

    private void handleChangeQuantity() {
        Product selectedProduct = getSelectedProduct();
        if (selectedProduct == null) {
            AlertHelper.showError(getWindow(), AlertHelper.RECORD_NOT_SELECTED);
            return;
        }

        showQuantityForm(selectedProduct).ifPresent(quantityChange -> {
            try {
                productService.changeQuantity(selectedProduct.getId(), quantityChange.newQuantity(), quantityChange.reason());
                refreshData();
                operationRefreshAction.run();
                AlertHelper.showInfo(getWindow(), AlertHelper.QUANTITY_UPDATED);
            } catch (RuntimeException exception) {
                AlertHelper.showError(getWindow(), exception.getMessage());
            }
        });
    }

    private Optional<Product> showProductForm(Product sourceProduct) {
        Dialog<Product> dialog = new Dialog<>();
        dialog.initOwner(getWindow());
        dialog.setTitle(sourceProduct == null ? "Додати товар" : "Редагувати товар");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        ButtonType saveButtonType = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        TextField brandField = new TextField();
        ComboBox<Category> categoryComboBox = new ComboBox<>();
        ComboBox<Supplier> supplierComboBox = new ComboBox<>();
        TextField priceField = new TextField();
        TextField quantityField = new TextField();
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);

        categoryComboBox.setItems(FXCollections.observableArrayList(categoryService.getAllCategories()));
        categoryComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Category category) {
                return category == null ? "" : category.getName();
            }

            @Override
            public Category fromString(String string) {
                return null;
            }
        });

        supplierComboBox.setItems(FXCollections.observableArrayList(supplierService.getAllSuppliers()));
        supplierComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Supplier supplier) {
                return supplier == null ? "" : supplier.getFirstName() + " " + supplier.getLastName();
            }

            @Override
            public Supplier fromString(String string) {
                return null;
            }
        });

        if (sourceProduct != null) {
            nameField.setText(sourceProduct.getName());
            brandField.setText(defaultInput(sourceProduct.getBrand()));
            categoryComboBox.getSelectionModel().select(findCategoryById(sourceProduct.getCategoryId(), categoryComboBox.getItems()));
            supplierComboBox.getSelectionModel().select(findSupplierById(sourceProduct.getSupplierId(), supplierComboBox.getItems()));
            priceField.setText(String.valueOf(sourceProduct.getPrice()));
            quantityField.setText(String.valueOf(sourceProduct.getQuantity()));
            descriptionArea.setText(defaultInput(sourceProduct.getDescription()));
        }

        GridPane gridPane = new GridPane();
        gridPane.setHgap(12);
        gridPane.setVgap(12);
        gridPane.setPadding(new Insets(18));
        gridPane.add(new Label("Назва"), 0, 0);
        gridPane.add(nameField, 1, 0);
        gridPane.add(new Label("Бренд"), 0, 1);
        gridPane.add(brandField, 1, 1);
        gridPane.add(new Label("Категорія"), 0, 2);
        gridPane.add(categoryComboBox, 1, 2);
        gridPane.add(new Label("Постачальник"), 0, 3);
        gridPane.add(supplierComboBox, 1, 3);
        gridPane.add(new Label("Ціна"), 0, 4);
        gridPane.add(priceField, 1, 4);
        gridPane.add(new Label("Кількість"), 0, 5);
        gridPane.add(quantityField, 1, 5);
        gridPane.add(new Label("Опис"), 0, 6);
        gridPane.add(descriptionArea, 1, 6);

        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(brandField, Priority.ALWAYS);
        GridPane.setHgrow(categoryComboBox, Priority.ALWAYS);
        GridPane.setHgrow(supplierComboBox, Priority.ALWAYS);
        GridPane.setHgrow(priceField, Priority.ALWAYS);
        GridPane.setHgrow(quantityField, Priority.ALWAYS);
        GridPane.setHgrow(descriptionArea, Priority.ALWAYS);

        dialog.getDialogPane().setContent(gridPane);
        dialog.setResultConverter(buttonType -> {
            if (buttonType != saveButtonType) {
                return null;
            }

            Category selectedCategory = categoryComboBox.getSelectionModel().getSelectedItem();
            Supplier selectedSupplier = supplierComboBox.getSelectionModel().getSelectedItem();
            Integer id = sourceProduct == null ? null : sourceProduct.getId();

            return new Product(
                    id,
                    selectedCategory == null ? 0 : selectedCategory.getId(),
                    selectedSupplier == null ? null : selectedSupplier.getId(),
                    nameField.getText(),
                    emptyToNull(brandField.getText()),
                    parseDouble(priceField.getText()),
                    parseInteger(quantityField.getText()),
                    emptyToNull(descriptionArea.getText())
            );
        });

        return dialog.showAndWait();
    }

    private Optional<QuantityChange> showQuantityForm(Product product) {
        Dialog<QuantityChange> dialog = new Dialog<>();
        dialog.initOwner(getWindow());
        dialog.setTitle("Змінити кількість");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        ButtonType saveButtonType = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        Label productLabel = new Label(defaultText(product.getName()));
        Label currentQuantityLabel = new Label(String.valueOf(product.getQuantity()));
        TextField newQuantityField = new TextField(String.valueOf(product.getQuantity()));
        TextField reasonField = new TextField();

        GridPane gridPane = new GridPane();
        gridPane.setHgap(12);
        gridPane.setVgap(12);
        gridPane.setPadding(new Insets(18));
        gridPane.add(new Label("Товар"), 0, 0);
        gridPane.add(productLabel, 1, 0);
        gridPane.add(new Label("Поточна кількість"), 0, 1);
        gridPane.add(currentQuantityLabel, 1, 1);
        gridPane.add(new Label("Нове значення"), 0, 2);
        gridPane.add(newQuantityField, 1, 2);
        gridPane.add(new Label("Причина"), 0, 3);
        gridPane.add(reasonField, 1, 3);
        GridPane.setHgrow(newQuantityField, Priority.ALWAYS);
        GridPane.setHgrow(reasonField, Priority.ALWAYS);

        dialog.getDialogPane().setContent(gridPane);
        dialog.setResultConverter(buttonType -> {
            if (buttonType != saveButtonType) {
                return null;
            }
            return new QuantityChange(parseInteger(newQuantityField.getText()), emptyToNull(reasonField.getText()));
        });

        return dialog.showAndWait();
    }

    private Button createActionButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("action-button");
        button.setOnAction(event -> action.run());
        return button;
    }

    private Product getSelectedProduct() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    private Window getWindow() {
        return tableView.getScene().getWindow();
    }

    private Category findCategoryById(Integer categoryId, List<Category> categories) {
        if (categoryId == null) {
            return null;
        }
        return categories.stream().filter(category -> category.getId().equals(categoryId)).findFirst().orElse(null);
    }

    private Supplier findSupplierById(Integer supplierId, List<Supplier> suppliers) {
        if (supplierId == null) {
            return null;
        }
        return suppliers.stream().filter(supplier -> supplier.getId().equals(supplierId)).findFirst().orElse(null);
    }

    private String resolveCategoryName(Integer categoryId) {
        return categoryId == null ? "—" : categoryNames.getOrDefault(categoryId, "—");
    }

    private String resolveSupplierName(Integer supplierId) {
        return supplierId == null ? "—" : supplierNames.getOrDefault(supplierId, "—");
    }

    private Label createWrappedLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(360);
        return label;
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim().replace(",", "."));
        } catch (RuntimeException exception) {
            return -1;
        }
    }

    private int parseInteger(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (RuntimeException exception) {
            return -1;
        }
    }

    private String defaultText(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private String defaultInput(String value) {
        return value == null ? "" : value;
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private record QuantityChange(int newQuantity, String reason) {
    }
}
