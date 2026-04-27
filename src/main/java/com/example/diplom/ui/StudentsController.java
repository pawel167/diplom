package com.example.diplom.ui;

import com.example.diplom.model.Student;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.util.Locale;
import java.util.function.Predicate;

public class StudentsController {

    @FXML private TableView<Student> studentsTable;
    @FXML private TextField studentFilterField;
    @FXML private TextField studentNameField;
    @FXML private DatePicker studentBirthDate;
    @FXML private ComboBox<com.example.diplom.model.Group> studentGroupBox;
    @FXML private Label statusLabel;

    private final ObservableList<Student> allStudents = FXCollections.observableArrayList();
    private FilteredList<Student> filteredStudents;

    @FXML
    public void initialize() {
        addTextColumn("ФИО", Student::getFullName);
        addTextColumn("Группа", s -> s.getGroup() == null ? "" : s.getGroup().getName());
        addTextColumn("Дата рождения", s -> s.getBirthDate() == null ? "" : s.getBirthDate().toString());

        filteredStudents = new FilteredList<>(allStudents, s -> true);
        studentsTable.setItems(filteredStudents);
        if (studentFilterField != null) {
            studentFilterField.textProperty().addListener((obs, oldV, newV) -> applyFilter());
        }
        studentsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, value) -> {
            if (value != null) {
                studentNameField.setText(value.getFullName());
                studentBirthDate.setValue(value.getBirthDate());
                studentGroupBox.setValue(value.getGroup());
            }
        });
        refreshStudents();
    }

    @FXML
    public void onSaveStudent() {
        try {
            Student selected = studentsTable.getSelectionModel().getSelectedItem();
            Student student = selected == null ? new Student() : selected;
            student.setFullName(studentNameField.getText());
            student.setBirthDate(studentBirthDate.getValue());
            student.setGroup(studentGroupBox.getValue());
            AppContext.APP_SERVICE.saveStudent(student);
            refreshStudents();
            statusLabel.setText("Студент сохранен");
        } catch (Exception ex) {
            UiUtil.showError(ex);
        }
    }

    @FXML
    public void onDeleteStudent() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            AppContext.APP_SERVICE.deleteStudent(selected.getId());
            refreshStudents();
            statusLabel.setText("Студент удален");
        } catch (Exception ex) {
            UiUtil.showError(ex);
        }
    }

    private void applyFilter() {
        String q = studentFilterField == null ? "" : studentFilterField.getText();
        if (q == null || q.isBlank()) {
            filteredStudents.setPredicate(s -> true);
            return;
        }
        String needle = q.toLowerCase(Locale.ROOT);
        Predicate<Student> p = s -> s.getFullName() != null && s.getFullName().toLowerCase(Locale.ROOT).contains(needle);
        filteredStudents.setPredicate(p);
    }

    private void refreshStudents() {
        allStudents.setAll(AppContext.APP_SERVICE.getStudents());
        applyFilter();
        studentGroupBox.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getGroups()));
    }

    private void addTextColumn(String title, java.util.function.Function<Student, String> getter) {
        TableColumn<Student, String> col = new TableColumn<>(title);
        col.setCellValueFactory(data -> new ReadOnlyStringWrapper(getter.apply(data.getValue())));
        col.setPrefWidth(250);
        studentsTable.getColumns().add(col);
    }
}
