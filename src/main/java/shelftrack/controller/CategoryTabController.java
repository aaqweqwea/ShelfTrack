package shelftrack.controller;

import java.util.Optional;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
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
import shelftrack.model.Category;
import shelftrack.service.CategoryService;

public class CategoryTabController {

    private final CategoryService categoryService;
    private final Runnable productRefreshAction;
    private final TableView<Category> tableView = new TableView<>();

    public CategoryTabController(CategoryService categoryService, Runnable productRefreshAction) {
        this.categoryService = categoryService;
        this.productRefreshAction = productRefreshAction;
    }

    public Parent createView() {
        configureTable();

        Button addButton = createActionButton("Додати", this::handleAdd);
        Button editButton = createActionButton("Редагувати", this::handleEdit);
        Button deleteButton = createActionButton("Видалити", this::handleDelete);
        Button viewButton = createActionButton("Переглянути", this::handleView);
        Button refreshButton = createActionButton("Оновити", this::refreshData);

        HBox actions = new HBox(10, addButton, editButton, deleteButton, viewButton, refreshButton);
        actions.getStyleClass().add("action-row");

        Label sectionTitle = new Label("Категорії");
        sectionTitle.getStyleClass().add("section-title");

        VBox content = new VBox(14, sectionTitle, tableView, actions);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        content.setPadding(new Insets(18));

        BorderPane root = new BorderPane(content);
        root.getStyleClass().add("tab-panel");
        return root;
    }

    public void refreshData() {
        tableView.setItems(FXCollections.observableArrayList(categoryService.getAllCategories()));
    }

    private void configureTable() {
        tableView.getStyleClass().add("data-table");
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tableView.setPlaceholder(new Label("Список порожній"));

        TableColumn<Category, Number> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()));
        idColumn.setMaxWidth(90);

        TableColumn<Category, String> nameColumn = new TableColumn<>("Назва");
        nameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getName()));
        nameColumn.setMinWidth(220);

        TableColumn<Category, String> descriptionColumn = new TableColumn<>("Опис");
        descriptionColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getDescription())));
        descriptionColumn.setMinWidth(320);

        tableView.getColumns().setAll(idColumn, nameColumn, descriptionColumn);
    }

    private void handleAdd() {
        showCategoryForm(null).ifPresent(category -> {
            try {
                categoryService.createCategory(category);
                refreshData();
                productRefreshAction.run();
                AlertHelper.showInfo(getWindow(), AlertHelper.SAVE_SUCCESS);
            } catch (RuntimeException exception) {
                AlertHelper.showError(getWindow(), exception.getMessage());
            }
        });
    }

    private void handleEdit() {
        Category selectedCategory = getSelectedCategory();
        if (selectedCategory == null) {
            AlertHelper.showError(getWindow(), AlertHelper.RECORD_NOT_SELECTED);
            return;
        }

        showCategoryForm(selectedCategory).ifPresent(category -> {
            try {
                categoryService.updateCategory(category);
                refreshData();
                productRefreshAction.run();
                AlertHelper.showInfo(getWindow(), AlertHelper.SAVE_SUCCESS);
            } catch (RuntimeException exception) {
                AlertHelper.showError(getWindow(), exception.getMessage());
            }
        });
    }

    private void handleDelete() {
        Category selectedCategory = getSelectedCategory();
        if (selectedCategory == null) {
            AlertHelper.showError(getWindow(), AlertHelper.RECORD_NOT_SELECTED);
            return;
        }

        if (!AlertHelper.showDeleteConfirmation(getWindow())) {
            return;
        }

        try {
            categoryService.deleteCategory(selectedCategory.getId());
            refreshData();
            productRefreshAction.run();
            AlertHelper.showInfo(getWindow(), AlertHelper.DELETE_SUCCESS);
        } catch (RuntimeException exception) {
            AlertHelper.showError(getWindow(), exception.getMessage());
        }
    }

    private void handleView() {
        Category selectedCategory = getSelectedCategory();
        if (selectedCategory == null) {
            AlertHelper.showError(getWindow(), AlertHelper.RECORD_NOT_SELECTED);
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(getWindow());
        dialog.setTitle("Перегляд категорії");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        GridPane gridPane = new GridPane();
        gridPane.setHgap(12);
        gridPane.setVgap(12);
        gridPane.setPadding(new Insets(18));
        gridPane.addRow(0, new Label("ID"), new Label(String.valueOf(selectedCategory.getId())));
        gridPane.addRow(1, new Label("Назва"), new Label(defaultText(selectedCategory.getName())));
        gridPane.addRow(2, new Label("Опис"), createWrappedLabel(defaultText(selectedCategory.getDescription())));

        dialog.getDialogPane().setContent(gridPane);
        dialog.showAndWait();
    }

    private Optional<Category> showCategoryForm(Category sourceCategory) {
        Dialog<Category> dialog = new Dialog<>();
        dialog.initOwner(getWindow());
        dialog.setTitle(sourceCategory == null ? "Додати категорію" : "Редагувати категорію");
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        ButtonType saveButtonType = new ButtonType("Зберегти", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Назва");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Опис");
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);

        if (sourceCategory != null) {
            nameField.setText(sourceCategory.getName());
            descriptionArea.setText(defaultText(sourceCategory.getDescription()));
        }

        GridPane gridPane = new GridPane();
        gridPane.setHgap(12);
        gridPane.setVgap(12);
        gridPane.setPadding(new Insets(18));
        gridPane.add(new Label("Назва"), 0, 0);
        gridPane.add(nameField, 1, 0);
        gridPane.add(new Label("Опис"), 0, 1);
        gridPane.add(descriptionArea, 1, 1);
        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(descriptionArea, Priority.ALWAYS);

        dialog.getDialogPane().setContent(gridPane);
        dialog.setResultConverter(buttonType -> {
            if (buttonType != saveButtonType) {
                return null;
            }
            Integer id = sourceCategory == null ? null : sourceCategory.getId();
            return new Category(id, nameField.getText(), emptyToNull(descriptionArea.getText()));
        });

        return dialog.showAndWait();
    }

    private Button createActionButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("action-button");
        button.setOnAction(event -> action.run());
        return button;
    }

    private Category getSelectedCategory() {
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

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
