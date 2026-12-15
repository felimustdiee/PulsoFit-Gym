package cl.duoc.pulsofit;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource("view/styles.css").toExternalForm());
        stage.setTitle("PulsoFit Gym — Gestión de Membresías y Socios");
        stage.setMinWidth(1050);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }
}
