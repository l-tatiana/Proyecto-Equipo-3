# Infinity Gym — Sistema de Gestión de Gimnasio (POO)

Proyecto desarrollado para la clase de **Programación Orientada a Objetos** bajo el patrón arquitectónico **MVC**.

## Tecnologías
- **Lenguaje:** Java JDK 25+
- **Interfaz Gráfica:** JavaFX 25 (FXML + Material Design Dark CSS + Iconografía vectorial Material)
- **Base de Datos:** MySQL (puerto `3306`, esquema `proyecto_gimnasio_bd`)
- **Reportes:** OpenPDF `2.0.3`
- **Acceso Seguro a Datos:** 100% Procedimientos Almacenados vía `CallableStatement`
- **Eliminado Lógico:** Columna `estado` (`1` = Activo, `0` = Inactivo) con soporte de visualización y reactivación en todas las vistas
- **IDE:** Apache NetBeans 31 (Proyecto Maven listo con `nbactions.xml`)

## Puesta en Marcha

### 1. Base de Datos MySQL
**Opción recomendada (1 solo paso):** importa el dump final completo en MySQL Workbench (**File → Run SQL Script...**) o desde terminal:
- `sql/proyecto_gimnasio_bd_final_completo.sql` — Crea el esquema completo `proyecto_gimnasio_bd` (23 tablas), todos los datos actuales y los 102 procedimientos almacenados (sin cláusulas `DEFINER`, 100% portable en MySQL 8.0+).

**Credenciales de prueba incluidas en el dump final:**
| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Recepcionista | `Recepcion` | `admin123` |
| Vendedor | `vendedor` | `admin123` |
| Entrenador | `entrenador` | `admin123` |

*(Alternativa paso a paso sobre esquema vacío: ejecutar `sql/01_procedimientos_almacenados.sql`, `sql/02_datos_prueba.sql` y `sql/03_foto_perfil.sql`.)*

### 2. Configurar Credenciales de MySQL
Copia `src/main/resources/config/db.properties.example` como `src/main/resources/config/db.properties` y edita `db.user` y `db.password` con tus credenciales locales de MySQL (ese archivo está en `.gitignore` para no subir contraseñas al repositorio), o ajústalo directamente desde la pantalla de inicio de sesión mediante el botón **"Configurar BD"**.

### 3. Abrir y Ejecutar en Apache NetBeans 31
1. Abre Apache NetBeans 31 → **File → Open Project...** → selecciona la carpeta `InfinityGymPOO`.
2. Verifica en **Properties → Build → Compile** que **Java Platform** sea **JDK 25+**.
3. Presiona **Run Project (F6)**. El archivo `nbactions.xml` invoca `compile javafx:run`.

### Empaquetado / Ejecución por Terminal
```bash
mvn clean package -Dmaven.test.skip=true
mvn compile javafx:run
```

## Roles y Permisos (RBAC)
- **Administrador:** Acceso total a todos los módulos (Dashboard, Miembros, Membresías, Acceso, Pagos/Caja, Clases/Horarios, Personal, Catálogos, Productos/Inventario, Bitácora y Reportes PDF).
- **Recepcionista:** Dashboard, Miembros, Membresías, Control de Acceso, Pagos y Caja, Clases y Horarios, y Reportes PDF.
- **Vendedor:** Dashboard, Ventas en Tienda, Productos e Inventario, y Reportes PDF.
- **Entrenador:** Miembros (solo lectura), Clases y Horarios, y Reportes PDF.

## Validaciones de Negocio y Formularios
- **Identidad, teléfono y correo (`ValidacionUtil`):** Identidad estandarizada a 13 dígitos (`XXXX-XXXX-XXXXX`), teléfono de 8 dígitos (`XXXX-XXXX`), validación de correo electrónico y límites exactos por columna MySQL en Socios, Personal y Catálogos.
- **Edad de socios:** Bloqueo de menores de 10 años, mayores de 90 años y fechas futuras; confirmación de autorización de adulto responsable para edades entre 10 y 18 años.
- **Cuentas de personal:** Validación de usuario sin espacios y contraseña obligatoria (mínimo 4 caracteres) al crear cuentas nuevas.
- **Membresías:** Fecha de fin nunca anterior a fecha de inicio; un socio no puede tener dos membresías activas simultáneas; renovación directa con el botón **Renovar**.
- **Pagos, ventas e inventario:** Montos, precios, cantidades y períodos estrictamente mayores a 0 (dentro de `DECIMAL(10,2)`), verificación de stock disponible antes de vender, stock actual y mínimo no negativos, y descuentos nunca mayores al precio del plan.
- **Clases y horarios:** Días de la semana en texto válido, hora de fin posterior a hora de inicio, cupo positivo, prevención de inscripciones duplicadas y detección de traslapes de horario el mismo día.

## Estructura MVC
- `com.infinitygym.model`: Entidades POO (`EntidadBase`, `Persona` → `Socio` / `Empleado`, `CatalogoItem`, `TipoMembresia`, `PlanMembresia`, `PagoMembresia`, `Acceso`, `Producto`, `Venta`, `ClaseGimnasio`, `HorarioClase`, `InscripcionClase`, `BitacoraAuditoria`, `DashboardResumen`).
- `com.infinitygym.dao`: Acceso a datos exclusivamente por `CallableStatement` (`AuthDAO`, `BitacoraDAO`, `DashboardDAO`, `CatalogoDAO`, `SocioDAO`, `MembresiaDAO`, `AccesoDAO`, `ProductoVentaDAO`, `PersonalDAO`, `ClaseHorarioDAO`, `PersonaFotoDAO`).
- `com.infinitygym.controller`: Controladores JavaFX por vista (`LoginController`, `MainLayoutController`, `DashboardController`, `SociosController`, `MembresiasController`, `AccesoController`, `PagosCajaController`, `ClasesHorariosController`, `PersonalController`, `BitacoraController`, `CatalogoSimpleController`, `TipoMembresiaController`, `CatalogoClaseController`, `ProductosController`, `ReportesController`).
- `com.infinitygym.util`: Utilidades (`ConexionBD`, `PasswordUtil`, `PermisosRol`, `ValidacionUtil`, `FotoPerfilService`, `ReportePDFService`, `AlertUtil`, `MaterialIcons`, `SessionManager`).
- `src/main/resources/fxml/` y `src/main/resources/css/material-dark.css`: Vistas FXML y tema Material Design oscuro de Infinity Gym.
