package shelftrack.controller;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import shelftrack.app.AppContext;
import shelftrack.app.AppInfo;

public class MainController {

    private final AppContext appContext;

    public MainController(AppContext appContext) {
        this.appContext = appContext;
    }

    public Parent createView() {
        OperationTabController operationTabController = new OperationTabController(appContext.getStockOperationService());
        ProductTabController productTabController = new ProductTabController(
                appContext.getProductService(),
                appContext.getCategoryService(),
                appContext.getSupplierService(),
                operationTabController::refreshData
        );
        CategoryTabController categoryTabController = new CategoryTabController(
                appContext.getCategoryService(),
                productTabController::refreshData
        );
        SupplierTabController supplierTabController = new SupplierTabController(
                appContext.getSupplierService(),
                productTabController::refreshData
        );

        TabPane tabPane = new TabPane(
                createTab("Товари", productTabController.createView()),
                createTab("Категорії", categoryTabController.createView()),
                createTab("Постачальники", supplierTabController.createView()),
                createTab("Операції", operationTabController.createView())
        );
        tabPane.getStyleClass().add("main-tabs");

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(createHeader());
        root.setCenter(tabPane);
        BorderPane.setMargin(tabPane, new Insets(0, 18, 18, 18));

        productTabController.refreshData();
        categoryTabController.refreshData();
        supplierTabController.refreshData();
        operationTabController.refreshData();

        return root;
    }

    private Tab createTab(String title, Parent content) {
        Tab tab = new Tab(title);
        tab.setClosable(false);
        tab.setContent(content);
        return tab;
    }

    private Parent createHeader() {
        Label applicationTitle = new Label(AppInfo.APPLICATION_NAME);
        applicationTitle.getStyleClass().add("application-title");

        Label courseTitle = new Label(AppInfo.COURSE_TITLE);
        courseTitle.getStyleClass().add("header-meta");

        Label topicLabel = new Label(AppInfo.PROJECT_TOPIC);
        topicLabel.getStyleClass().add("header-topic");

        Label studentLabel = new Label(AppInfo.STUDENT_NAME + ", " + AppInfo.STUDENT_GROUP);
        studentLabel.getStyleClass().add("header-meta");

        VBox infoBox = new VBox(4, courseTitle, topicLabel, studentLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(18, applicationTitle, spacer, infoBox);
        header.getStyleClass().add("header-panel");
        header.setPadding(new Insets(18));
        return header;
    }
}
