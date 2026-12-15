package cl.duoc.pulsofit.controller;

import cl.duoc.pulsofit.dao.PersistenciaException;
import cl.duoc.pulsofit.model.Membresia;
import cl.duoc.pulsofit.model.MembresiaBasica;
import cl.duoc.pulsofit.model.MembresiaFamiliar;
import cl.duoc.pulsofit.model.MembresiaPremium;
import cl.duoc.pulsofit.model.Socio;
import cl.duoc.pulsofit.repository.PulsoFitRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;

public class FormularioController {

    @FXML private Label lblTituloFormulario;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbSede;
    @FXML private DatePicker dpFechaInicio;
    @FXML private TextField txtDuracionMeses;
    @FXML private ComboBox<String> cbEstado;

    @FXML private CheckBox chkNuevoSocio;
    @FXML private ComboBox<Socio> cbSocioExistente;
    @FXML private VBox boxNuevoSocio;
    @FXML private TextField txtRutSocio;
    @FXML private TextField txtNombreSocio;
    @FXML private TextField txtTelefonoSocio;
    @FXML private TextField txtCorreoSocio;

    @FXML private VBox boxBasica;
    @FXML private ComboBox<String> cbHorarioAcceso;
    @FXML private TextField txtClasesGrupales;

    @FXML private VBox boxPremium;
    @FXML private TextField txtSesionesEntrenador;
    @FXML private CheckBox chkCasilleroPersonal;

    @FXML private VBox boxFamiliar;
    @FXML private TextField txtCantidadIntegrantes;
    @FXML private CheckBox chkSalaJuegos;

    @FXML private Label lblErrorFormulario;
    @FXML private Button btnGuardar;

    private PulsoFitRepository repository;
    private Membresia membresiaEnEdicion;
    private boolean guardadoExitoso = false;
    private String mensajeResultado = "";

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                MembresiaBasica.TIPO, MembresiaPremium.TIPO, MembresiaFamiliar.TIPO
        ));
        cbSede.setItems(FXCollections.observableArrayList(Membresia.SEDES_VALIDAS));
        cbEstado.setItems(FXCollections.observableArrayList(Membresia.ESTADOS_VALIDOS));
        cbHorarioAcceso.setItems(FXCollections.observableArrayList(MembresiaBasica.HORARIOS_VALIDOS));

        cbTipo.valueProperty().addListener((obs, ant, actual) -> actualizarCamposPorTipo());
        chkNuevoSocio.selectedProperty().addListener((obs, ant, esNuevo) -> actualizarModoSocio(esNuevo));

        dpFechaInicio.setValue(LocalDate.now());
        actualizarModoSocio(false);
        actualizarCamposPorTipo();
    }

    public void inicializarDatos(PulsoFitRepository repository, Membresia membresiaEditar) {
        this.repository = repository;
        this.membresiaEnEdicion = membresiaEditar;

        cargarSociosExistentes();

        if (membresiaEditar == null) {
            lblTituloFormulario.setText("Registrar Nueva Membresía");
            btnGuardar.setText("Registrar Membresía");
            cbEstado.setValue(Membresia.ESTADO_PENDIENTE);
            cbEstado.setDisable(true);
        } else {
            lblTituloFormulario.setText("Editar Membresía: " + membresiaEditar.getCodigo());
            btnGuardar.setText("Guardar Cambios");
            cargarDatosParaEdicion(membresiaEditar);
        }
    }

    private void cargarSociosExistentes() {
        try {
            cbSocioExistente.setItems(FXCollections.observableArrayList(repository.obtenerSocios()));
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los socios: " + e.getMessage());
        }
    }

    private void cargarDatosParaEdicion(Membresia m) {
        cbTipo.setValue(m.getTipo());
        cbTipo.setDisable(true);

        txtCodigo.setText(m.getCodigo());
        txtCodigo.setDisable(true);

        cbSede.setValue(m.getSede());
        dpFechaInicio.setValue(m.getFechaInicio());
        txtDuracionMeses.setText(String.valueOf(m.getDuracionMeses()));
        cbEstado.setValue(m.getEstado());
        cbEstado.setDisable(false);

        chkNuevoSocio.setSelected(false);
        cbSocioExistente.setValue(m.getSocio());

        if (m instanceof MembresiaBasica b) {
            cbHorarioAcceso.setValue(b.getHorarioAcceso());
            txtClasesGrupales.setText(String.valueOf(b.getClasesGrupales()));
        } else if (m instanceof MembresiaPremium p) {
            txtSesionesEntrenador.setText(String.valueOf(p.getSesionesEntrenador()));
            chkCasilleroPersonal.setSelected(p.isCasilleroPersonal());
        } else if (m instanceof MembresiaFamiliar f) {
            txtCantidadIntegrantes.setText(String.valueOf(f.getCantidadIntegrantes()));
            chkSalaJuegos.setSelected(f.isSalaJuegos());
        }
        actualizarCamposPorTipo();
    }

    private void actualizarModoSocio(boolean esNuevo) {
        cbSocioExistente.setDisable(esNuevo);
        boxNuevoSocio.setDisable(!esNuevo);
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esBasica = MembresiaBasica.TIPO.equals(tipo);
        boolean esPremium = MembresiaPremium.TIPO.equals(tipo);
        boolean esFamiliar = MembresiaFamiliar.TIPO.equals(tipo);

        boxBasica.setDisable(!esBasica);
        boxPremium.setDisable(!esPremium);
        boxFamiliar.setDisable(!esFamiliar);
    }

    @FXML
    private void onGuardar() {
        try {

            Socio socioAsociado = construirSocio();
            Membresia membresia = construirMembresia(socioAsociado);

            if (chkNuevoSocio.isSelected()) {
                repository.registrarSocio(socioAsociado);
            }

            if (membresiaEnEdicion == null) {
                repository.registrarMembresia(membresia);
                mensajeResultado = "Membresía " + membresia.getCodigo() + " (" + membresia.getTipo() + ") registrada correctamente.";
            } else {
                repository.actualizarMembresia(membresia);
                mensajeResultado = "Membresía " + membresia.getCodigo() + " actualizada correctamente.";
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private Socio construirSocio() {
        if (chkNuevoSocio.isSelected()) {
            return new Socio(
                    txtRutSocio.getText(),
                    txtNombreSocio.getText(),
                    txtTelefonoSocio.getText(),
                    txtCorreoSocio.getText()
            );
        } else {
            Socio seleccionado = cbSocioExistente.getValue();
            if (seleccionado == null) {
                throw new IllegalArgumentException("Debe seleccionar un socio existente o marcar 'Registrar nuevo socio'.");
            }
            return seleccionado;
        }
    }

    private Membresia construirMembresia(Socio socio) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de membresía (BASICA, PREMIUM o FAMILIAR).");
        }

        String codigo = txtCodigo.getText();
        String sede = cbSede.getValue();
        LocalDate fechaInicio = dpFechaInicio.getValue();
        int duracion = leerEntero(txtDuracionMeses.getText(), "La duración en meses debe ser un número entero entre 1 y 12.");
        String estado = cbEstado.getValue();

        return switch (tipo) {
            case MembresiaBasica.TIPO -> {
                String horario = cbHorarioAcceso.getValue();
                int clases = leerEntero(txtClasesGrupales.getText(), "Las clases grupales deben ser un número entero entre 0 y 8.");
                yield new MembresiaBasica(codigo, sede, fechaInicio, duracion, estado, socio, horario, clases);
            }
            case MembresiaPremium.TIPO -> {
                int sesiones = leerEntero(txtSesionesEntrenador.getText(), "Las sesiones con entrenador deben ser un número entero entre 1 y 8.");
                boolean casillero = chkCasilleroPersonal.isSelected();
                yield new MembresiaPremium(codigo, sede, fechaInicio, duracion, estado, socio, sesiones, casillero);
            }
            case MembresiaFamiliar.TIPO -> {
                int integrantes = leerEntero(txtCantidadIntegrantes.getText(), "La cantidad de integrantes debe ser un número entero entre 2 y 5.");
                boolean salaJuegos = chkSalaJuegos.isSelected();
                yield new MembresiaFamiliar(codigo, sede, fechaInicio, duracion, estado, socio, integrantes, salaJuegos);
            }
            default -> throw new IllegalArgumentException("Tipo de membresía no válido.");
        };
    }

    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        lblErrorFormulario.setText(mensaje);
        lblErrorFormulario.setVisible(true);
        lblErrorFormulario.setManaged(true);
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }
}
