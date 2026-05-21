package shelftrack.app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import shelftrack.controller.MainController;
import shelftrack.util.DatabaseManager;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseManager.initializeDatabase();

        AppContext appContext = new AppContext();
        SeedData.populateIfNeeded(appContext);

        MainController mainController = new MainController(appContext);
        Scene scene = new Scene(mainController.createView(), 1420, 860);
        scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());

        primaryStage.setTitle("ShelfTrack — облік товарів на складі");
        primaryStage.setMinWidth(1280);
        primaryStage.setMinHeight(760);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
