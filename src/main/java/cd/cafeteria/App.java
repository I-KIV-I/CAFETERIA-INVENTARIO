package cd.cafeteria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/cd/cafeteria/view/vistaMenu.fxml"));
        Scene escena = new Scene(loader.load());
        stage.setTitle("Inventario Cafetería");
        stage.setScene(escena);
        stage.show();
    }
}
