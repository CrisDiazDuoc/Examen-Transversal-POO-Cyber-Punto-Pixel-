package cl.duoc.puntopixel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la ventana principal definida en main-view.fxml.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Cyber Punto Pixel · Sesiones");
        stage.setScene(scene);
        stage.setMinWidth(1040);
        stage.setMinHeight(710);
        stage.show();
    }
}
