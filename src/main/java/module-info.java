module cl.duoc {
    requires javafx.controls;
    requires javafx.fxml;

    opens cl.duoc to javafx.fxml;
    exports cl.duoc;
}
