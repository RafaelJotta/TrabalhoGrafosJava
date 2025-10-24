module com.example.trabalhografos {
    requires javafx.controls;
    requires javafx.fxml;

    // AQUI ESTÁ O MÓDULO CORRETO
    requires org.kordamp.bootstrapfx.core;

    opens com.example.trabalhografos to javafx.fxml;
    exports com.example.trabalhografos;
}