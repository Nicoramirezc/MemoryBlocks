module com.example.memoryblock {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.memoryblock to javafx.fxml;
    exports com.example.memoryblock;
    exports com.example.memoryblock.controller;
    exports com.example.memoryblock.model;

    opens com.example.memoryblock.controller to javafx.fxml, org.junit.platform.commons;
    opens com.example.memoryblock.model to java.base, org.junit.platform.commons;
}
