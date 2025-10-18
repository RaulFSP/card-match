package app;



import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class App extends Application{

	
	private Scene scene;
	
	public static void main(String[] args) {
		launch(args);

	}

	@Override
	public void start(Stage primaryStage) throws Exception {
		
		scene = new Scene(new MainPane());
		scene.getStylesheets().add(getClass().getResource("/static/css/style.css").toExternalForm());
		Image icone = new Image(getClass().getResource("/static/puzzle_icon.png").toExternalForm());
		primaryStage.setResizable(false);
		primaryStage.getIcons().add(icone);
		primaryStage.setTitle("Matching cards");
		primaryStage.setScene(scene);
		primaryStage.show();
		
		
	}

}
