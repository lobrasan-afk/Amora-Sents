module com.example.amorasents {
    requires javafx.controls;
    requires javafx.fxml;

    // Permite utilizar JDBC
    requires java.sql;

    // Permisos para JavaFX
    opens com.example.amorasents to javafx.fxml;
    opens com.example.amorasents.controller to javafx.fxml;
    opens com.example.amorasents.model to javafx.base;
    exports com.example.amorasents;
}
