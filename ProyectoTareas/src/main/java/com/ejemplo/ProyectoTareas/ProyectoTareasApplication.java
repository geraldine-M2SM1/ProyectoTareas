package com.ejemplo.ProyectoTareas;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Optional;

@SpringBootApplication
public class ProyectoTareasApplication  extends Application {
	private ConfigurableApplicationContext applicationContext;
	/*public static void main(String[] args) {
		SpringApplication.run(ProyectoTareasApplication.class, args);
	}*/

	@Override
	public void init() throws Exception {
		//Throws dice que este metodo puede lanzar un error si esto/algo falla
		String [] args = getParameters().getRaw().toArray(new String[0]);
		//Necesesario para que spring inicialice
		applicationContext= new SpringApplicationBuilder(ProyectoTareasApplication.class)
				.headless(false).run(args);
	}
	@Override
	public void start(Stage stage)throws Exception {
		//Declaramos esa variable (misma que nos carga archivo fxml)
		//Carga el formulario, cargando en moemoria
		FXMLLoader loader =
				new FXMLLoader(getClass().getResource("/InicioVista.fxml"));
		//Construye un objeto, regresando como valor de retorno.
		loader.setControllerFactory(applicationContext::getBean);
		Parent root = loader.load();
		stage.setTitle("Tareas");
		stage.setScene(new Scene(root, 600, 400));
		stage.setOnCloseRequest(event ->{
		mostrarDlgConfirmCierre(stage);
		event.consume();
		});
		stage.show();
	}
	@Override
	public void stop()throws Exception{
		applicationContext.close();
		Platform.exit();
	}
	//Mensaje de confirmacion de salida, preguntando si realmente el usuario quietre salir de la ventana
		private void mostrarDlgConfirmCierre(Stage stage){
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Confirmar cierre");
		alert.setHeaderText("¿Cerrara la aplicacion de tareas?");
		alert.setContentText("Elige tu respuesta.");
            Optional<ButtonType> resp=alert.showAndWait();
			if (resp.isPresent()&& resp.get()== ButtonType.OK){
				stage.close();
			}

		}
}
