module com.mycompany.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.base;
    requires java.sql;

    opens com.mycompany.client to javafx.fxml;
    exports com.mycompany.client;
}
