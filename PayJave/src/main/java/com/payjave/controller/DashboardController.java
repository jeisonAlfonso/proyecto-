package com.payjave.controller;

import com.payjave.Main;
import com.payjave.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.stage.Stage;

/**
 * Controlador para el dashboard principal de la aplicación
 * Pantalla central que muestra información del usuario y permite navegación
 */
public class DashboardController {

    // Componentes de la interfaz gráfica
    @FXML private Label welcomeLabel;      // Etiqueta de bienvenida
    @FXML private Label userInfoLabel;     // Etiqueta con información del usuario
    @FXML private Button logoutButton;     // Botón para cerrar sesión
    @FXML private Button profileButton;    // Botón para acceder al perfil

    private User usuario;                  // Usuario actual de la sesión

    /**
     * Inicializa el controlador con el usuario logueado
     * @param usuario Usuario autenticado en el sistema
     */
    public void inicializarConUsuario(User usuario) {
        this.usuario = usuario;
        actualizarInterfaz();
    }

    /**
     * Actualiza la interfaz con la información del usuario
     * Muestra estado del perfil y personaliza el botón de perfil
     */
    private void actualizarInterfaz() {
        if (usuario != null) {
            welcomeLabel.setText("¡Bienvenido a PayJave!");
            String profileStatus = usuario.isProfileCompleted() ? "✓ Perfil Completo" : "⚠ Perfil Incompleto";
            userInfoLabel.setText("Hola, " + usuario.getName() +
                    "\nEmail: " + usuario.getEmail() +
                    "\nRol: " + usuario.getRole().getDescription() +
                    "\nEstado: " + profileStatus);

            // Configurar botón de perfil según el estado de completitud
            if (!usuario.isProfileCompleted()) {
                profileButton.setText("Completar Perfil");
                profileButton.setStyle("-fx-background-color: #ffc107; -fx-text-fill: black; -fx-font-weight: bold;");
            } else {
                profileButton.setText("Ver/Editar Perfil");
                profileButton.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-weight: bold;");
            }
        }
    }

    /**
     * Maneja la navegación a la pantalla de perfil
     * Pasa el usuario actual al controlador de perfil
     */
    @FXML
    private void handleProfile() {
        try {
            Stage stage = (Stage) profileButton.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/payjave/views/profile.fxml"));
            Parent root = loader.load();

            ProfileController controller = loader.getController();
            controller.setUser(usuario);

            stage.setScene(new Scene(root, 1000, 700));
            stage.setTitle("PayJave - Perfil de Usuario");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Maneja el cierre de sesión
     * Navega de vuelta a la pantalla de login
     */
    @FXML
    private void handleLogout() {
        try {
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/payjave/views/login.fxml"));
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("PayJave - Iniciar Sesión");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}