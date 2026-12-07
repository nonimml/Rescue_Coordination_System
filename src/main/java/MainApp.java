import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/view/WildCare.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1150, 625);
        scene.getStylesheets().add(MainApp.class.getResource("/view/wildcare.css").toExternalForm());
        stage.setTitle("Wildlife Rescue Coordination System");
        stage.setScene(scene);
        stage.show();
    }
}
