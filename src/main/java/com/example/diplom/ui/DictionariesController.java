package com.example.diplom.ui;

import com.example.diplom.model.Reason;
import com.example.diplom.model.Specialty;
import com.example.diplom.model.Teacher;
import com.example.diplom.model.Zone;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class DictionariesController {
    @FXML private ComboBox<String> dictionaryTypeBox;
    @FXML private TableView<Object> dictionaryTable;
    @FXML private TextField dictionaryMainField;
    @FXML private TextField dictionarySecondField;
    @FXML private ComboBox<Object> dictionaryParentBox;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        dictionaryTypeBox.setItems(FXCollections.observableArrayList("Специальности", "Группы", "Кл. руководители", "Зоны", "Причины"));
        dictionaryTypeBox.getSelectionModel().selectFirst();
        dictionaryTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, value) -> fillDictionaryForm(value));
        onLoadDictionary();
    }

    @FXML
    public void onLoadDictionary() {
        String type = dictionaryTypeBox.getValue();
        dictionaryTable.getColumns().clear();
        dictionaryMainField.clear();
        dictionarySecondField.clear();
        dictionaryParentBox.setValue(null);
        dictionaryParentBox.setDisable(false);
        dictionarySecondField.setDisable(false);
        if ("Специальности".equals(type)) {
            addTextColumn("Название", o -> ((Specialty) o).getName());
            dictionaryTable.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getSpecialties()));
            dictionaryParentBox.setDisable(true);
            dictionarySecondField.setDisable(true);
        } else if ("Группы".equals(type)) {
            addTextColumn("Название", o -> ((com.example.diplom.model.Group) o).getName());
            addTextColumn("Специальность", o -> ((com.example.diplom.model.Group) o).getSpecialty().getName());
            addTextColumn("Кл. руководитель", o -> {
                Teacher t = ((com.example.diplom.model.Group) o).getTeacher();
                return t == null ? "" : t.getFullName();
            });
            dictionaryTable.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getGroups()));
            dictionaryParentBox.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getSpecialties()));
            dictionaryParentBox.setPromptText("Выбери специальность");
            dictionarySecondField.setPromptText("ID преподавателя (необязательно)");
        } else if ("Кл. руководители".equals(type)) {
            addTextColumn("ID", o -> String.valueOf(((Teacher) o).getId()));
            addTextColumn("ФИО", o -> ((Teacher) o).getFullName());
            dictionaryTable.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getTeachers()));
            dictionaryParentBox.setDisable(true);
            dictionarySecondField.setPromptText("ID преподавателя");
            dictionarySecondField.setDisable(true);
        } else if ("Зоны".equals(type)) {
            addTextColumn("Название", o -> ((Zone) o).getName());
            addTextColumn("Цвет", o -> ((Zone) o).getColorCode());
            dictionaryTable.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getZones()));
            dictionaryParentBox.setDisable(true);
            dictionarySecondField.setPromptText("Цвет (напр. #FF0000)");
        } else {
            addTextColumn("Причина", o -> ((Reason) o).getDescription());
            addTextColumn("Зона", o -> ((Reason) o).getZone().getName());
            dictionaryTable.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getReasons()));
            dictionaryParentBox.setItems(FXCollections.observableArrayList(AppContext.APP_SERVICE.getZones()));
            dictionaryParentBox.setPromptText("Выбери зону");
            dictionarySecondField.setDisable(true);
        }
    }

    @FXML
    public void onSaveDictionary() {
        try {
            String type = dictionaryTypeBox.getValue();
            if ("Специальности".equals(type)) {
                Specialty s = dictionaryTable.getSelectionModel().getSelectedItem() instanceof Specialty selected ? selected : new Specialty();
                s.setName(dictionaryMainField.getText());
                AppContext.APP_SERVICE.saveSpecialty(s);
            } else if ("Группы".equals(type)) {
                com.example.diplom.model.Group g = dictionaryTable.getSelectionModel().getSelectedItem() instanceof com.example.diplom.model.Group selected
                        ? selected : new com.example.diplom.model.Group();
                g.setName(dictionaryMainField.getText());
                g.setSpecialty((Specialty) dictionaryParentBox.getValue());
                if (!dictionarySecondField.getText().isBlank()) {
                    Integer teacherId = Integer.parseInt(dictionarySecondField.getText());
                    Teacher teacher = AppContext.APP_SERVICE.getTeachers().stream().filter(t -> t.getId().equals(teacherId)).findFirst().orElse(null);
                    g.setTeacher(teacher);
                } else {
                    g.setTeacher(null);
                }
                AppContext.APP_SERVICE.saveGroup(g);
            } else if ("Кл. руководители".equals(type)) {
                Teacher t = dictionaryTable.getSelectionModel().getSelectedItem() instanceof Teacher selected ? selected : new Teacher();
                t.setFullName(dictionaryMainField.getText());
                AppContext.APP_SERVICE.saveTeacher(t);
            } else if ("Зоны".equals(type)) {
                Zone z = dictionaryTable.getSelectionModel().getSelectedItem() instanceof Zone selected ? selected : new Zone();
                z.setName(dictionaryMainField.getText());
                z.setColorCode(dictionarySecondField.getText());
                AppContext.APP_SERVICE.saveZone(z);
            } else {
                Reason r = dictionaryTable.getSelectionModel().getSelectedItem() instanceof Reason selected ? selected : new Reason();
                r.setDescription(dictionaryMainField.getText());
                r.setZone((Zone) dictionaryParentBox.getValue());
                AppContext.APP_SERVICE.saveReason(r);
            }
            dictionaryMainField.clear();
            dictionarySecondField.clear();
            onLoadDictionary();
            statusLabel.setText("Запись сохранена");
        } catch (Exception ex) {
            UiUtil.showError(ex);
        }
    }

    @FXML
    public void onDeleteDictionary() {
        Object selected = dictionaryTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            if (selected instanceof Specialty s) AppContext.APP_SERVICE.deleteSpecialty(s.getId());
            if (selected instanceof Teacher t) AppContext.APP_SERVICE.deleteTeacher(t.getId());
            if (selected instanceof Zone z) AppContext.APP_SERVICE.deleteZone(z.getId());
            if (selected instanceof Reason r) AppContext.APP_SERVICE.deleteReason(r.getId());
            if (selected instanceof com.example.diplom.model.Group g) AppContext.APP_SERVICE.deleteGroup(g.getId());
            onLoadDictionary();
            statusLabel.setText("Запись удалена");
        } catch (Exception ex) {
            UiUtil.showError(ex);
        }
    }

    private void fillDictionaryForm(Object value) {
        if (value instanceof Specialty s) {
            dictionaryMainField.setText(s.getName());
            dictionarySecondField.clear();
            dictionaryParentBox.setValue(null);
        } else if (value instanceof Teacher t) {
            dictionaryMainField.setText(t.getFullName());
            dictionarySecondField.setText(t.getId() == null ? "" : t.getId().toString());
            dictionaryParentBox.setValue(null);
        } else if (value instanceof Zone z) {
            dictionaryMainField.setText(z.getName());
            dictionarySecondField.setText(z.getColorCode() == null ? "" : z.getColorCode());
            dictionaryParentBox.setValue(null);
        } else if (value instanceof Reason r) {
            dictionaryMainField.setText(r.getDescription());
            dictionarySecondField.clear();
            dictionaryParentBox.setValue(r.getZone());
        } else if (value instanceof com.example.diplom.model.Group g) {
            dictionaryMainField.setText(g.getName());
            dictionaryParentBox.setValue(g.getSpecialty());
            dictionarySecondField.setText(g.getTeacher() == null ? "" : g.getTeacher().getId().toString());
        }
    }

    private void addTextColumn(String title, java.util.function.Function<Object, String> getter) {
        TableColumn<Object, String> col = new TableColumn<>(title);
        col.setCellValueFactory(data -> new ReadOnlyStringWrapper(getter.apply(data.getValue())));
        col.setPrefWidth(220);
        dictionaryTable.getColumns().add(col);
    }
}
