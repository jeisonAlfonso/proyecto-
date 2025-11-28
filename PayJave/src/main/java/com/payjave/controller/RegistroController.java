package com.payjave.controller;

import com.payjave.logicadenegocio.casosdeuso.RegisterUserUseCase;
import com.payjave.logicadenegocio.casosdeuso.RegistrationResult;
import com.payjave.model.Role;
import com.payjave.repository.UserRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.regex.Pattern;

/**
 * Controlador para la pantalla de registro de nuevos usuarios
 * Maneja la creación de cuentas con validación de datos y asignación de roles
 */
public class RegistroController {

    // Componentes de la interfaz gráfica
    @FXML private TextField nombreField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> rolComboBox;     // Selector de rol de usuario
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private CheckBox terminosCheckBox;        // Aceptación de términos y condiciones
    @FXML private Button registroButton;
    @FXML private Button loginButton;
    @FXML private VBox mensajeContainer;            // Contenedor para mensajes de estado
    @FXML private Label mensajeLabel;               // Etiqueta para mostrar mensajes
    @FXML private ProgressIndicator progressIndicator; // Indicador de progreso durante registro

    // Casos de uso y repositorios
    private RegisterUserUseCase registerUseCase;
    private UserRepository userRepository;

    // Patrón regex para validar correos institucionales
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@javeriana\\.edu\\.co$", Pattern.CASE_INSENSITIVE);

    /**
     * Método de inicialización llamado automáticamente por JavaFX
     * Configura los casos de uso, inicializa el ComboBox de roles y configura validaciones
     */
    @FXML
    public void initialize() {
        this.userRepository = UserRepository.getInstance();
        this.registerUseCase = new RegisterUserUseCase(userRepository);

        inicializarComboBoxRoles();
        configurarValidaciones();

        System.out.println("=== REGISTRO CONTROLLER INICIALIZADO ===");
        userRepository.printAllUsers(); // Debug: mostrar usuarios existentes en consola
    }

    /**
     * Inicializa el ComboBox con los roles disponibles en el sistema
     */
    private void inicializarComboBoxRoles() {
        // Llenar el ComboBox con los roles disponibles
        rolComboBox.getItems().addAll(
                "Estudiante",
                "Funcionario",
                "Docente",
                "Comercio"
        );

        // Establecer valor por defecto
        rolComboBox.setValue("Estudiante");

        // Agregar listener para validaciones cuando cambia el rol
        rolComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            actualizarEstadoBoton();
        });
    }

    /**
     * Configura los listeners para validación en tiempo real de todos los campos
     */
    private void configurarValidaciones() {
        emailField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty() && !esEmailValido(newValue)) {
                emailField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2px;");
            } else {
                emailField.setStyle("-fx-border-color: #ddd; -fx-border-width: 1px;");
            }
            actualizarEstadoBoton();
        });

        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            validarCoincidenciaPassword();
            actualizarEstadoBoton();
        });

        confirmPasswordField.textProperty().addListener((observable, oldValue, newValue) -> {
            validarCoincidenciaPassword();
            actualizarEstadoBoton();
        });

        terminosCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> {
            actualizarEstadoBoton();
        });
    }

    /**
     * Valida que las contraseñas coincidan y aplica estilos visuales
     */
    private void validarCoincidenciaPassword() {
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        if (!confirm.isEmpty() && !password.equals(confirm)) {
            confirmPasswordField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2px;");
        } else {
            confirmPasswordField.setStyle("-fx-border-color: #ddd; -fx-border-width: 1px;");
        }
    }

    /**
     * Actualiza el estado del botón de registro basado en la validez de todos los campos
     */
    private void actualizarEstadoBoton() {
        boolean camposValidos = !nombreField.getText().trim().isEmpty() &&
                esEmailValido(emailField.getText()) &&
                rolComboBox.getValue() != null &&
                !passwordField.getText().isEmpty() &&
                passwordField.getText().equals(confirmPasswordField.getText()) &&
                terminosCheckBox.isSelected();

        registroButton.setDisable(!camposValidos);
    }

    /**
     * Maneja el proceso de registro de usuario
     * Valida el formulario y ejecuta el registro en un hilo separado
     */
    @FXML
    private void handleRegistro() {
        if (validarFormulario()) {
            progressIndicator.setVisible(true);
            mensajeContainer.setVisible(true);
            mensajeLabel.setText("Registrando usuario...");
            mensajeLabel.setStyle("-fx-text-fill: #2E86AB;");

            // Ejecutar registro en hilo separado para no bloquear la UI
            new Thread(() -> {
                try {
                    System.out.println("=== INICIANDO REGISTRO ===");
                    System.out.println("Email: " + emailField.getText().trim());
                    System.out.println("Nombre: " + nombreField.getText().trim());
                    System.out.println("Rol seleccionado: " + rolComboBox.getValue());

                    // Convertir el rol seleccionado a enum Role
                    Role rol = convertirRolDesdeString(rolComboBox.getValue());

                    RegistrationResult resultado = registerUseCase.execute(
                            nombreField.getText().trim(),
                            emailField.getText().trim(),
                            passwordField.getText(),
                            rol  // ← Pasar el rol seleccionado
                    );

                    // Volver al hilo de JavaFX para actualizar la interfaz
                    javafx.application.Platform.runLater(() -> {
                        progressIndicator.setVisible(false);

                        if (resultado.isSuccess()) {
                            manejarRegistroExitoso(resultado);
                        } else {
                            manejarRegistroFallido(resultado);
                        }
                    });

                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        progressIndicator.setVisible(false);
                        mensajeLabel.setText("✗ Error inesperado: " + e.getMessage());
                        mensajeLabel.setStyle("-fx-text-fill: #e74c3c;");
                    });
                }
            }).start();
        }
    }

    /**
     * Navega a la pantalla de login
     */
    @FXML
    private void handleIrALogin() {
        try {
            Stage stage = (Stage) loginButton.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/payjave/views/login.fxml"));
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("PayJave - Iniciar Sesión");
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlertaError("Error de Navegación", "No se pudo ir a la pantalla de login: " + e.getMessage());
        }
    }

    /**
     * Convierte el string del ComboBox a enum Role
     * @param rolString String del rol seleccionado
     * @return Enum Role correspondiente
     */
    private Role convertirRolDesdeString(String rolString) {
        switch (rolString) {
            case "Estudiante":
                return Role.STUDENT;
            case "Funcionario":
                return Role.EMPLOYEE;
            case "Docente":
                return Role.TEACHER;
            case "Comercio":
                return Role.COMMERCE;
            default:
                return Role.STUDENT; // Valor por defecto
        }
    }

    /**
     * Maneja un registro exitoso
     * Muestra mensaje de éxito y navega de vuelta al login después de un delay
     */
    private void manejarRegistroExitoso(RegistrationResult resultado) {
        mensajeLabel.setText("✓ " + resultado.getMessage());
        mensajeLabel.setStyle("-fx-text-fill: #27ae60;");

        // Mostrar usuarios en consola para debug
        userRepository.printAllUsers();

        // Mostrar mensaje de éxito y luego volver al login después de 2 segundos
        new Thread(() -> {
            try {
                Thread.sleep(2000);

                javafx.application.Platform.runLater(() -> {
                    volverALogin();
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * Maneja un registro fallido
     * Muestra mensaje de error y resalta campos problemáticos
     */
    private void manejarRegistroFallido(RegistrationResult resultado) {
        mensajeLabel.setText("✗ " + resultado.getMessage());
        mensajeLabel.setStyle("-fx-text-fill: #e74c3c;");

        // Resaltar campo de email si el error está relacionado
        if (resultado.getMessage().contains("correo electrónico")) {
            emailField.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2px;");
        }
    }

    /**
     * Navega de vuelta a la pantalla de login
     */
    private void volverALogin() {
        try {
            Stage stage = (Stage) registroButton.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/payjave/views/login.fxml"));
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("PayJave - Iniciar Sesión");
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlertaError("Error de Navegación", "No se pudo volver a la pantalla de login: " + e.getMessage());
        }
    }

    /**
     * Valida el formulario completo antes del envío
     * @return true si el formulario es válido, false en caso contrario
     */
    private boolean validarFormulario() {
        StringBuilder errores = new StringBuilder();

        if (nombreField.getText().trim().isEmpty()) {
            errores.append("• El nombre completo es obligatorio\n");
        }

        if (!esEmailValido(emailField.getText())) {
            errores.append("• Debe usar un correo institucional (@javeriana.edu.co)\n");
        }

        if (rolComboBox.getValue() == null) {
            errores.append("• Debe seleccionar un tipo de usuario\n");
        }

        if (passwordField.getText().length() < 6) {
            errores.append("• La contraseña debe tener al menos 6 caracteres\n");
        }

        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            errores.append("• Las contraseñas no coinciden\n");
        }

        if (!terminosCheckBox.isSelected()) {
            errores.append("• Debe aceptar los términos y condiciones\n");
        }

        if (errores.length() > 0) {
            mostrarAlertaError("Errores en el formulario", errores.toString());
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
     * Muestra una alerta de error
     */
    private void mostrarAlertaError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}