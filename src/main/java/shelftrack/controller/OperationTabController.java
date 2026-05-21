package shelftrack.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import shelftrack.model.StockOperation;
import shelftrack.service.StockOperationService;

public class OperationTabController {

    private final StockOperationService stockOperationService;
    private final TableView<StockOperation> tableView = new TableView<>();

    public OperationTabController(StockOperationService stockOperationService) {
        this.stockOperationService = stockOperationService;
    }

    public Parent createView() {
        configureTable();

        Button refreshButton = new Button("Оновити");
        refreshButton.getStyleClass().add("action-button");
        refreshButton.setOnAction(event -> refreshData());

        HBox actions = new HBox(10, refreshButton);
        actions.getStyleClass().add("action-row");

        Label sectionTitle = new Label("Операції");
        sectionTitle.getStyleClass().add("section-title");

        VBox content = new VBox(14, sectionTitle, tableView, actions);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        content.setPadding(new Insets(18));

        BorderPane root = new BorderPane(content);
        root.getStyleClass().add("tab-panel");
        return root;
    }

    public void refreshData() {
        tableView.setItems(FXCollections.observableArrayList(stockOperationService.getAllOperations()));
    }

    private void configureTable() {
        tableView.getStyleClass().add("data-table");
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tableView.setPlaceholder(new Label("Список порожній"));

        TableColumn<StockOperation, Number> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()));
        idColumn.setMaxWidth(90);

        TableColumn<StockOperation, String> productColumn = new TableColumn<>("Товар");
        productColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getProductName())));
        productColumn.setMinWidth(220);

        TableColumn<StockOperation, String> changeColumn = new TableColumn<>("Зміна");
        changeColumn.setCellValueFactory(cellData -> new SimpleStringProperty(formatChange(cellData.getValue().getChangeValue())));
        changeColumn.setMaxWidth(120);

        TableColumn<StockOperation, String> reasonColumn = new TableColumn<>("Причина");
        reasonColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getReason())));
        reasonColumn.setMinWidth(220);

        TableColumn<StockOperation, String> dateColumn = new TableColumn<>("Дата");
        dateColumn.setCellValueFactory(cellData -> new SimpleStringProperty(defaultText(cellData.getValue().getOperationDate())));
        dateColumn.setMinWidth(220);

        tableView.getColumns().setAll(idColumn, productColumn, changeColumn, reasonColumn, dateColumn);
    }

    private String formatChange(int value) {
        return value > 0 ? "+" + value : String.valueOf(value);
    }

    private String defaultText(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }
}
