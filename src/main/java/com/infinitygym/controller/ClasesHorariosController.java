package com.infinitygym.controller;

import com.infinitygym.dao.CatalogoDAO;
import com.infinitygym.dao.ClaseHorarioDAO;
import com.infinitygym.dao.PersonalDAO;
import com.infinitygym.dao.SocioDAO;
import com.infinitygym.model.CatalogoItem;
import com.infinitygym.model.ClaseGimnasio;
import com.infinitygym.model.HorarioClase;
import com.infinitygym.model.InscripcionClase;
import com.infinitygym.model.Socio;
import com.infinitygym.util.AlertUtil;
import com.infinitygym.util.BuscadorComboUtil;
import com.infinitygym.util.MaterialIcons;
import com.infinitygym.util.ValidacionUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class ClasesHorariosController implements Refrescable {

    @FXML private CheckBox chkHorariosInactivos, chkInscripcionesInactivas;
    @FXML private ComboBox<ClaseGimnasio> cmbClase;
    @FXML private ComboBox<CatalogoItem> cmbEntrenador;
    @FXML private TextField txtDia, txtHoraInicio, txtHoraFin, txtCupo;
    @FXML private Button btnGuardarHorario, btnEstadoHorario, btnEstadoInscripcion;

    @FXML private TableView<HorarioClase> tblHorarios;
    @FXML private TableColumn<HorarioClase, Number> colHorId;
    @FXML private TableColumn<HorarioClase, String> colHorClase, colHorEntrenador, colHorDia, colHorHora, colHorCupo, colHorEstado;

    @FXML private ComboBox<HorarioClase> cmbHorarioInscripcion;
    @FXML private TextField txtBuscarMiembro;
    @FXML private Label lblCoincidenciasMiembro;
    @FXML private ComboBox<Socio> cmbSocioInscripcion;
    @FXML private TableView<InscripcionClase> tblInscripciones;
    @FXML private TableColumn<InscripcionClase, Number> colInsId;
    @FXML private TableColumn<InscripcionClase, String> colInsFecha, colInsSocio, colInsHorario, colInsEstado;

    private final ClaseHorarioDAO claseHorarioDAO = new ClaseHorarioDAO();
    private final CatalogoDAO catalogoDAO = new CatalogoDAO();
    private final PersonalDAO personalDAO = new PersonalDAO();
    private final SocioDAO socioDAO = new SocioDAO();
    private BuscadorComboUtil.BuscadorCombo<Socio> buscadorMiembros;
    private HorarioClase horarioSeleccionado;

    @FXML
    public void initialize() {
        buscadorMiembros = BuscadorComboUtil.paraMiembros(txtBuscarMiembro, cmbSocioInscripcion, lblCoincidenciasMiembro);
        MaterialIcons.aplicarIconoBoton(btnGuardarHorario, MaterialIcons.SAVE, 15, "#FFFFFF");
        MaterialIcons.aplicarIconoBoton(btnEstadoHorario, MaterialIcons.DELETE, 15, "#FCA5A5");
        MaterialIcons.aplicarIconoBoton(btnEstadoInscripcion, MaterialIcons.DELETE, 15, "#FCA5A5");

        colHorId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdHorarioClase()));
        colHorClase.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClaseNombre()));
        colHorClase.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                nombre -> MaterialIcons.crearIconoClase(nombre, 16)));
        colHorEntrenador.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEntrenador()));
        colHorEntrenador.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIconoRol("ENTRENADOR", 15)));
        colHorDia.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDiaSemana()));
        colHorDia.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.CALENDAR, 14, "#F5B041")));
        colHorHora.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getHoraInicio() + " - " + c.getValue().getHoraFin()));
        colHorHora.setCellFactory(col -> MaterialIcons.crearCeldaTextoConIcono(
                t -> MaterialIcons.crearIcono(MaterialIcons.CLOCK, 14, "#38BDF8")));
        colHorCupo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCupoResumen()));
        colHorEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colHorEstado.setCellFactory(col -> CatalogoSimpleController.crearCeldaEstado());

        tblHorarios.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            horarioSeleccionado = n;
            if (n != null) {
                cmbClase.getItems().stream().filter(cl -> cl.getIdClase() == n.getIdClase()).findFirst().ifPresent(cmbClase::setValue);
                cmbEntrenador.getItems().stream().filter(en -> en.getId() == n.getIdEntrenador()).findFirst().ifPresent(cmbEntrenador::setValue);
                txtDia.setText(n.getDiaSemana());
                txtHoraInicio.setText(n.getHoraInicio().toString());
                txtHoraFin.setText(n.getHoraFin().toString());
                txtCupo.setText(String.valueOf(n.getCupoMaximo()));
                btnGuardarHorario.setText("Actualizar Horario");
                btnEstadoHorario.getStyleClass().removeAll("btn-danger", "btn-success");
                btnEstadoHorario.setText(n.isActivo() ? "Eliminar (Lógico)" : "Reactivar");
                btnEstadoHorario.getStyleClass().add(n.isActivo() ? "btn-danger" : "btn-success");
            }
        });

        colInsId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdInscripcionClase()));
        colInsFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaInscripcion() != null ? c.getValue().getFechaInscripcion().toString() : "—"));
        colInsSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreSocio()));
        colInsHorario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHorarioDesc()));
        colInsEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));
        colInsEstado.setCellFactory(col -> CatalogoSimpleController.crearCeldaEstado());

        tblInscripciones.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                btnEstadoInscripcion.getStyleClass().removeAll("btn-danger", "btn-success");
                btnEstadoInscripcion.setText(n.isActivo() ? "Cancelar (Lógico)" : "Reactivar");
                btnEstadoInscripcion.getStyleClass().add(n.isActivo() ? "btn-danger" : "btn-success");
            }
        });

        cargarCombos();
        cargarHorarios();
        cargarInscripciones();
    }

    @Override
    public void refrescarVista() {
        cargarCombos();
        cargarHorarios();
        cargarInscripciones();
    }

    private void cargarCombos() {
        try {
            cmbClase.setItems(FXCollections.observableArrayList(catalogoDAO.listarClases(false)));
            cmbEntrenador.setItems(FXCollections.observableArrayList(personalDAO.listarEntrenadoresActivos()));
            buscadorMiembros.actualizarDatos(socioDAO.listar("", false));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", "No se pudieron cargar listas: " + e.getMessage());
        }
    }

    @FXML
    public void cargarHorarios() {
        try {
            var lista = claseHorarioDAO.listarHorarios(chkHorariosInactivos.isSelected());
            tblHorarios.setItems(FXCollections.observableArrayList(lista));
            cmbHorarioInscripcion.setItems(FXCollections.observableArrayList(
                    claseHorarioDAO.listarHorarios(false)));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleGuardarHorario() {
        if (cmbClase.getValue() == null || cmbEntrenador.getValue() == null
                || txtDia.getText().isBlank() || txtHoraInicio.getText().isBlank()
                || txtHoraFin.getText().isBlank() || txtCupo.getText().isBlank()) {
            AlertUtil.mostrarAdvertencia("Validación", "Selecciona clase, entrenador e ingresa día, horario y cupo.");
            return;
        }
        String dia = txtDia.getText().trim();
        if (!ValidacionUtil.contieneLetras(dia) || ValidacionUtil.excedeLongitud(dia, 45)) {
            AlertUtil.mostrarAdvertencia("Día inválido",
                    "Ingresa el nombre del día en texto (ejemplo: Lunes, Miércoles, Viernes; máximo 45 caracteres).");
            return;
        }
        try {
            LocalTime horaInicio = LocalTime.parse(txtHoraInicio.getText().trim());
            LocalTime horaFin = LocalTime.parse(txtHoraFin.getText().trim());
            if (!horaFin.isAfter(horaInicio)) {
                AlertUtil.mostrarAdvertencia("Horario inválido",
                        "La hora de fin (" + horaFin + ") debe ser posterior a la hora de inicio (" + horaInicio + ").");
                return;
            }
            int cupo = Integer.parseInt(txtCupo.getText().trim());
            if (cupo <= 0) {
                AlertUtil.mostrarAdvertencia("Cupo inválido", "El cupo máximo debe ser mayor a 0.");
                return;
            }
            HorarioClase hc = horarioSeleccionado != null ? horarioSeleccionado : new HorarioClase();
            hc.setIdClase(cmbClase.getValue().getIdClase());
            hc.setIdEntrenador(cmbEntrenador.getValue().getId());
            hc.setDiaSemana(dia);
            hc.setHoraInicio(horaInicio);
            hc.setHoraFin(horaFin);
            hc.setCupoMaximo(cupo);

            if (horarioSeleccionado == null) {
                claseHorarioDAO.insertarHorario(hc);
                AlertUtil.mostrarExito("Guardado", "Horario de clase creado.");
            } else {
                claseHorarioDAO.actualizarHorario(hc);
                AlertUtil.mostrarExito("Actualizado", "Horario de clase actualizado.");
            }
            handleLimpiarHorario();
            cargarHorarios();
        } catch (DateTimeParseException e) {
            AlertUtil.mostrarAdvertencia("Formato de hora", "Usa formato 24h HH:mm (ejemplo: 07:00 y 08:00).");
        } catch (NumberFormatException e) {
            AlertUtil.mostrarAdvertencia("Cupo inválido", "Ingresa un número entero positivo para el cupo.");
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error de BD", e.getMessage());
        }
    }

    @FXML
    private void handleEstadoHorario() {
        if (horarioSeleccionado == null) {
            AlertUtil.mostrarAdvertencia("Selección", "Selecciona un horario.");
            return;
        }
        boolean activar = !horarioSeleccionado.isActivo();
        if (!AlertUtil.confirmar("Confirmar", (activar ? "¿Reactivar " : "¿Eliminar lógicamente ") + "horario #" + horarioSeleccionado.getIdHorarioClase() + "?")) {
            return;
        }
        try {
            claseHorarioDAO.cambiarEstadoHorario(horarioSeleccionado.getIdHorarioClase(), activar);
            handleLimpiarHorario();
            cargarHorarios();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleLimpiarHorario() {
        horarioSeleccionado = null;
        cmbClase.setValue(null);
        cmbEntrenador.setValue(null);
        txtDia.clear();
        txtHoraInicio.clear();
        txtHoraFin.clear();
        txtCupo.clear();
        tblHorarios.getSelectionModel().clearSelection();
        btnGuardarHorario.setText("Guardar Horario");
    }

    @FXML
    public void cargarInscripciones() {
        try {
            tblInscripciones.setItems(FXCollections.observableArrayList(
                    claseHorarioDAO.listarInscripciones(chkInscripcionesInactivas.isSelected())));
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleInscribir() {
        if (cmbHorarioInscripcion.getValue() == null || cmbSocioInscripcion.getValue() == null) {
            AlertUtil.mostrarAdvertencia("Validación", "Selecciona horario y socio.");
            return;
        }
        try {
            HorarioClase nuevo = cmbHorarioInscripcion.getValue();
            int idSocio = cmbSocioInscripcion.getValue().getIdSocio();
            var horariosActivos = claseHorarioDAO.listarHorarios(false);

            for (InscripcionClase ic : claseHorarioDAO.listarInscripciones(false)) {
                if (ic.getIdSocio() != idSocio) {
                    continue;
                }
                if (ic.getIdHorarioClase() == nuevo.getIdHorarioClase()) {
                    AlertUtil.mostrarAdvertencia("Inscripción duplicada",
                            "El socio " + cmbSocioInscripcion.getValue().getNombreCompleto()
                                    + " ya está inscrito en este horario de clase.");
                    return;
                }
                HorarioClase existente = horariosActivos.stream()
                        .filter(h -> h.getIdHorarioClase() == ic.getIdHorarioClase())
                        .findFirst()
                        .orElse(null);
                if (existente != null
                        && existente.getDiaSemana() != null
                        && nuevo.getDiaSemana() != null
                        && existente.getDiaSemana().trim().equalsIgnoreCase(nuevo.getDiaSemana().trim())
                        && existente.getHoraInicio().isBefore(nuevo.getHoraFin())
                        && existente.getHoraFin().isAfter(nuevo.getHoraInicio())) {
                    AlertUtil.mostrarAdvertencia("Conflicto de horario",
                            "El socio " + cmbSocioInscripcion.getValue().getNombreCompleto()
                                    + " ya está inscrito en \"" + existente.getClaseNombre() + "\" ("
                                    + existente.getDiaSemana() + " " + existente.getHoraInicio() + " - " + existente.getHoraFin()
                                    + ").\n\nNo puede estar inscrito en dos clases en el mismo horario.");
                    return;
                }
            }

            claseHorarioDAO.insertarInscripcion(nuevo.getIdHorarioClase(), idSocio);
            AlertUtil.mostrarExito("Inscrito", "Miembro inscrito correctamente en la clase.");
            if (buscadorMiembros != null) {
                buscadorMiembros.limpiarFiltro();
            }
            cargarHorarios();
            cargarInscripciones();
        } catch (SQLException e) {
            AlertUtil.mostrarError("No se pudo inscribir", e.getMessage());
        }
    }

    @FXML
    private void handleEstadoInscripcion() {
        InscripcionClase sel = tblInscripciones.getSelectionModel().getSelectedItem();
        if (sel == null) {
            AlertUtil.mostrarAdvertencia("Selección", "Selecciona una inscripción.");
            return;
        }
        boolean activar = !sel.isActivo();
        if (!AlertUtil.confirmar("Confirmar", (activar ? "¿Reactivar " : "¿Cancelar lógicamente ") + "la inscripción #" + sel.getIdInscripcionClase() + "?")) {
            return;
        }
        try {
            claseHorarioDAO.cambiarEstadoInscripcion(sel.getIdInscripcionClase(), activar);
            cargarHorarios();
            cargarInscripciones();
        } catch (SQLException e) {
            AlertUtil.mostrarError("Error", e.getMessage());
        }
    }
}
