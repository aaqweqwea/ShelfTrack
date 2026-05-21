package shelftrack.controller;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

public final class AlertHelper {

    public static final String SAVE_SUCCESS = "Запис збережено";
    public static final String DELETE_SUCCESS = "Запис видалено";
    public static final String QUANTITY_UPDATED = "Кількість оновлено";
    public static final String DELETE_CONFIRMATION = "Підтвердження видалення запису";
    public static final String RECORD_NOT_SELECTED = "Запис не вибрано";

    private AlertHelper() {
    }

    public static void showInfo(Window owner, String message) {
        Alert alert = buildAlert(Alert.AlertType.INFORMATION, owner, message);
        alert.showAndWait();
    }

    public static void showError(Window owner, String message) {
        Alert alert = buildAlert(Alert.AlertType.ERROR, owner, message);
        alert.showAndWait();
    }

    public static boolean showDeleteConfirmation(Window owner) {
        Alert alert = buildAlert(Alert.AlertType.CONFIRMATION, owner, DELETE_CONFIRMATION);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static Alert buildAlert(Alert.AlertType type, Window owner, String message) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setHeaderText(null);
        alert.setTitle("ShelfTrack");
        alert.setContentText(message);
        return alert;
    }
}
