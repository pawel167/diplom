module com.example.diplom {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.hibernate.orm.core;
    requires jakarta.persistence;
    requires java.sql;
    requires org.postgresql.jdbc;
    requires org.apache.poi.ooxml;
    requires org.apache.poi.poi;
    requires org.slf4j;


    opens com.example.diplom to javafx.fxml;
    opens com.example.diplom.model to org.hibernate.orm.core;
    opens com.example.diplom.ui to javafx.fxml;
    exports com.example.diplom;
    exports com.example.diplom.ui;
    exports com.example.diplom.service;
}