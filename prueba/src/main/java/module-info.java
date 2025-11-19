module co.edu.poli.prueba {
    requires javafx.controls;
    requires javafx.fxml;

    opens co.edu.poli.parcial.vista to javafx.fxml;
    opens co.edu.poli.parcial.controlador to javafx.fxml; // <-- NECESARIO

    exports co.edu.poli.parcial.vista;
}
