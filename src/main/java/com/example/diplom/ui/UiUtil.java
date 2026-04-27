package com.example.diplom.ui;

import com.example.diplom.service.ValidationException;
import javafx.scene.control.Alert;

public final class UiUtil {
    private UiUtil() {
    }

    public static void showError(Exception ex) {
        String message = ex instanceof ValidationException ? ex.getMessage() : "Ошибка: " + ex.getMessage();
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText("Ошибка");
        alert.showAndWait();
    }
}
