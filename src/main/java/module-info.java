module com.mohammadkalaf {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.apache.pdfbox;
    requires java.prefs;

    // Grants JavaFX permission to read the main application class
    opens com.mohammadkalaf to javafx.fxml;
    exports com.mohammadkalaf;

    // Grants JavaFX permission to read and reflect on the relevant packages
    opens com.mohammadkalaf.controllers to javafx.fxml;
    exports com.mohammadkalaf.controllers;
    opens com.mohammadkalaf.models to javafx.base;
    exports com.mohammadkalaf.models;
}