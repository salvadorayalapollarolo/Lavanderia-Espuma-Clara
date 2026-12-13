package cl.duoc.espumaclara;

import cl.duoc.espumaclara.controller.MainController;
import cl.duoc.espumaclara.dao.PedidoDAOImpl;
import cl.duoc.espumaclara.repository.LavanderiaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        MainController controller = loader.getController();
        controller.setRepository(new LavanderiaRepository(new PedidoDAOImpl()));
        stage.setTitle("Lavandería Espuma Clara - Pedidos de lavado");
        stage.setScene(scene);
        stage.show();
    }
}
