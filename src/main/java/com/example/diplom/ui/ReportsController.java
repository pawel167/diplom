package com.example.diplom.ui;

import com.example.diplom.model.Student;
import com.example.diplom.service.ReportRow;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

/**
 * Отчёты по ТЗ:
 * 1) студенты выбранной группы — по зонам и причинам;
 * 2) все студенты — по зонам и причинам;
 * 3) история постановки/снятия выбранного студента.
 */
public class ReportsController {

    public static final String REPORT_GROUP_ZONES = "1) Группа: студенты по зонам и причинам";
    public static final String REPORT_ALL_ZONES = "2) Все студенты: по зонам и причинам";
    public static final String REPORT_STUDENT_HISTORY = "3) История учёта выбранного студента";

    @FXML private ComboBox<String> reportTypeBox;
    @FXML private HBox groupParamRow;
    @FXML private HBox studentParamRow;
    @FXML private ComboBox<com.example.diplom.model.Group> reportGroupBox;
    @FXML private ComboBox<Student> reportStudentBox;
    @FXML private TableView<ReportRow> reportTable;
    @FXML private Label statusLabel;

    private List<ReportRow> currentReportRows = List.of();

    @FXML
    public void initialize() {
        reportTypeBox.setItems(FXCollections.observableArrayList(
                REPORT_GROUP_ZONES,
                REPORT_ALL_ZONES,
                REPORT_STUDENT_HISTORY
        ));
        reportTypeBox.getSelectionModel().selectFirst();
        reportGroupBox.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getGroups()));
        reportStudentBox.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getStudents()));
        addTextColumn("Студент", ReportRow::studentName);
        addTextColumn("Группа", ReportRow::groupName);
        addTextColumn("Специальность", ReportRow::specialtyName);
        addTextColumn("Зона", ReportRow::zoneName);
        addTextColumn("Причина", ReportRow::reasonDescription);
        addTextColumn("Поставлен", r -> r.dateStarted() == null ? "" : r.dateStarted().toString());
        addTextColumn("Снят", r -> r.dateEnded() == null ? "" : r.dateEnded().toString());
        reportTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ReportRow item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                    return;
                }
                setStyle(ZoneRowStyleUtil.styleByZone(item.zoneName(), null));
            }
        });
        reportTypeBox.valueProperty().addListener((obs, o, n) -> updateParamRows());
        updateParamRows();
    }

    private void updateParamRows() {
        String t = reportTypeBox.getValue();
        boolean needGroup = REPORT_GROUP_ZONES.equals(t);
        boolean needStudent = REPORT_STUDENT_HISTORY.equals(t);
        if (groupParamRow != null) {
            groupParamRow.setVisible(needGroup);
            groupParamRow.setManaged(needGroup);
        }
        if (studentParamRow != null) {
            studentParamRow.setVisible(needStudent);
            studentParamRow.setManaged(needStudent);
        }
    }

    @FXML
    public void onGenerateReport() {
        String reportType = reportTypeBox.getValue();
        if (REPORT_GROUP_ZONES.equals(reportType)) {
            com.example.diplom.model.Group group = reportGroupBox.getValue();
            currentReportRows = group == null ? List.of() : AppContext.APP_SERVICE.reportByGroup(group.getId());
        } else if (REPORT_STUDENT_HISTORY.equals(reportType)) {
            Student student = reportStudentBox.getValue();
            currentReportRows = student == null ? List.of() : AppContext.APP_SERVICE.reportStudentHistory(student.getId());
        } else {
            currentReportRows = AppContext.APP_SERVICE.reportAllStudents();
        }
        reportTable.setItems(FXCollections.observableArrayList(currentReportRows));
        if (currentReportRows.isEmpty()) {
            statusLabel.setText("Нет данных для выбранного отчёта");
        } else {
            statusLabel.setText("Отчёт: " + currentReportRows.size() + " строк");
        }
    }

    @FXML
    public void onExportExcel() {
        exportReport(true);
    }

    @FXML
    public void onExportWord() {
        exportReport(false);
    }

    private void exportReport(boolean excel) {
        if (currentReportRows.isEmpty()) {
            statusLabel.setText("Сначала постройте отчёт");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить отчёт");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                excel ? "Excel" : "Word", excel ? "*.xlsx" : "*.docx"));
        File file = chooser.showSaveDialog(reportTable.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            Path path = file.toPath();
            if (excel) {
                AppContext.EXPORT_SERVICE.exportExcel(currentReportRows, path);
            } else {
                AppContext.EXPORT_SERVICE.exportWord(currentReportRows, path);
            }
            statusLabel.setText("Файл: " + file.getName());
        } catch (Exception ex) {
            UiUtil.showError(ex);
        }
    }

    private void addTextColumn(String title, java.util.function.Function<ReportRow, String> getter) {
        TableColumn<ReportRow, String> col = new TableColumn<>(title);
        col.setCellValueFactory(data -> new ReadOnlyStringWrapper(getter.apply(data.getValue())));
        col.setPrefWidth(150);
        reportTable.getColumns().add(col);
    }

}
