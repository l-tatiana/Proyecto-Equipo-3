module com.infinitygym {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.sql;
    requires java.desktop;
    requires com.github.librepdf.openpdf;

    opens com.infinitygym to javafx.fxml, javafx.graphics;
    opens com.infinitygym.controller to javafx.fxml;
    opens com.infinitygym.model to javafx.base, javafx.fxml;

    exports com.infinitygym;
    exports com.infinitygym.controller;
    exports com.infinitygym.model;
    exports com.infinitygym.dao;
    exports com.infinitygym.util;
}
