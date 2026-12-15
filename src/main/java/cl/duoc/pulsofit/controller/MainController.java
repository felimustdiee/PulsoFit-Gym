package cl.duoc.pulsofit.controller;

import cl.duoc.pulsofit.App;
import cl.duoc.pulsofit.dao.MembresiaDAOImpl;
import cl.duoc.pulsofit.dao.PersistenciaException;
import cl.duoc.pulsofit.dao.SocioDAOImpl;
import cl.duoc.pulsofit.model.ConInvitados;
import cl.duoc.pulsofit.model.Membresia;
import cl.duoc.pulsofit.repository.PulsoFitRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private final PulsoFitRepository repository = new PulsoFitRepository(
            new MembresiaDAOImpl(),
            new SocioDAOImpl()
    );

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @FXML private TextField txtBuscar;
    @FXML private TableView<Membresia> tablaMembresias;
    @FXML private TableColumn<Membresia, String> colCodigo;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, String> colSede;
    @FXML private TableColumn<Membresia, String> colSocio;
    @FXML private TableColumn<Membresia, String> colFechaInicio;
    @FXML private TableColumn<Membresia, String> colDuracion;
    @FXML private TableColumn<Membresia, String> colInvitados;
    @FXML private TableColumn<Membresia, String> colEstado;
    @FXML private TableColumn<Membresia, String> colCostoMensual;
    @FXML private Label lblMensaje;

    private final ObservableList<Membresia> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Membresia> listaFiltrada;

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarFiltroEnTiempoReal();
        cargarMembresias();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colSede.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSede()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocioDescripcion()));
        colFechaInicio.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getFechaInicio().format(FORMATO_FECHA)));
        colDuracion.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDuracionMeses() + " mes(es)"));
        colInvitados.setCellValueFactory(c -> {
            Membresia m = c.getValue();
            if (m instanceof ConInvitados conInvitados) {
                return new SimpleStringProperty(conInvitados.invitadosPorMes() + " / mes");
            }
            return new SimpleStringProperty("No aplica");
        });
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCostoMensual.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMoneda(c.getValue().calcularCostoMensual())));

        tablaMembresias.setPlaceholder(new Label("No hay membresías registradas o que coincidan con la búsqueda."));
    }

    private void configurarFiltroEnTiempoReal() {
        listaFiltrada = new FilteredList<>(listaMaestra, m -> true);

        txtBuscar.textProperty().addListener((obs, anterior, textoNuevo) -> {
            String filtro = textoNuevo == null ? "" : textoNuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(m -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = m.getCodigo().toLowerCase().contains(filtro);
                boolean coincideNombreSocio = m.getSocio().getNombreCompleto().toLowerCase().contains(filtro);
                boolean coincideRutSocio = m.getSocio().getRut().toLowerCase().contains(filtro);
                return coincideCodigo || coincideNombreSocio || coincideRutSocio;
            });
        });

        SortedList<Membresia> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tablaMembresias.comparatorProperty());
        tablaMembresias.setItems(listaOrdenada);
    }

    private void cargarMembresias() {
        try {
            listaMaestra.setAll(repository.obtenerMembresias());
        } catch (PersistenciaException e) {
            listaMaestra.clear();
            mostrarError("Error de conexión con la base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onNuevaMembresia() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarMembresia() {
        Membresia seleccionada = tablaMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una membresía de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarMembresia() {
        Membresia seleccionada = tablaMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una membresía de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la membresía " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Socio: " + seleccionada.getSocioDescripcion()
                + "\nEsta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                if (repository.eliminarMembresia(seleccionada.getCodigo())) {
                    cargarMembresias();
                    mostrarExito("Membresía " + seleccionada.getCodigo() + " eliminada correctamente.");
                } else {
                    mostrarError("No se pudo eliminar la membresía seleccionada.");
                }
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    private void onLimpiarBusqueda() {
        txtBuscar.clear();
        mostrarInfo("Filtro de búsqueda limpiado.");
    }

    private void abrirFormulario(Membresia membresiaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(App.class.getResource("view/styles.css").toExternalForm());

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, membresiaEditar);

            Stage modal = new Stage();
            modal.setTitle(membresiaEditar == null
                    ? "PulsoFit Gym — Registrar Nueva Membresía"
                    : "PulsoFit Gym — Editar Membresía " + membresiaEditar.getCodigo());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaMembresias.getScene().getWindow());
            modal.setResizable(false);
            modal.setScene(scene);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarMembresias();
                mostrarExito(controller.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana del formulario: " + e.getMessage());
        }
    }

    private String formatearMoneda(int monto) {
        return String.format(LOCALE_CL, "$%,d", monto);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.getStyleClass().setAll("mensaje-exito");
        lblMensaje.setText(mensaje);
    }

    private void mostrarInfo(String mensaje) {
        lblMensaje.getStyleClass().setAll("mensaje-info");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().setAll("mensaje-error");
        lblMensaje.setText(mensaje);
    }
}
