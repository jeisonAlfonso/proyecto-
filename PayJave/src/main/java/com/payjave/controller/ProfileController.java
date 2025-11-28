package com.payjave.controller;

import com.payjave.Main;
import com.payjave.logicadenegocio.casosdeuso.CompleteProfileUseCase;
import com.payjave.logicadenegocio.casosdeuso.GetInventoryUseCase;
import com.payjave.logicadenegocio.casosdeuso.InventoryResult;
import com.payjave.logicadenegocio.casosdeuso.ProfileCompletionResult;
import com.payjave.model.Product;
import com.payjave.model.User;
import com.payjave.model.Role;
import com.payjave.model.RoleRestriction;
import com.payjave.repository.UserRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

/**
 * Controlador para la pantalla de perfil de usuario
 * Gestiona la configuración del perfil, permisos por rol e inventario para comercios
 */
public class ProfileController {

    // Componentes de la interfaz gráfica inyectados por FXML
    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;
    @FXML private TabPane profileTabPane;           // Panel de pestañas para organizar las secciones
    @FXML private Tab profileDataTab;               // Pestaña de datos del perfil
    @FXML private Tab permissionsTab;               // Pestaña de información de permisos
    @FXML private Tab inventoryTab;                 // Pestaña de inventario (solo para comercios)
    @FXML private VBox profileFormContainer;        // Contenedor del formulario de perfil
    @FXML private VBox allowedFeaturesContainer;    // Contenedor de funcionalidades permitidas
    @FXML private VBox restrictedFeaturesContainer; // Contenedor de funcionalidades restringidas
    @FXML private VBox inventoryContainer;          // Contenedor del inventario
    @FXML private Label inventorySummaryLabel;      // Etiqueta de resumen del inventario
    @FXML private VBox productsListContainer;       // Lista de productos del inventario
    @FXML private Button refreshInventoryButton;    // Botón para actualizar inventario
    @FXML private Button saveProfileButton;         // Botón para guardar perfil
    @FXML private Button backButton;                // Botón para volver al dashboard
    @FXML private Button addProductButton;          // Botón para añadir producto (placeholder)
    @FXML private Button editProductButton;         // Botón para editar producto (placeholder)
    @FXML private Button deleteProductButton;       // Botón para eliminar producto (placeholder)

    private User currentUser;                       // Usuario actual de la sesión
    private CompleteProfileUseCase completeProfileUseCase; // Caso de uso para completar perfil
    private UserRepository userRepository;          // Repositorio de usuarios

    /**
     * Método de inicialización llamado automáticamente por JavaFX
     * Configura los casos de uso y prepara la interfaz
     */
    @FXML
    public void initialize() {
        this.completeProfileUseCase = new CompleteProfileUseCase();
        this.userRepository = UserRepository.getInstance();
        setupTabs();
    }

    /**
     * Establece el usuario actual y actualiza la interfaz
     * @param user Usuario logueado en el sistema
     */
    public void setUser(User user) {
        this.currentUser = user;
        updateUI();
        loadProfileForm();
        loadPermissionsInfo();

        // ← CORREGIDO: Ocultar pestaña de inventario para roles que no son comercio
        if (currentUser.getRole() != Role.COMMERCE) {
            profileTabPane.getTabs().remove(inventoryTab);
        } else {
            // ← NUEVO: Precargar inventario para comercios
            loadInventory();
        }
    }

    /**
     * Configura los listeners para cambiar entre pestañas
     * Carga la información correspondiente cuando se selecciona una pestaña
     */
    private void setupTabs() {
        profileTabPane.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldTab, newTab) -> {
                    if (newTab == permissionsTab) {
                        loadPermissionsInfo();
                    } else if (newTab == inventoryTab && currentUser != null &&
                            currentUser.getRole() == Role.COMMERCE) {
                        loadInventory();
                    }
                });
    }

    /**
     * Actualiza los elementos de la interfaz con la información del usuario
     */
    private void updateUI() {
        if (currentUser != null) {
            welcomeLabel.setText("Bienvenido, " + currentUser.getName());
            roleLabel.setText("Rol: " + currentUser.getRole().getDescription());

            if (currentUser.isProfileCompleted()) {
                saveProfileButton.setText("Actualizar Perfil");
            }
        }
    }

    /**
     * Carga el formulario de perfil según el rol del usuario
     * Cada rol tiene campos específicos
     */
    private void loadProfileForm() {
        profileFormContainer.getChildren().clear();

        Role role = currentUser.getRole();
        Map<String, Object> currentProfile = currentUser.getProfileData();

        // Switch para crear formularios específicos por rol
        switch (role) {
            case STUDENT:
                createStudentForm(currentProfile);
                break;
            case TEACHER:
                createTeacherForm(currentProfile);
                break;
            case EMPLOYEE:
                createEmployeeForm(currentProfile);
                break;
            case COMMERCE:
                createCommerceForm(currentProfile);
                break;
            case ADMIN:
                createAdminForm(currentProfile);
                break;
        }
    }

    /**
     * Crea el formulario específico para estudiantes
     * @param currentProfile Datos actuales del perfil para prellenar campos
     */
    private void createStudentForm(Map<String, Object> currentProfile) {
        // Carrera
        TextField carreraField = new TextField();
        carreraField.setPromptText("Ingrese su carrera");
        if (currentProfile.containsKey("carrera")) {
            carreraField.setText(currentProfile.get("carrera").toString());
        }

        // Semestre
        TextField semestreField = new TextField();
        semestreField.setPromptText("Semestre actual");
        if (currentProfile.containsKey("semestre")) {
            semestreField.setText(currentProfile.get("semestre").toString());
        }

        // Número de matrícula
        TextField matriculaField = new TextField();
        matriculaField.setPromptText("Número de matrícula");
        if (currentProfile.containsKey("matricula")) {
            matriculaField.setText(currentProfile.get("matricula").toString());
        }

        // Tipo de beca
        ComboBox<String> becaCombo = new ComboBox<>();
        becaCombo.getItems().addAll("Ninguna", "Académica", "Deportiva", "Cultural", "Socioeconómica");
        becaCombo.setPromptText("Seleccione tipo de beca");
        if (currentProfile.containsKey("beca")) {
            becaCombo.setValue(currentProfile.get("beca").toString());
        }

        // Métodos de pago preferidos
        CheckBox pagoTarjeta = new CheckBox("Tarjeta de crédito/débito");
        CheckBox pagoTransferencia = new CheckBox("Transferencia bancaria");
        CheckBox pagoEfectivo = new CheckBox("Efectivo en ventanilla");

        // Contacto de emergencia
        TextField contactoField = new TextField();
        contactoField.setPromptText("Nombre y teléfono de contacto de emergencia");
        if (currentProfile.containsKey("contactoEmergencia")) {
            contactoField.setText(currentProfile.get("contactoEmergencia").toString());
        }

        // Agregar campos al formulario
        profileFormContainer.getChildren().addAll(
                new Label("Carrera:"), carreraField,
                new Label("Semestre:"), semestreField,
                new Label("Matrícula:"), matriculaField,
                new Label("Tipo de beca:"), becaCombo,
                new Label("Métodos de pago preferidos:"), pagoTarjeta, pagoTransferencia, pagoEfectivo,
                new Label("Contacto de emergencia:"), contactoField
        );

        // Configurar acción del botón guardar con los datos del formulario
        saveProfileButton.setOnAction(e -> saveStudentProfile(
                carreraField.getText(),
                semestreField.getText(),
                matriculaField.getText(),
                becaCombo.getValue(),
                contactoField.getText()
        ));
    }

    /**
     * Crea el formulario específico para profesores
     * @param currentProfile Datos actuales del perfil para prellenar campos
     */
    private void createTeacherForm(Map<String, Object> currentProfile) {
        // Departamento académico
        TextField departamentoField = new TextField();
        departamentoField.setPromptText("Departamento académico");
        if (currentProfile.containsKey("departamento")) {
            departamentoField.setText(currentProfile.get("departamento").toString());
        }

        // Nómina interna
        TextField nominaField = new TextField();
        nominaField.setPromptText("Número de nómina");
        if (currentProfile.containsKey("nomina")) {
            nominaField.setText(currentProfile.get("nomina").toString());
        }

        // Tipo de contrato
        ComboBox<String> contratoCombo = new ComboBox<>();
        contratoCombo.getItems().addAll("Tiempo completo", "Medio tiempo", "Por horas");
        contratoCombo.setPromptText("Tipo de contrato");
        if (currentProfile.containsKey("tipoContrato")) {
            contratoCombo.setValue(currentProfile.get("tipoContrato").toString());
        }

        // Cuenta bancaria
        TextField cuentaField = new TextField();
        cuentaField.setPromptText("Cuenta bancaria para pagos");
        if (currentProfile.containsKey("cuentaBancaria")) {
            cuentaField.setText(currentProfile.get("cuentaBancaria").toString());
        }

        // Autorización descuentos
        CheckBox autorizacionCheck = new CheckBox("Autorizo descuentos por nómina");
        if (currentProfile.containsKey("autorizacionDescuentos")) {
            autorizacionCheck.setSelected(Boolean.parseBoolean(currentProfile.get("autorizacionDescuentos").toString()));
        }

        profileFormContainer.getChildren().addAll(
                new Label("Departamento:"), departamentoField,
                new Label("Nómina:"), nominaField,
                new Label("Tipo de contrato:"), contratoCombo,
                new Label("Cuenta bancaria:"), cuentaField,
                autorizacionCheck
        );

        saveProfileButton.setOnAction(e -> saveTeacherProfile(
                departamentoField.getText(),
                nominaField.getText(),
                contratoCombo.getValue(),
                cuentaField.getText(),
                autorizacionCheck.isSelected()
        ));
    }

    /**
     * Crea el formulario específico para empleados administrativos
     * @param currentProfile Datos actuales del perfil para prellenar campos
     */
    private void createEmployeeForm(Map<String, Object> currentProfile) {
        TextField departamentoField = new TextField();
        departamentoField.setPromptText("Departamento/Área");
        if (currentProfile.containsKey("departamento")) {
            departamentoField.setText(currentProfile.get("departamento").toString());
        }

        TextField cargoField = new TextField();
        cargoField.setPromptText("Cargo");
        if (currentProfile.containsKey("cargo")) {
            cargoField.setText(currentProfile.get("cargo").toString());
        }

        TextField nominaField = new TextField();
        nominaField.setPromptText("Nómina institucional");
        if (currentProfile.containsKey("nomina")) {
            nominaField.setText(currentProfile.get("nomina").toString());
        }

        ComboBox<String> nivelAccesoCombo = new ComboBox<>();
        nivelAccesoCombo.getItems().addAll("Básico", "Intermedio", "Avanzado", "Administrador");
        nivelAccesoCombo.setPromptText("Nivel de acceso");
        if (currentProfile.containsKey("nivelAcceso")) {
            nivelAccesoCombo.setValue(currentProfile.get("nivelAcceso").toString());
        }

        CheckBox autorizacionCheck = new CheckBox("Autorizado para aprobación de pagos");
        if (currentProfile.containsKey("autorizacionPagos")) {
            autorizacionCheck.setSelected(Boolean.parseBoolean(currentProfile.get("autorizacionPagos").toString()));
        }

        profileFormContainer.getChildren().addAll(
                new Label("Departamento/Área:"), departamentoField,
                new Label("Cargo:"), cargoField,
                new Label("Nómina:"), nominaField,
                new Label("Nivel de acceso:"), nivelAccesoCombo,
                autorizacionCheck
        );

        saveProfileButton.setOnAction(e -> saveEmployeeProfile(
                departamentoField.getText(),
                cargoField.getText(),
                nominaField.getText(),
                nivelAccesoCombo.getValue(),
                autorizacionCheck.isSelected()
        ));
    }

    /**
     * Crea el formulario específico para comercios
     * @param currentProfile Datos actuales del perfil para prellenar campos
     */
    private void createCommerceForm(Map<String, Object> currentProfile) {
        ComboBox<String> tipoCombo = new ComboBox<>();
        tipoCombo.getItems().addAll("Cafetería", "Restaurante", "Papelería", "Fotocopiadora", "Tienda universitaria", "Otro");
        tipoCombo.setPromptText("Tipo de establecimiento");
        if (currentProfile.containsKey("tipoEstablecimiento")) {
            tipoCombo.setValue(currentProfile.get("tipoEstablecimiento").toString());
        }

        TextField rfcField = new TextField();
        rfcField.setPromptText("RFC/RIF del negocio");
        if (currentProfile.containsKey("rfc")) {
            rfcField.setText(currentProfile.get("rfc").toString());
        }

        TextField cuentaField = new TextField();
        cuentaField.setPromptText("Cuenta bancaria para depósitos");
        if (currentProfile.containsKey("cuentaBancaria")) {
            cuentaField.setText(currentProfile.get("cuentaBancaria").toString());
        }

        TextField horarioField = new TextField();
        horarioField.setPromptText("Horario de operación (ej: 8:00-18:00)");
        if (currentProfile.containsKey("horario")) {
            horarioField.setText(currentProfile.get("horario").toString());
        }

        TextField comisionField = new TextField();
        comisionField.setPromptText("Comisión universitaria (%)");
        if (currentProfile.containsKey("comision")) {
            comisionField.setText(currentProfile.get("comision").toString());
        }

        TextField limiteField = new TextField();
        limiteField.setPromptText("Límite de transacciones diarias");
        if (currentProfile.containsKey("limiteTransacciones")) {
            limiteField.setText(currentProfile.get("limiteTransacciones").toString());
        }

        profileFormContainer.getChildren().addAll(
                new Label("Tipo de establecimiento:"), tipoCombo,
                new Label("RFC/RIF:"), rfcField,
                new Label("Cuenta bancaria:"), cuentaField,
                new Label("Horario:"), horarioField,
                new Label("Comisión (%):"), comisionField,
                new Label("Límite transacciones:"), limiteField
        );

        saveProfileButton.setOnAction(e -> saveCommerceProfile(
                tipoCombo.getValue(),
                rfcField.getText(),
                cuentaField.getText(),
                horarioField.getText(),
                comisionField.getText(),
                limiteField.getText()
        ));
    }

    /**
     * Crea el formulario para administradores (sin campos editables)
     * @param currentProfile Datos actuales del perfil
     */
    private void createAdminForm(Map<String, Object> currentProfile) {
        Label infoLabel = new Label("Como administrador, su perfil está completo automáticamente.");
        infoLabel.setStyle("-fx-text-fill: #666; -fx-font-style: italic;");
        profileFormContainer.getChildren().add(infoLabel);

        saveProfileButton.setDisable(true);
        saveProfileButton.setText("Perfil Completo");
    }

    /**
     * Carga la información de permisos y restricciones según el rol del usuario
     */
    private void loadPermissionsInfo() {
        allowedFeaturesContainer.getChildren().clear();
        restrictedFeaturesContainer.getChildren().clear();

        Role role = currentUser.getRole();

        // Funcionalidades permitidas
        Label allowedTitle = new Label("Funcionalidades Disponibles:");
        allowedTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: green;");
        allowedFeaturesContainer.getChildren().add(allowedTitle);

        for (String feature : RoleRestriction.getAllowedFeatures(role)) {
            Label featureLabel = new Label("✅ " + feature);
            featureLabel.setWrapText(true);
            allowedFeaturesContainer.getChildren().add(featureLabel);
        }

        // Funcionalidades restringidas
        Label restrictedTitle = new Label("Funcionalidades No Disponibles:");
        restrictedTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: red;");
        restrictedFeaturesContainer.getChildren().add(restrictedTitle);

        for (String feature : RoleRestriction.getRestrictedFeatures(role)) {
            Label featureLabel = new Label("❌ " + feature);
            featureLabel.setWrapText(true);
            restrictedFeaturesContainer.getChildren().add(featureLabel);
        }
    }

    // ========== MÉTODOS PARA INVENTARIO (SOLO COMERCIO) ==========

    /**
     * Carga el inventario para usuarios con rol COMERCE
     */
    private void loadInventory() {
        productsListContainer.getChildren().clear();
        inventorySummaryLabel.setText("Cargando inventario...");

        GetInventoryUseCase inventoryUseCase = new GetInventoryUseCase();
        InventoryResult result = inventoryUseCase.getAvailableInventory(currentUser.getId());

        if (result.isSuccess()) {
            inventorySummaryLabel.setText(result.getMessage());
            inventorySummaryLabel.setStyle("-fx-text-fill: #2E86AB;");
            displayProducts(result.getProducts());
        } else {
            inventorySummaryLabel.setText("Error: " + result.getMessage());
            inventorySummaryLabel.setStyle("-fx-text-fill: red;");
        }
    }

    /**
     * Muestra la lista de productos en el inventario
     * @param products Lista de productos a mostrar
     */
    private void displayProducts(List<Product> products) {
        productsListContainer.getChildren().clear();

        if (products == null || products.isEmpty()) {
            Label noProductsLabel = new Label("No hay productos disponibles en stock");
            noProductsLabel.setStyle("-fx-text-fill: #666; -fx-font-style: italic; -fx-padding: 20;");
            productsListContainer.getChildren().add(noProductsLabel);
            return;
        }

        for (Product product : products) {
            VBox productCard = createProductCard(product);
            productsListContainer.getChildren().add(productCard);
        }
    }

    /**
     * Crea una tarjeta visual para mostrar un producto
     * @param product Producto a mostrar
     * @return VBox con la representación visual del producto
     */
    private VBox createProductCard(Product product) {
        VBox card = new VBox(5);
        card.setStyle("-fx-padding: 15; -fx-background-color: white; -fx-border-color: #ddd; " +
                "-fx-border-radius: 8; -fx-background-radius: 8; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");

        // Nombre y precio
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label nameLabel = new Label(product.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        Label priceLabel = new Label(String.format("$%,.0f", product.getPrice()));
        priceLabel.setStyle("-fx-text-fill: #2E86AB; -fx-font-weight: bold;");

        HBox.setHgrow(nameLabel, Priority.ALWAYS);
        header.getChildren().addAll(nameLabel, priceLabel);

        // Descripción
        Label descLabel = new Label(product.getDescription());
        descLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12;");
        descLabel.setWrapText(true);

        // Stock y categoría
        HBox footer = new HBox(10);
        footer.setAlignment(Pos.CENTER_LEFT);

        String stockStyle;
        if (product.getStock() > 10) {
            stockStyle = "-fx-text-fill: #27ae60; -fx-font-weight: bold;";
        } else if (product.getStock() > 0) {
            stockStyle = "-fx-text-fill: #f39c12; -fx-font-weight: bold;";
        } else {
            stockStyle = "-fx-text-fill: #e74c3c; -fx-font-weight: bold;";
        }

        Label stockLabel = new Label("Stock: " + product.getStock());
        stockLabel.setStyle(stockStyle);

        Label categoryLabel = new Label("Categoría: " + product.getCategory());
        categoryLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 11;");

        footer.getChildren().addAll(stockLabel, categoryLabel);

        card.getChildren().addAll(header, descLabel, footer);
        card.setMaxWidth(400);

        return card;
    }

    // ========== MÉTODOS DE ACCIÓN DE BOTONES ==========

    @FXML
    private void handleRefreshInventory() {
        loadInventory();
    }

    @FXML
    private void handleAddProduct() {
        // Botón sin funcionalidad - solo está presente visualmente
        // Futura implementación: abrir diálogo para añadir producto
    }

    @FXML
    private void handleEditProduct() {
        // Botón sin funcionalidad - solo está presente visualmente
        // Futura implementación: abrir diálogo para editar producto seleccionado
    }

    @FXML
    private void handleDeleteProduct() {
        // Botón sin funcionalidad - solo está presente visualmente
        // Futura implementación: eliminar producto seleccionado con confirmación
    }

    // ========== MÉTODOS DE GUARDADO DE PERFIL ==========

    /**
     * Guarda el perfil de estudiante
     */
    private void saveStudentProfile(String carrera, String semestre, String matricula,
                                    String beca, String contactoEmergencia) {
        Map<String, Object> profileData = new HashMap<>();
        profileData.put("carrera", carrera);
        profileData.put("semestre", semestre);
        profileData.put("matricula", matricula);
        profileData.put("beca", beca != null ? beca : "Ninguna");
        profileData.put("contactoEmergencia", contactoEmergencia);

        saveProfile(profileData);
    }

    /**
     * Guarda el perfil de profesor
     */
    private void saveTeacherProfile(String departamento, String nomina, String tipoContrato,
                                    String cuentaBancaria, boolean autorizacionDescuentos) {
        Map<String, Object> profileData = new HashMap<>();
        profileData.put("departamento", departamento);
        profileData.put("nomina", nomina);
        profileData.put("tipoContrato", tipoContrato);
        profileData.put("cuentaBancaria", cuentaBancaria);
        profileData.put("autorizacionDescuentos", autorizacionDescuentos);

        saveProfile(profileData);
    }

    /**
     * Guarda el perfil de empleado
     */
    private void saveEmployeeProfile(String departamento, String cargo, String nomina,
                                     String nivelAcceso, boolean autorizacionPagos) {
        Map<String, Object> profileData = new HashMap<>();
        profileData.put("departamento", departamento);
        profileData.put("cargo", cargo);
        profileData.put("nomina", nomina);
        profileData.put("nivelAcceso", nivelAcceso);
        profileData.put("autorizacionPagos", autorizacionPagos);

        saveProfile(profileData);
    }

    /**
     * Guarda el perfil de comercio
     */
    private void saveCommerceProfile(String tipoEstablecimiento, String rfc, String cuentaBancaria,
                                     String horario, String comision, String limiteTransacciones) {
        Map<String, Object> profileData = new HashMap<>();
        profileData.put("tipoEstablecimiento", tipoEstablecimiento);
        profileData.put("rfc", rfc);
        profileData.put("cuentaBancaria", cuentaBancaria);
        profileData.put("horario", horario);
        profileData.put("comision", comision);
        profileData.put("limiteTransacciones", limiteTransacciones);

        saveProfile(profileData);
    }

    /**
     * Ejecuta el caso de uso para guardar el perfil y maneja el resultado
     * @param profileData Mapa con los datos del perfil a guardar
     */
    private void saveProfile(Map<String, Object> profileData) {
        ProfileCompletionResult result = completeProfileUseCase.execute(currentUser, profileData);

        if (result.isSuccess()) {
            // Actualizar usuario en el repositorio
            userRepository.save(currentUser);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Perfil Guardado");
            alert.setHeaderText(null);
            alert.setContentText(result.getMessage());
            alert.showAndWait();

            // Actualizar UI
            updateUI();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(result.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * Maneja la acción de volver al dashboard principal
     */
    @FXML
    private void handleBack() {
        try {
            // Regresar al dashboard
            Stage stage = (Stage) backButton.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/payjave/views/dashboard.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.inicializarConUsuario(currentUser);

            stage.setScene(new Scene(root, 1000, 700));
            stage.setTitle("PayJave - Dashboard");

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlertaError("Error de Navegación", "No se pudo volver al dashboard: " + e.getMessage());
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
}