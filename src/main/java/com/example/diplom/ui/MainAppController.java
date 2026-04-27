package com.example.diplom.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Главный каркас: боковое меню и смена экрана в {@link #contentStack}.
 * FXML-экраны кэшируются (один контроллер на раздел, состояние сохраняется при переключении).
 */
public class MainAppController {

    @FXML
    private StackPane contentStack;

    private final Map<String, CachedView> viewCache = new ConcurrentHashMap<>();

    @FXML
    private void onNavDictionaries() {
        showView("dictionaries-view.fxml");
    }

    @FXML
    private void onNavStudents() {
        showView("students-view.fxml");
    }

    @FXML
    private void onNavHistory() {
        showView("history-view.fxml");
    }

    @FXML
    private void onNavReports() {
        showView("reports-view.fxml");
    }

    @FXML
    public void initialize() {
        contentStack.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        contentStack.setMinSize(0, 0);
        showView("dictionaries-view.fxml");
    }

    private void showView(String fileName) {
        CachedView view = viewCache.computeIfAbsent(fileName, this::loadView);
        contentStack.getChildren().setAll(view.root());
        if (view.controller() instanceof RefreshableView refreshableView) {
            refreshableView.onShow();
        }
    }

    private CachedView loadView(String fileName) {
        URL location = MainAppController.class.getResource("/com/example/diplom/" + fileName);
        if (location == null) {
            throw new IllegalStateException("FXML не найден: " + fileName);
        }
        try {
            FXMLLoader loader = new FXMLLoader(location);
            Parent root = loader.load();
            if (root instanceof Region region) {
                region.setMaxWidth(Double.MAX_VALUE);
                region.setMaxHeight(Double.MAX_VALUE);
                StackPane.setAlignment(region, Pos.TOP_LEFT);
            }
            return new CachedView(root, loader.getController());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private record CachedView(Parent root, Object controller) {
    }
}
