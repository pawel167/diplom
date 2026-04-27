package com.example.diplom.ui;

import com.example.diplom.model.AccountingHistory;
import com.example.diplom.model.Reason;
import com.example.diplom.model.Student;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class HistoryController implements RefreshableView {
    @FXML private TableView<AccountingHistory> historyTable;
    @FXML private TextField historyStudentSearchField;
    @FXML private ComboBox<Student> historyStudentBox;
    @FXML private ComboBox<Reason> historyReasonBox;
    @FXML private DatePicker historyStartDate;
    @FXML private DatePicker historyEndDate;
    @FXML private Label statusLabel;
    private List<Student> allStudents = List.of();

    @FXML
    public void initialize() {
        addTextColumn("Студент", h -> h.getStudent().getFullName());
        addTextColumn("Причина", h -> h.getReason().getDescription());
        addTextColumn("Зона", h -> h.getReason().getZone().getName());
        addTextColumn("Поставлен", h -> h.getDateStarted() == null ? "" : h.getDateStarted().toString());
        addTextColumn("Снят", h -> h.getDateEnded() == null ? "" : h.getDateEnded().toString());
        historyTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(AccountingHistory item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getReason() == null || item.getReason().getZone() == null) {
                    setStyle("");
                    return;
                }
                String style = ZoneRowStyleUtil.styleByZone(
                        item.getReason().getZone().getName(),
                        item.getReason().getZone().getColorCode()
                );
                setStyle(style);
            }
        });
        historyTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, value) -> {
            if (value != null) {
                historyStudentBox.setValue(value.getStudent());
                historyReasonBox.setValue(value.getReason());
                historyStartDate.setValue(value.getDateStarted());
                historyEndDate.setValue(value.getDateEnded());
            }
        });
        historyStudentSearchField.textProperty().addListener((obs, oldV, newV) -> applyStudentFilter(newV));
        refreshHistory();
    }

    @FXML
    public void onSaveHistory() {
        try {
            AccountingHistory selected = historyTable.getSelectionModel().getSelectedItem();
            AccountingHistory item = selected == null ? new AccountingHistory() : selected;
            item.setStudent(historyStudentBox.getValue());
            item.setReason(historyReasonBox.getValue());
            item.setDateStarted(historyStartDate.getValue() == null ? LocalDate.now() : historyStartDate.getValue());
            item.setDateEnded(historyEndDate.getValue());
            AppContext.APP_SERVICE.saveHistory(item);
            refreshHistory();
            statusLabel.setText("Запись сохранена");
        } catch (Exception ex) {
            UiUtil.showError(ex);
        }
    }

    @FXML
    public void onDeleteHistory() {
        AccountingHistory selected = historyTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        try {
            AppContext.APP_SERVICE.deleteHistory(selected.getId());
            refreshHistory();
            statusLabel.setText("Запись удалена");
        } catch (Exception ex) {
            UiUtil.showError(ex);
        }
    }

    private void refreshHistory() {
        historyTable.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getHistory()));
        allStudents = AppContext.APP_SERVICE.getStudents();
        applyStudentFilter(historyStudentSearchField.getText());
        historyReasonBox.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getReasons()));
    }

    @Override
    public void onShow() {
        refreshHistory();
    }

    private void applyStudentFilter(String query) {
        Student current = historyStudentBox.getValue();
        List<Student> filtered;
        if (query == null || query.isBlank()) {
            filtered = allStudents;
        } else {
            String needle = query.trim().toLowerCase(Locale.ROOT);
            filtered = allStudents.stream()
                    .filter(s -> s.getFullName() != null && s.getFullName().toLowerCase(Locale.ROOT).contains(needle))
                    .collect(Collectors.toList());
        }
        historyStudentBox.setItems(FXCollections.observableArrayList(filtered));
        if (current != null && filtered.stream().anyMatch(s -> s.getId().equals(current.getId()))) {
            historyStudentBox.setValue(current);
        } else if (!filtered.isEmpty()) {
            historyStudentBox.setValue(filtered.get(0));
        } else {
            historyStudentBox.setValue(null);
        }
    }

    private void addTextColumn(String title, java.util.function.Function<AccountingHistory, String> getter) {
        TableColumn<AccountingHistory, String> col = new TableColumn<>(title);
        col.setCellValueFactory(data -> new ReadOnlyStringWrapper(getter.apply(data.getValue())));
        col.setPrefWidth(210);
        historyTable.getColumns().add(col);
    }
}
