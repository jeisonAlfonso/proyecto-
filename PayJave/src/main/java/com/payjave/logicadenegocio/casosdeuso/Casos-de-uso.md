# **Documentación de Casos de Uso - PayJave**

## **ITEM 1: Registro inicial de usuario PUJ**

### **Historia de Usuario**
**Como** estudiante, docente, funcionario o comercio de la PUJ  
**Quiero** registrarme en PayJave usando mi correo institucional  
**Para** poder acceder a los servicios de pagos digitales de la universidad.

### **Caso de Uso – Registro de Usuario PUJ**
**Actor:** Estudiante / Docente / Funcionario / Comercio  
**Precondición:** No tener cuenta registrada en PayJave  
**Flujo principal:**

1. El usuario abre la aplicación y selecciona "Registrarse"
2. El sistema muestra el formulario de registro con campos:
    - Nombre completo
    - Correo institucional
    - Selección de rol (Estudiante, Docente, Funcionario, Comercio)
    - Contraseña
    - Confirmación de contraseña
    - Aceptación de términos y condiciones
3. El usuario ingresa sus datos:
    - Nombre: "Juan Pérez"
    - Email: "juan.perez@javeriana.edu.co"
    - Rol seleccionado: "Estudiante"
    - Contraseña: "••••••••"
4. El sistema valida:
    - Formato de email institucional (@javeriana.edu.co)
    - Fortaleza de la contraseña (mínimo 6 caracteres)
    - Coincidencia de contraseñas
    - Aceptación de términos
5. El sistema asigna rol automáticamente basado en patrones de email
6. El sistema encripta la contraseña
7. El sistema crea la cuenta con estado "verificado"
8. El sistema muestra mensaje de éxito
9. El sistema redirige automáticamente al login

**Flujos alternos:**

**A1: Correo no institucional**
- El usuario ingresa email sin dominio @javeriana.edu.co
- El sistema muestra error: "Debe usar un correo institucional"
- El usuario corrige el email

A2: Correo ya registrado
- El sistema detecta que el email ya existe
- Muestra mensaje: "El correo electrónico ya está registrado"
- Sugiere recuperar contraseña o usar otro email

A3: Contraseña débil
- El usuario ingresa contraseña con menos de 6 caracteres
- El sistema muestra: "La contraseña debe tener al menos 6 caracteres"
- El usuario corrige la contraseña

A4: Contraseñas no coinciden
- Las contraseñas en ambos campos no son idénticas
- El sistema resalta el campo de confirmación en rojo
- El usuario corrige la confirmación

A5: Términos no aceptados
- El usuario intenta registrarse sin marcar la casilla
- El sistema muestra: "Debe aceptar los términos y condiciones"
- El usuario marca la casilla y reintenta

Postcondición: Cuenta creada en estado "activo" y "verificada", pendiente de completar perfil.

## ITEM 2: Iniciar sesión en la aplicación

### Historia de Usuario
Como usuario registrado de PayJave  
Quiero iniciar sesión de forma segura con mis credenciales  
Para acceder a mi cuenta y utilizar los servicios de pago.

### Caso de Uso – Autenticación de Usuario
Actor: Usuario registrado (cualquier rol)  
Precondición: Tener cuenta activa en PayJave  
Flujo principal:

1. El usuario abre la aplicación (pantalla de login por defecto)
2. El sistema precarga email si hay sesión recordada
3. El usuario ingresa:
    - Email: "juan.perez@javeriana.edu.co"
    - Contraseña: "••••••••"
    - Opcional: Marca "Recordar sesión"
4. El sistema valida formato de email institucional
5. El sistema busca el usuario por email
6. El sistema verifica:
    - Cuenta activa
    - Cuenta verificada
    - Contraseña correcta (comparación encriptada)
7. El sistema genera token de sesión válido por 24 horas
8. El sistema actualiza último acceso del usuario
9. Si "Recordar sesión" está marcado, guarda credenciales
10. El sistema redirige según estado del perfil:
    - Perfil incompleto → Pantalla de completar perfil
    - Perfil completo → Dashboard principal

Flujos alternos:

A1: Credenciales incorrectas
- Email o contraseña no válidos
- El sistema muestra: "Credenciales incorrectas"
- Limpia campo de contraseña
- Permite reintento

A2: Cuenta no verificada
- El usuario existe pero no está verificado
- El sistema muestra: "La cuenta no está verificada"
- Sugiere contactar soporte

A3: Cuenta desactivada
- La cuenta existe pero está inactiva
- El sistema muestra: "La cuenta está desactivada"
- Sugiere contactar administración

A4: Email no registrado
- El email no existe en el sistema
- El sistema muestra: "Usuario no encontrado"
- Sugiere registrarse o verificar el email

A5: Recuperación de contraseña
- El usuario selecciona "Recuperar contraseña"
- El sistema muestra: "Se enviará un enlace de recuperación"
- (Funcionalidad pendiente de implementación)

Postcondición: Usuario autenticado, sesión activa, redirección apropiada según estado del perfil.


##  ITEM 3: Asignación de roles

### **Historia de Usuario**
**Como** sistema de PayJave  
**Quiero** asignar automáticamente roles basado en el email institucional  
**Para** garantizar que cada usuario tenga los permisos adecuados a su función en la universidad.

### **Caso de Uso – Asignación Automática de Rol**
**Actor:** Sistema (proceso automático)  
**Precondición:** Usuario proporciona email válido @javeriana.edu.co  
**Flujo principal:**

1. Durante el registro, el usuario selecciona un rol o el sistema detecta automáticamente
2. El sistema analiza el email del usuario
3. El sistema aplica reglas de asignación:
    - **Email contiene "admin" o "administrador"** → Rol: ADMIN
    - **Email contiene "comercio", "tienda", "cafeteria", "papeleria", "ventas"** → Rol: COMERCIO
    - **Email contiene "docente", "profesor", "teacher", "facultad"** → Rol: DOCENTE
    - **Email contiene "funcionario", "empleado", "staff", "administrativo"** → Rol: FUNCIONARIO
    - **Cualquier otro email @javeriana.edu.co** → Rol: ESTUDIANTE
4. El sistema valida compatibilidad entre rol seleccionado y rol automático
5. El sistema asigna el rol final al usuario
6. El rol determina:
    - Formulario de perfil a mostrar
    - Permisos en el sistema
    - Funcionalidades disponibles

**Flujos alternos:**

**A1: Conflicto rol seleccionado vs rol automático**
- Usuario selecciona "Administrador" pero email no contiene "admin"
- El sistema muestra: "El rol seleccionado no es compatible con su correo"
- Sugiere rol apropiado o contacto con administración

**A2: Rol no especificado**
- Usuario no selecciona rol en el formulario
- El sistema asigna rol automático basado en email
- Procede con el registro normalmente

**A3: Email con múltiples patrones**
- Email contiene palabras de múltiples roles
- El sistema prioriza por nivel de acceso:
  ADMIN > COMERCIO > DOCENTE > FUNCIONARIO > ESTUDIANTE

**Postcondición:** Usuario asignado a rol específico con permisos y formularios correspondientes.

## 👤 **ITEM 4: Sistema de Perfil y Datos Personales**

### **Historia de Usuario**
**Como** usuario recién registrado en PayJave  
**Quiero** completar mi información personal específica para mi rol  
**Para** poder utilizar todas las funcionalidades del sistema de pagos.

### **Caso de Uso – Completar Perfil de Usuario**
**Actor:** Usuario autenticado con perfil incompleto  
**Precondición:** Usuario registrado, perfil marcado como "incompleto"  
**Flujo principal:**

1. Después del login exitoso, el sistema detecta perfil incompleto
2. Redirección automática a pantalla de perfil
3. El sistema muestra formulario dinámico según rol:

   **ESTUDIANTE:**
    - Carrera
    - Semestre actual
    - Número de matrícula
    - Tipo de beca
    - Métodos de pago preferidos
    - Contacto de emergencia

   **DOCENTE:**
    - Departamento académico
    - Nómina interna
    - Tipo de contrato
    - Cuenta bancaria para pagos
    - Autorización descuentos por nómina

   **FUNCIONARIO:**
    - Departamento/Área
    - Cargo
    - Nómina institucional
    - Nivel de acceso al sistema
    - Autorización para aprobación de pagos

   **COMERCIO:**
    - Tipo de establecimiento
    - RFC/RIF del negocio
    - Cuenta bancaria para depósitos
    - Horario de operación
    - Comisión universitaria
    - Límite de transacciones diarias

4. El usuario completa los campos obligatorios
5. El usuario hace clic en "Guardar Perfil"
6. El sistema valida campos obligatorios según rol
7. El sistema marca perfil como "completo"
8. El sistema persiste los datos del perfil
9. El sistema muestra mensaje de éxito
10. El botón cambia a "Actualizar Perfil"

**Flujos alternos:**

**A1: Campos obligatorios faltantes**
- Usuario intenta guardar sin completar campos requeridos
- El sistema muestra: "Datos del perfil inválidos para el rol: [Rol]"
- Resalta campos faltantes
- Usuario completa y reintenta

**A2: Navegación sin guardar**
- Usuario intenta salir sin guardar cambios
- El sistema mantiene perfil como "incompleto"
- Los datos no se persisten

**A3: Actualización de perfil existente**
- Usuario con perfil completo edita información
- Cambios se guardan sobreescribiendo datos anteriores
- Estado permanece como "completo"

**Postcondición:** Perfil marcado como "completo", datos personales persistidos, usuario puede acceder a todas las funcionalidades de su rol.

## **ITEM 5: Sistema de Restricción por Rol**

### **Historia de Usuario**
**Como** usuario de PayJave  
**Quiero** conocer claramente qué funcionalidades tengo disponible según mi rol  
**Para** entender mis capacidades y limitaciones en el sistema.

### **Caso de Uso – Consulta de Permisos por Rol**
**Actor:** Usuario autenticado  
**Precondición:** Usuario tiene sesión activa  
**Flujo principal:**

1. El usuario accede a su perfil (completo o incompleto)
2. Selecciona pestaña "Permisos y Funcionalidades"
3. El sistema muestra dos columnas:

   **Funcionalidades Disponibles:**
    - Lista específica según rol del usuario
    - Con icono de verificación verde

   **Funcionalidades No Disponibles:**
    - Lista de funcionalidades restringidas
    - Con icono de prohibición rojo

4. El usuario consulta la información
5. El sistema muestra permisos en tiempo real

**Permisos por Rol:**

**ESTUDIANTE:**
✅ Pagar matrícula semestral  
✅ Pagar derechos de grado  
✅ Recargar saldo para comedor/tienda  
✅ Ver historial de pagos  
✅ Descargar comprobantes  
❌ Aprobar pagos de otros  
❌ Ver reportes financieros

**DOCENTE:**
✅ Pagar cuotas de asociación  
✅ Configurar descuentos por nómina  
✅ Pagar servicios (estacionamiento, etc.)  
✅ Ver recibos de nómina  
✅ Acceso a fondos de investigación  
❌ Administrar cuentas de estudiantes  
❌ Aprobar reembolsos

**FUNCIONARIO:**
✅ Aprobar pagos pendientes  
✅ Generar reportes de recaudación  
✅ Ver dashboard financiero  
✅ Administrar cuentas morosas  
✅ Configurar fechas límite de pago  
✅ Autorizar planes de pago  
❌ Modificar comisiones de comercios

**COMERCIO:**
✅ Ver transacciones de su establecimiento  
✅ Generar reportes de ventas diarias  
✅ Administrar menú/precios  
✅ Solicitar retiro de fondos  
✅ Ver comisiones y deducciones  
✅ Gestionar inventario de productos  
❌ Acceder a datos de otros comercios  
❌ Modificar tasas de comisión

**ADMIN:**
✅ Todas las funcionalidades del sistema

**Flujos alternos:**

**A1: Usuario sin permisos intenta acceder a funcionalidad**
- El sistema detecta acceso no autorizado
- Muestra mensaje: "No tiene permisos para esta funcionalidad"
- Registra el intento de acceso no autorizado

**Postcondición:** Usuario comprende claramente sus capacidades y limitaciones en el sistema.

## **ITEM 6: Ver listado de productos con stock disponible**

### **Historia de Usuario**
**Como** comercio registrado en PayJave  
**Quiero** ver mi inventario de productos con stock disponible  
**Para** gestionar eficientemente mi oferta de productos y servicios.

### **Caso de Uso – Gestión de Inventario para Comercios**
**Actor:** Usuario con rol COMERCIO  
**Precondición:** Comercio con perfil completo, sesión activa  
**Flujo principal:**

1. El comercio accede a su perfil
2. Selecciona pestaña "Inventario Disponible" (visible solo para comercios)
3. El sistema carga automáticamente productos demo asociados al comercio
4. El sistema muestra:
    - Resumen: "Inventario disponible: X productos"
    - Lista de productos en tarjetas ordenadas alfabéticamente
5. Cada tarjeta de producto muestra:
    - Nombre del producto
    - Descripción
    - Precio formateado
    - Stock con código de colores:
        - Verde: Stock > 10
        - Naranja: Stock 1-10
        - Rojo: Stock 0
    - Categoría del producto
6. El comercio puede:
    - Actualizar la vista ( Actualizar)
    - Ver botones de gestión (Agregar, Editar, Eliminar) - visuales
7. El sistema persiste los productos asociados al ID del comercio

**Productos Demo Pre-cargados:**
- Café Americano - $4,500 - Stock: 50 (Verde)
- Sándwich de Pollo - $12,000 - Stock: 25 (Verde)
- Agua Mineral - $2,500 - Stock: 100 (Verde)
- Té Verde - $3,800 - Stock: 30 (Verde)
- Ensalada César - $15,000 - Stock: 15 (Verde)
- Pastel de Chocolate - $8,000 - Stock: 20 (Verde)
- Jugo de Naranja - $5,000 - Stock: 40 (Verde)
- Bagel con Queso - $7,000 - Stock: 35 (Verde)

**Flujos alternos:**

**A1: Inventario vacío**
- El comercio no tiene productos registrados
- El sistema muestra: "No hay productos disponibles en stock"
- Sugiere agregar nuevos productos

**A2: Productos sin stock**
- Todos los productos tienen stock 0
- El sistema muestra mensaje de inventario vacío
- Los productos no aparecen en la lista disponible

**A3: Acceso de rol no autorizado**
- Usuario de otro rol intenta acceder al inventario
- El sistema oculta completamente la pestaña de inventario
- No muestra error, simplemente no presenta la opción

**A4: Error de carga**
- Problema al cargar los productos
- El sistema muestra: "Error al obtener inventario: [mensaje]"
- Permite reintentar con botón "Actualizar"

**Postcondición:** Comercio visualiza su inventario actualizado con productos y niveles de stock, comprende el estado de su oferta de productos.
