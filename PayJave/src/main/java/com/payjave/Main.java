package com.payjave;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Clase principal de la aplicación PayJave
 * Inicia la aplicación JavaFX y carga la interfaz de usuario inicial
 * Maneja errores de inicialización y proporciona guías de solución
 */
public class Main extends Application {

    /**
     * Metodo principal de inicio de JavaFX
     * Configura la ventana principal y carga la pantalla de login
     *
     * @param primaryStage Escenario principal proporcionado por JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Intentar cargar login.fxml como pantalla inicial
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/payjave/views/login.fxml"));
            Parent root = loader.load();

            // Configurar la ventana principal
            primaryStage.setTitle("PayJave - Plataforma de Pagos Universitaria");
            primaryStage.setScene(new Scene(root, 800, 600));
            primaryStage.setMinWidth(600);   // Tamaño mínimo para usabilidad
            primaryStage.setMinHeight(500);
            primaryStage.show(); // Mostrar la ventana

        } catch (Exception e) {
            // Manejo de errores durante la inicialización
            e.printStackTrace();
            showErrorAlert("Error de Inicio",
                    "No se pudo cargar la aplicación: " + e.getMessage() +
                            "\n\nAsegúrate de que:\n" +
                            "1. Los archivos FXML estén en src/main/resources/com/payjave/views/\n" +
                            "2. Los controladores tengan los nombres correctos\n" +
                            "3. Las dependencias estén configuradas correctamente");
        }
    }

    /**
     * Muestra una alerta de error con información detallada
     * Útil para debugging durante el desarrollo
     *
     * @param title Título de la alerta
     * @param message Mensaje detallado del error
     */
    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("Error de Configuración");
        alert.setContentText(message);
        alert.showAndWait(); // Mostrar y esperar a que el usuario la cierre
    }

    /**
     * Metodo main - punto de entrada de la aplicación Java
     * Delega el control a JavaFX Application
     *
     * @param args Argumentos de línea de comandos
     */
    public static void main(String[] args) {
        launch(args); // Iniciar la aplicación JavaFX
    }
}