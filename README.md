# Infinity Gym — Sistema de Gestión de Gimnasio (POO)

Proyecto desarrollado para la clase de **Programación Orientada a Objetos** bajo el patrón arquitectónico **MVC**.

## Tecnologías
- **Lenguaje:** Java JDK 25
- **Interfaz Gráfica:** JavaFX 25 (FXML + Material Design Dark CSS + Iconografía vectorial Material)
- **Base de Datos:** MySQL (puerto `3306`, esquema `proyecto_gimnasio_bd`)
- **Acceso Seguro a Datos:** 100% Procedimientos Almacenados vía `CallableStatement`
- **Eliminado Lógico:** Columna `estado` (`1` = Activo, `0` = Inactivo) con soporte de visualización y reactivación en todas las vistas
- **IDE:** Apache NetBeans 31 (Proyecto Maven listo con `nbactions.xml`)

## Puesta en Marcha

### 1. Base de Datos MySQL
Ejecuta en MySQL Workbench (sobre tu esquema `proyecto_gimnasio_bd`):
1. `sql/01_procedimientos_almacenados.sql` — Crea todos los procedimientos almacenados (CRUD, eliminado lógico, reactivación, autenticación, dashboard KPIs/gráficos y bitácora) y garantiza la columna `estado` en los catálogos `sexo`, `rol` e `historial_medico`.
2. `sql/02_datos_prueba.sql` *(opcional, idempotente)* — Inserta catálogos base, datos de muestra para los gráficos del Dashboard y el usuario administrador inicial:
   - **Usuario:** `admin`
   - **Contraseña:** `admin123`

### 2. Configurar Credenciales de MySQL
Copia `src/main/resources/config/db.properties.example` como `src/main/resources/config/db.properties` y edita `db.user` y `db.password` con tus credenciales locales de MySQL (ese archivo está en `.gitignore` para no subir contraseñas al repositorio), o ajústalo directamente desde la pantalla de inicio de sesión mediante el botón **"Configurar BD"**.

### 3. Abrir y Ejecutar en Apache NetBeans 31
1. Abre Apache NetBeans 31 → **File → Open Project...** → selecciona la carpeta `InfinityGymPOO`.
2. Verifica en **Properties → Build → Compile** que **Java Platform** sea **JDK 25**.
3. Presiona **Run Project (F6)**. El archivo `nbactions.xml` invoca automáticamente `javafx:run`.

### Ejecución por Terminal (opcional)
```bash
JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64 /snap/netbeans/current/netbeans/java/maven/bin/mvn clean javafx:run
```

## Estructura MVC
- `com.infinitygym.model`: Entidades POO (`EntidadBase`, `Persona` → `Socio` / `Empleado`, `CatalogoItem`, `TipoMembresia`, `PlanMembresia`, `PagoMembresia`, `Acceso`, `Producto`, `Venta`, `ClaseGimnasio`, `HorarioClase`, `InscripcionClase`, `BitacoraAuditoria`, `DashboardResumen`).
- `com.infinitygym.dao`: Acceso a datos exclusivamente por `CallableStatement` (`AuthDAO`, `BitacoraDAO`, `DashboardDAO`, `CatalogoDAO`, `SocioDAO`, `MembresiaDAO`, `AccesoDAO`, `ProductoVentaDAO`, `PersonalDAO`, `ClaseHorarioDAO`).
- `com.infinitygym.controller`: Controladores JavaFX por vista (`LoginController`, `MainLayoutController`, `DashboardController`, `SociosController`, `MembresiasController`, `AccesoController`, `PagosCajaController`, `ClasesHorariosController`, `PersonalController`, `BitacoraController`, `CatalogoSimpleController`, `TipoMembresiaController`, `CatalogoClaseController`, `ProductosController`).
- `src/main/resources/fxml/` y `src/main/resources/css/material-dark.css`: Vistas FXML y tema Material Design oscuro inspirado en Infinity Gym.
