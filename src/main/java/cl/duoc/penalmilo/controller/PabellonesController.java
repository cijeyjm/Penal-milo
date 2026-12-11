package cl.duoc.penalmilo.controller;

import cl.duoc.penalmilo.dao.PersistenciaException;
import cl.duoc.penalmilo.model.Pabellon;
import cl.duoc.penalmilo.repository.PabellonRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.Locale;

public class PabellonesController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final PabellonRepository repository = new PabellonRepository();

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cbNivel;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnElegir;
    @FXML private Button btnCerrar;

    @FXML private TableView<Pabellon> tabla;
    @FXML private TableColumn<Pabellon, String> colCodigo;
    @FXML private TableColumn<Pabellon, String> colNombre;
    @FXML private TableColumn<Pabellon, String> colNivel;
    @FXML private TableColumn<Pabellon, Integer> colCantidad;
    @FXML private TableColumn<Pabellon, String> colCostoTotal;

    @FXML private Label lblMensaje;

    private Pabellon pabellonEnEdicion;

    private String codigoElegido;

    @FXML
    private void initialize() {
        cbNivel.setItems(FXCollections.observableArrayList(Pabellon.NIVELES));

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colNivel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNivelSeguridad()));
        colCantidad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidadReclusos()));
        colCostoTotal.setCellValueFactory(c -> new SimpleStringProperty(
                formatearCosto(c.getValue().calcularCostoMensualTotal())));
        tabla.setPlaceholder(new Label("No hay pabellones registrados."));

        // Estos botones solo se habilitan cuando hay un pabellón seleccionado en la tabla.
        btnEditar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnElegir.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());

        limpiarFormulario();
        cargarTabla();
    }

    public void setCodigoInicial(String codigo) {
        seleccionarEnTabla(codigo);
    }

    public String getCodigoElegido() {
        return codigoElegido;
    }

    @FXML
    private void onRegistrar() {
        Pabellon pabellon;
        try {
            pabellon = new Pabellon(txtCodigo.getText(), txtNombre.getText(), cbNivel.getValue());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (pabellonEnEdicion == null) {
                repository.registrar(pabellon);
                limpiarFormulario();
                cargarTabla();
                seleccionarEnTabla(pabellon.getCodigo());
                mostrarExito("Pabellón " + pabellon.getCodigo() + " registrado correctamente.");
            } else {
                repository.actualizar(pabellon);
                limpiarFormulario();
                cargarTabla();
                seleccionarEnTabla(pabellon.getCodigo());
                mostrarExito("Pabellón " + pabellon.getCodigo() + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Pabellon seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pabellón de la tabla para editar.");
            return;
        }
        limpiarFormulario();
        pabellonEnEdicion = seleccionado;
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(seleccionado.getNombre());
        cbNivel.setValue(seleccionado.getNivelSeguridad());
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando " + seleccionado.getCodigo() + ". El código no se puede modificar.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Pabellon seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pabellón de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el pabellón " + seleccionado.getCodigo() + " - " + seleccionado.getNombre() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            repository.eliminar(seleccionado.getCodigo());
            if (pabellonEnEdicion != null
                    && pabellonEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Pabellón " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onElegir() {
        Pabellon seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pabellón de la tabla para elegirlo.");
            return;
        }
        codigoElegido = seleccionado.getCodigo();
        cerrarVentana();
    }

    @FXML
    private void onCerrar() {
        cerrarVentana();
    }

    // ------------------------------------------------------------------ apoyo

    private void cerrarVentana() {
        ((Stage) btnCerrar.getScene().getWindow()).close();
    }

    private void seleccionarEnTabla(String codigo) {
        if (codigo == null) {
            return;
        }
        for (Pabellon pabellon : tabla.getItems()) {
            if (pabellon.getCodigo().equals(codigo)) {
                tabla.getSelectionModel().select(pabellon);
                tabla.scrollTo(pabellon);
                return;
            }
        }
    }

    private void limpiarFormulario() {
        pabellonEnEdicion = null;
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtNombre.clear();
        cbNivel.setValue(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(repository.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private String formatearCosto(double costo) {
        return NumberFormat.getCurrencyInstance(LOCALE_CL).format(costo);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #b00020;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1b7f3b;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarInfo(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #333333;");
        lblMensaje.setText(mensaje);
    }
}
