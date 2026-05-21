package shelftrack.controller;

import java.util.List;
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
import shelftrack.model.Supplier;
import shelftrack.service.SupplierService;

public class SupplierTabController {

    private final SupplierService supplierService;
    private final Runnable productRefreshAction;
    private final TableView<Supplier> tableView = new TableView<>();
    private final TextField searchField = new TextField();
    private final ComboBox<String> sortComboBox = new ComboBox<>();

    public SupplierTabController(SupplierService supplierService, Runnable productRefreshAction) {
        this.supplierService = supplierService;
        this.productRefreshAction = productRefreshAction;
    }

    public Parent createView() {
        configureTable();
        configureSearchControls();

        Button addButton = createActionButton("Додати", this::handleAdd);
        Button editButton = createActionButton("Редагувати", this::handleEdit);
        Button deleteButton = createActionButton("Видалити", this::handleDelete);
        Button viewButton = createActionButton("Переглянути", this::handleView);
        Button refreshButton = createActionButton("Оновити", this::refreshData);

        HBox actions = new HBox(10, addButton, editButton, deleteButton, viewButton, refreshButton);
        actions.getStyleClass().add("action-row");

        Label sectionTitle = new Label("Постачальники");
        sectionTitle.getStyleClass().add("section-title");

        VBox content = new VBox(14, sectionTitle, createFilterPanel(), tableView, actions);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        content.setPadding(new Insets(18));

        BorderPane root = new BorderPane(content);
        root.getStyleClass().add("tab-panel");
        return root;
    }

    public void refreshData() {
        searchField.clear();
        sortComboBox.getSelectionModel().select("Прізвище");
        tableView.setItems(FXCollections.observableArrayList(supplierService.sortByLastName()));
    }

    private void configureTable() {
        tableView.getStyleClass().add("data-table");
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tableView.setPlaceholder(new Label("Список порожній"));

        TableColumn<Supplier, Number> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()));
        idColumn.setMaxWidth(90);

        TableColumn<Supplier, String> firstNameColumn = new TableColumn<>("Ім’я");
        firstNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFirstName()));

        TableColumn<Supplier, String> lastNameColumn = new TableColumn<>("Прізвище");
        lastNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getLastName()));

        TableColumn<Supplier, String> companyColumn = new TableColumn<>("Організація");
        companyColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getCompanyName())));

        TableColumn<Supplier, String> phoneColumn = new TableColumn<>("Телефон");
        phoneColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getPhone())));

        TableColumn<Supplier, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getEmail())));

        TableColumn<Supplier, String> noteColumn = new TableColumn<>("Примітка");
        noteColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getNote())));

        tableView.getColumns().setAll(
                idColumn,
                firstNameColumn,
                lastNameColumn,
                companyColumn,
                phoneColumn,
                emailColumn,
                noteColumn
        );
    }

    private void configureSearchControls() {
        searchField.setPromptText("Ключове слово");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());

        sortComboBox.setItems(FXCollections.observableArrayList("Ім’я", "Прізвище"));
        sortComboBox.getSelectionModel().select("Прізвище");
        sortComboBox.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
    }

    private Parent createFilterPanel() {
        Label searchLabel = new Label("Пошук постачальників");
        searchLabel.getStyleClass().add("filter-label");

        Label sortLabel = new Label("Сортування");
        sortLabel.getStyleClass().add("filter-label");

        VBox searchBox = new VBox(6, searchLabel, searchField);
        VBox sortBox = new VBox(6, sortLabel, sortComboBox);
        searchBox.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(searchBox, Priority.NEVER);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox.setHgrow(searchBox, Priority.ALWAYS);

        HBox filters = new HBox(14, searchBox, spacer, sortBox);
        filters.getStyleClass().add("filter-row");
        return filters;
    }

    private void applyFilters() {
        List<Supplier> suppliers;
        String keyword = searchField.getText();
        boolean hasKeyword = keyword != null && !keyword.isBlank();

        if (hasKeyword) {
            suppliers = supplierService.searchSuppliers(keyword);
        } else if ("Ім’я".equals(sortComboBox.getValue())) {
            suppliers = supplierService.sortByFirstName();
        } else {
            suppliers = supplierService.sortByLastName();
        }

        tableView.setItems(FXCollections.observableArrayList(suppliers));
    }

    private void handleAdd() {
        showSupplierForm(null).ifPresent(supplier -> {
            try {
                supplierService.createSupplier(supplier);
                refreshData();
                productRefreshAction.run();
                AlertHelper.showInfo(getWindow(), AlertHelper.SAVE_SUCCESS);
            } catch (RuntimeException exception) {
                AlertHelper.showError(getWindow(), exception.getMessage());
            }
        });
    }

    private void handleEdit() {
        Supplier selectedSupplier = getSelectedSupplier();
        if (selectedSupplier == null) {
            AlertHelper.showError(getWindow(), AlertHelper.RECORD_NOT_SELECTED);
            return;
        }

        showSupplierForm(selectedSupplier).ifPresent(supplier -> {
            try {
                supplierService.updateSupplier(supplier);
                refreshData();
                productRefreshAction.run();
                AlertHelper.showInfo(getWindow(), AlertHelper.SAVE_SUCCESS);
            } catch (RuntimeException exception) {
                AlertHelper.showError(getWindow(), exception.getMessage());
            }
        });
    }

    private void handleDelete() {
        Supplier selectedSupplier = getSelectedSupplier();
        if (selectedSupplier == null) {
            AlertHelper.showError(getWindow(), AlertHelper.RECORD_NOT_SELECTED);
            return;
        }

        if (!AlertHelper.showDeleteConfirmation(getWindow())) {
            return;
        }

        try {
            supplierService.deleteSupplier(selectedSupplier.getId());
            refreshData();
            productRefreshAction.run();
            AlertHelper.showInfo(getWindow(), AlertHelper.DELETE_SUCCESS);
        } catch (RuntimeException exception) {
            AlertHelper.showError(getWindow(), exception.getMessage());
        }
    }

    private void handleView() {
        Supplier selectedSupplier = getSelectedSupplier();
        if (selectedSupplier == null) {
            AlertHelper.showError(getWindow(), AlertHelper.RECORD_NOT_SELECTED);
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(getWindow());
        dialog.setTitle("Перегляд постачальника");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        GridPane gridPane = new GridPane();
        gridPane.setHgap(12);
        gridPane.setVgap(12);
        gridPane.setPadding(new Insets(18));
        gridPane.addRow(0, new Label("ID"), new Label(String.valueOf(selectedSupplier.getId())));
        gridPane.addRow(1, new Label("Ім’я"), new Label(defaultText(selectedSupplier.getFirstName())));
        gridPane.addRow(2, new Label("Прізвище"), new Label(defaultText(selectedSupplier.getLastName())));
        gridPane.addRow(3, new Label("Організація"), new Label(defaultText(selectedSupplier.getCompanyName())));
        gridPane.addRow(4, new Label("Телефон"), new Label(defaultText(selectedSupplier.getPhone())));
        gridPane.addRow(5, new Label("Email"), new Label(defaultText(selectedSupplier.getEmail())));
        gridPane.addRow(6, new Label("Примітка"), createWrappedLabel(defaultText(selectedSupplier.getNote())));

        dialog.getDialogPane().setContent(gridPane);
        dialog.showAndWait();
    }

    private Optional<Supplier> showSupplierForm(Supplier sourceSupplier) {
        Dialog<Supplier> dialog = new Dialog<>();
        dialog.initOwner(getWindow());
        dialog.setTitle(sourceSupplier == null ? "Додати постачальника" : "Редагувати постачальника");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        ButtonType saveButtonType = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        TextField companyField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();
        TextArea noteArea = new TextArea();
        noteArea.setPrefRowCount(3);
        noteArea.setWrapText(true);

        if (sourceSupplier != null) {
            firstNameField.setText(sourceSupplier.getFirstName());
            lastNameField.setText(sourceSupplier.getLastName());
            companyField.setText(defaultInput(sourceSupplier.getCompanyName()));
            phoneField.setText(defaultInput(sourceSupplier.getPhone()));
            emailField.setText(defaultInput(sourceSupplier.getEmail()));
            noteArea.setText(defaultInput(sourceSupplier.getNote()));
        }

        GridPane gridPane = new GridPane();
        gridPane.setHgap(12);
        gridPane.setVgap(12);
        gridPane.setPadding(new Insets(18));
        gridPane.add(new Label("Ім’я"), 0, 0);
        gridPane.add(firstNameField, 1, 0);
        gridPane.add(new Label("Прізвище"), 0, 1);
        gridPane.add(lastNameField, 1, 1);
        gridPane.add(new Label("Організація"), 0, 2);
        gridPane.add(companyField, 1, 2);
        gridPane.add(new Label("Телефон"), 0, 3);
        gridPane.add(phoneField, 1, 3);
        gridPane.add(new Label("Email"), 0, 4);
        gridPane.add(emailField, 1, 4);
        gridPane.add(new Label("Примітка"), 0, 5);
        gridPane.add(noteArea, 1, 5);
        GridPane.setHgrow(firstNameField, Priority.ALWAYS);
        GridPane.setHgrow(lastNameField, Priority.ALWAYS);
        GridPane.setHgrow(companyField, Priority.ALWAYS);
        GridPane.setHgrow(phoneField, Priority.ALWAYS);
        GridPane.setHgrow(emailField, Priority.ALWAYS);
        GridPane.setHgrow(noteArea, Priority.ALWAYS);

        dialog.getDialogPane().setContent(gridPane);
        dialog.setResultConverter(buttonType -> {
            if (buttonType != saveButtonType) {
                return null;
            }
            Integer id = sourceSupplier == null ? null : sourceSupplier.getId();
            return new Supplier(
                    id,
                    firstNameField.getText(),
                    lastNameField.getText(),
                    emptyToNull(companyField.getText()),
                    emptyToNull(phoneField.getText()),
                    emptyToNull(emailField.getText()),
                    emptyToNull(noteArea.getText())
            );
        });

        return dialog.showAndWait();
    }

    private Button createActionButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("action-button");
        button.setOnAction(event -> action.run());
        return button;
    }

    private Supplier getSelectedSupplier() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    private Window getWindow() {
        return tableView.getScene().getWindow();
    }

    private Label createWrappedLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(360);
        return label;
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
}
