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
Ejecuta en MySQL Workbench (sobre tu esquema `proyecto_gimnasio_bd`):
1. `sql/01_procedimientos_almacenados.sql` — Crea todos los procedimientos almacenados (CRUD, eliminado lógico, reactivación, autenticación, validaciones de negocio, dashboard KPIs/gráficos y bitácora) y garantiza la columna `estado` en los catálogos `sexo`, `rol` e `historial_medico`.
2. `sql/02_datos_prueba.sql` *(opcional, idempotente)* — Inserta catálogos base (`Administrador`, `Recepcionista`, `Entrenador`, `Vendedor`), datos de muestra para el Dashboard y el usuario administrador inicial:
   - **Usuario:** `admin`
   - **Contraseña:** `admin123`
3. `sql/03_foto_perfil.sql` — Agrega la columna `persona_foto` en `persona` y los procedimientos para gestión de fotografías de perfil.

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

## Validaciones de Negocio
- **Número de identidad:** Estandarizado a 13 dígitos con formato `XXXX-XXXX-XXXXX` en Socios y Personal (`ValidacionUtil`).
- **Edad de socios:** Bloqueo de menores de 10 años, mayores de 90 años y fechas futuras; confirmación de autorización de adulto responsable para edades entre 10 y 18 años.
- **Membresías:** Un socio no puede tener dos membresías activas simultáneas; las membresías próximas a vencer o vencidas se extienden con el botón **Renovar**.
- **Clases y horarios:** Un socio no puede estar inscrito en dos clases con horarios que se traslapen.

## Estructura MVC
- `com.infinitygym.model`: Entidades POO (`EntidadBase`, `Persona` → `Socio` / `Empleado`, `CatalogoItem`, `TipoMembresia`, `PlanMembresia`, `PagoMembresia`, `Acceso`, `Producto`, `Venta`, `ClaseGimnasio`, `HorarioClase`, `InscripcionClase`, `BitacoraAuditoria`, `DashboardResumen`).
- `com.infinitygym.dao`: Acceso a datos exclusivamente por `CallableStatement` (`AuthDAO`, `BitacoraDAO`, `DashboardDAO`, `CatalogoDAO`, `SocioDAO`, `MembresiaDAO`, `AccesoDAO`, `ProductoVentaDAO`, `PersonalDAO`, `ClaseHorarioDAO`, `PersonaFotoDAO`).
- `com.infinitygym.controller`: Controladores JavaFX por vista (`LoginController`, `MainLayoutController`, `DashboardController`, `SociosController`, `MembresiasController`, `AccesoController`, `PagosCajaController`, `ClasesHorariosController`, `PersonalController`, `BitacoraController`, `CatalogoSimpleController`, `TipoMembresiaController`, `CatalogoClaseController`, `ProductosController`, `ReportesController`).
- `com.infinitygym.util`: Utilidades (`ConexionBD`, `PasswordUtil`, `PermisosRol`, `ValidacionUtil`, `FotoPerfilService`, `ReportePDFService`, `AlertUtil`, `MaterialIcons`, `SessionManager`).
- `src/main/resources/fxml/` y `src/main/resources/css/material-dark.css`: Vistas FXML y tema Material Design oscuro de Infinity Gym.
