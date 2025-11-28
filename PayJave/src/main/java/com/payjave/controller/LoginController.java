package com.payjave.controller;

import com.payjave.logicadenegocio.casosdeuso.AuthenticateUserUseCase;
import com.payjave.logicadenegocio.casosdeuso.GenerateTokenUseCase;
import com.payjave.logicadenegocio.casosdeuso.AuthenticationResult; // ← NUEVO IMPORT
import com.payjave.logicadenegocio.casosdeuso.TokenResult; // ← NUEVO IMPORT
import com.payjave.repository.UserRepository;
import com.payjave.repository.SessionRepository;
import com.payjave.util.PreferencesManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.regex.Pattern;

/**
 * Controlador para la pantalla de inicio de sesión
 * Maneja la autenticación de usuarios y navegación inicial
 */
public class LoginController {

    // Componentes de la interfaz gráfica
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private CheckBox rememberSessionCheckBox; // Checkbox para recordar sesión
    @FXML private Button loginButton;
    @FXML private Button recoverButton;
    @FXML private Button registerButton;
    @FXML private VBox messageContainer;           // Contenedor para mensajes de estado
    @FXML private Label messageLabel;              // Etiqueta para mostrar mensajes
    @FXML private ProgressIndicator progressIndicator; // Indicador de progreso durante login

    // Casos de uso y repositorios
    private AuthenticateUserUseCase authenticateUseCase;
    private GenerateTokenUseCase generateTokenUseCase;
    private UserRepository userRepository;
    private SessionRepository sessionRepository;

    // Patrón regex para validar correos institucionales de la universidad
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@javeriana\\.edu\\.co$", Pattern.CASE_INSENSITIVE);

    /**
     * Método de inicialización llamado automáticamente por JavaFX
     * Configura los casos de uso, carga credenciales guardadas y configura validaciones
     */
    @FXML
    public void initialize() {
        // Usar Singleton en lugar de nuevas instancias
        this.userRepository = UserRepository.getInstance();
        this.sessionRepository = SessionRepository.getInstance();
        this.authenticateUseCase = new AuthenticateUserUseCase(userRepository);
        this.generateTokenUseCase = new GenerateTokenUseCase(sessionRepository);

        System.out.println("=== LOGIN CONTROLLER INICIALIZADO ===");
        userRepository.printAllUsers(); // Debug: mostrar usuarios en consola

        cargarCredencialesGuardadas();
        configurarValidaciones();
    }

    /**
     * Carga las credenciales guardadas en las preferencias del sistema
     * Si existe un email guardado, lo carga en el campo correspondiente
     */
    private void cargarCredencialesGuardadas() {
        String savedEmail = PreferencesManager.getSavedEmail();
        if (savedEmail != null && !savedEmail.isEmpty()) {
            emailField.setText(savedEmail);
            rememberSessionCheckBox.setSelected(true);
        }
    }

    /**
     * Configura los listeners para validación en tiempo real
     * Valida el formato del email y habilita/deshabilita el botón de login
     */
    private void configurarValidaciones() {
        emailField.textProperty().addListener((observable, oldValue, newValue) -> {
            validarEmail(newValue);
            actualizarEstadoBoton();
        });

        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            actualizarEstadoBoton();
        });
    }

    /**
     * Valida el formato del email y aplica estilos visuales
     * @param email Email a validar
     */
    private void validarEmail(String email) {
        if (!email.isEmpty() && !esEmailValido(email)) {
            emailField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2px;");
        } else {
            emailField.setStyle("-fx-border-color: #ddd; -fx-border-width: 1px;");
        }
    }

    /**
     * Actualiza el estado del botón de login basado en la validez de los campos
     */
    private void actualizarEstadoBoton() {
        boolean camposValidos = !emailField.getText().trim().isEmpty() &&
                esEmailValido(emailField.getText()) &&
                !passwordField.getText().isEmpty();

        loginButton.setDisable(!camposValidos);
    }

    /**
     * Maneja el proceso de inicio de sesión
     * Valida el formulario y ejecuta la autenticación en un hilo separado
     */
    @FXML
    private void handleLogin() {
        if (validarFormulario()) {
            progressIndicator.setVisible(true);
            messageContainer.setVisible(true);
            messageLabel.setText("Verificando credenciales...");
            messageLabel.setStyle("-fx-text-fill: #2E86AB;");

            // Ejecutar autenticación en hilo separado para no bloquear la UI
            new Thread(() -> {
                try {
                    // 1. Autenticar usuario
                    AuthenticationResult authResult = // ← Cambiado aquí
                            authenticateUseCase.execute(
                                    emailField.getText().trim(),
                                    passwordField.getText()
                            );

                    // Volver al hilo de JavaFX para actualizar la interfaz
                    javafx.application.Platform.runLater(() -> {
                        progressIndicator.setVisible(false);

                        if (authResult.isSuccess()) {
                            // 2. Generar token de sesión
                            TokenResult tokenResult = // ← Cambiado aquí
                                    generateTokenUseCase.execute(
                                            authResult.getUser().getId(),
                                            authResult.getUser().getEmail(),
                                            24 // 24 horas de validez
                                    );

                            if (tokenResult.isSuccess()) {
                                manejarLoginExitoso(authResult, tokenResult);
                            } else {
                                manejarLoginFallido("Error al generar sesión: " + tokenResult.getMessage());
                            }
                        } else {
                            manejarLoginFallido(authResult.getMessage());
                        }
                    });

                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        progressIndicator.setVisible(false);
                        manejarLoginFallido("Error inesperado: " + e.getMessage());
                    });
                }
            }).start();
        }
    }

    /**
     * Maneja un login exitoso
     * Guarda credenciales si es necesario y navega al dashboard
     */
    private void manejarLoginExitoso(AuthenticationResult authResult, TokenResult tokenResult) { // ← Cambiado aquí
        messageLabel.setText("✓ " + authResult.getMessage());
        messageLabel.setStyle("-fx-text-fill: #27ae60;");

        // Guardar credenciales y token si el usuario seleccionó "recordar sesión"
        if (rememberSessionCheckBox.isSelected()) {
            PreferencesManager.saveEmail(emailField.getText().trim());
            PreferencesManager.saveToken(tokenResult.getToken());
        } else {
            PreferencesManager.clearCredentials();
        }

        // Navegar al dashboard o pantalla de completar perfil
        navegarADashboard(authResult.getUser());
    }

    /**
     * Maneja un login fallido
     * Muestra mensaje de error y limpia campos sensibles
     */
    private void manejarLoginFallido(String errorMessage) {
        messageLabel.setText("✗ " + errorMessage);
        messageLabel.setStyle("-fx-text-fill: #e74c3c;");

        // Limpiar campos por seguridad
        passwordField.clear();
        passwordField.requestFocus();
    }

    /**
     * Maneja la recuperación de contraseña (placeholder)
     */
    @FXML
    private void handleRecoverPassword() {
        mostrarAlertaInfo("Recuperar Contraseña",
                "Se enviará un enlace de recuperación a su correo institucional.");
    }

    /**
     * Navega a la pantalla de registro
     */
    @FXML
    private void handleGoToRegister() {
        try {
            Stage stage = (Stage) registerButton.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/payjave/views/registro.fxml"));
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("PayJave - Registro de Usuario");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Valida el formulario completo antes del envío
     * @return true si el formulario es válido, false en caso contrario
     */
    private boolean validarFormulario() {
        if (!esEmailValido(emailField.getText())) {
            mostrarAlertaError("Error de validación", "Debe usar un correo institucional (@javeriana.edu.co)");
            return false;
        }

        if (passwordField.getText().isEmpty()) {
            mostrarAlertaError("Error de validación", "La contraseña es obligatoria");
            return false;
        }

        return true;
    }

    /**
     * Valida el formato del correo electrónico
     * @param email Email a validar
     * @return true si el email tiene formato válido, false en caso contrario
     */
    private boolean esEmailValido(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Navega al dashboard o pantalla de completar perfil según el estado del usuario
     * @param user Usuario autenticado
     */
    private void navegarADashboard(com.payjave.model.User user) {
        try {
            Stage stage = (Stage) loginButton.getScene().getWindow();

            // Si el perfil no está completo, redirigir a la pantalla de perfil
            if (!user.isProfileCompleted()) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/payjave/views/profile.fxml"));
                Parent root = loader.load();

                ProfileController controller = loader.getController();
                controller.setUser(user);

                stage.setScene(new Scene(root, 1000, 700));
                stage.setTitle("PayJave - Completar Perfil");
            } else {
                // Si el perfil está completo, ir al dashboard normal
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/payjave/views/dashboard.fxml"));
                Parent root = loader.load();

                DashboardController controller = loader.getController();
                controller.inicializarConUsuario(user);

                stage.setScene(new Scene(root, 1000, 700));
                stage.setTitle("PayJave - Dashboard");
            }

            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlertaError("Error de navegación", "No se pudo cargar la siguiente pantalla: " + e.getMessage());
        }
    }

    /**
     * Muestra una alerta de error
     */
    private void mostrarAlertaError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    /**
     * Muestra una alerta informativa
     */
    private void mostrarAlertaInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}