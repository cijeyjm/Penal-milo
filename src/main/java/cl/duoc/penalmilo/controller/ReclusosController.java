package cl.duoc.penalmilo.controller;

import cl.duoc.penalmilo.dao.PersistenciaException;
import cl.duoc.penalmilo.model.Condenado;
import cl.duoc.penalmilo.model.Pabellon;
import cl.duoc.penalmilo.model.Preventivo;
import cl.duoc.penalmilo.model.Recluso;
import cl.duoc.penalmilo.model.Reincidente;
import cl.duoc.penalmilo.repository.PabellonRepository;
import cl.duoc.penalmilo.repository.ReclusoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ReclusosController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String FILTRO_TODOS = "Todos";
    private static final String VISTA_PABELLONES = "/cl/duoc/penalmilo/view/pabellones-view.fxml";

    private final ReclusoRepository reclusoRepository = new ReclusoRepository();
    private final PabellonRepository pabellonRepository = new PabellonRepository();

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private ComboBox<String> cbDelito;
    @FXML private ComboBox<Pabellon> cbPabellon;
    @FXML private ComboBox<String> cbEstado;

    @FXML private VBox panelPreventivo;
    @FXML private TextField txtDias;
    @FXML private ComboBox<String> cbCustodia;

    @FXML private VBox panelCondenado;
    @FXML private TextField txtAnios;
    @FXML private ComboBox<String> cbConducta;

    @FXML private VBox panelReincidente;
    @FXML private TextField txtIngresos;
    @FXML private ComboBox<String> cbPeligrosidad;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnPabellones;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<Recluso> tabla;
    @FXML private TableColumn<Recluso, String> colCodigo;
    @FXML private TableColumn<Recluso, String> colTipo;
    @FXML private TableColumn<Recluso, String> colNombre;
    @FXML private TableColumn<Recluso, Integer> colEdad;
    @FXML private TableColumn<Recluso, String> colDelito;
    @FXML private TableColumn<Recluso, String> colPabellon;
    @FXML private TableColumn<Recluso, String> colEstado;
    @FXML private TableColumn<Recluso, String> colCosto;

    @FXML private Label lblMensaje;

    private Recluso reclusoEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                Preventivo.TIPO, Condenado.TIPO, Reincidente.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarPanelesPorTipo());
        cbDelito.setItems(FXCollections.observableArrayList(Recluso.DELITOS));
        cbEstado.setItems(FXCollections.observableArrayList(Recluso.ESTADOS));
        cbCustodia.setItems(FXCollections.observableArrayList(Preventivo.CUSTODIAS));
        cbConducta.setItems(FXCollections.observableArrayList(Condenado.CONDUCTAS));
        cbPeligrosidad.setItems(FXCollections.observableArrayList(Reincidente.PELIGROSIDADES));

        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                FILTRO_TODOS, Preventivo.TIPO, Condenado.TIPO, Reincidente.TIPO));
        cbFiltroTipo.setValue(FILTRO_TODOS);

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEdad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEdad()));
        colDelito.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDelito()));
        colPabellon.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoPabellon()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoMensual())));
        tabla.setPlaceholder(new Label("No hay reclusos que mostrar."));
        // Editar y Eliminar solo se habilitan cuando hay un recluso seleccionado en la tabla.
        btnEditar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());

        cargarPabellones();
        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Recluso recluso;
        try {
            recluso = crearReclusoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (reclusoEnEdicion == null) {
                reclusoRepository.registrar(recluso);
                limpiarFormulario();
                cargarTabla();
                mostrarExito("Recluso " + recluso.getCodigo() + " registrado correctamente.");
            } else {
                reclusoRepository.actualizar(recluso);
                limpiarFormulario();
                cargarTabla();
                mostrarExito("Recluso " + recluso.getCodigo() + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Recluso seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un recluso de la tabla para editar.");
            return;
        }
        limpiarFormulario();
        reclusoEnEdicion = seleccionado;

        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(seleccionado.getNombre());
        txtEdad.setText(String.valueOf(seleccionado.getEdad()));
        cbDelito.setValue(seleccionado.getDelito());
        seleccionarPabellon(seleccionado.getCodigoPabellon());
        cbEstado.setValue(seleccionado.getEstado());
        cbEstado.setDisable(false);

        if (seleccionado.getTipo().equals(Preventivo.TIPO)) {
            Preventivo preventivo = (Preventivo) seleccionado;
            txtDias.setText(String.valueOf(preventivo.getDiasAudiencia()));
            cbCustodia.setValue(preventivo.getNivelCustodia());
        } else if (seleccionado.getTipo().equals(Condenado.TIPO)) {
            Condenado condenado = (Condenado) seleccionado;
            txtAnios.setText(String.valueOf(condenado.getAniosCondena()));
            cbConducta.setValue(condenado.getConducta());
        } else {
            Reincidente reincidente = (Reincidente) seleccionado;
            txtIngresos.setText(String.valueOf(reincidente.getIngresosPrevios()));
            cbPeligrosidad.setValue(reincidente.getPeligrosidad());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombre.requestFocus();
        mostrarInfo("Editando a " + seleccionado.getCodigo()
                + ". El código y el tipo no se pueden modificar.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Recluso seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un recluso de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar a " + seleccionado.getNombre() + " (" + seleccionado.getCodigo() + ")?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            reclusoRepository.eliminar(seleccionado.getCodigo());
            if (reclusoEnEdicion != null
                    && reclusoEnEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Recluso " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onBuscar() {
        cargarTabla();
    }


    @FXML
    private void onAbrirPabellones() {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(VISTA_PABELLONES));
            Parent raiz = cargador.load();
            PabellonesController secundario = cargador.getController();

            Pabellon actual = cbPabellon.getValue();
            String codigoActual = (actual == null) ? null : actual.getCodigo();
            secundario.setCodigoInicial(codigoActual);

            Stage ventana = new Stage();
            ventana.setTitle("Penal Milo - Pabellones");
            ventana.initOwner(btnPabellones.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(new Scene(raiz, 900, 520));
            ventana.showAndWait();

            String codigoElegido = secundario.getCodigoElegido();
            cargarPabellones();
            cbPabellon.setValue(null);
            seleccionarPabellon(codigoElegido != null ? codigoElegido : codigoActual);
        } catch (IOException e) {
            mostrarError("No fue posible abrir la vista de pabellones.");
        }
    }

    // FORMULARIO

    private Recluso crearReclusoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de recluso.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        int edad = leerEntero(txtEdad, "La edad");
        String delito = cbDelito.getValue();
        if (delito == null) {
            throw new IllegalArgumentException("Selecciona el delito.");
        }
        Pabellon pabellon = cbPabellon.getValue();
        if (pabellon == null) {
            throw new IllegalArgumentException("Selecciona el pabellón.");
        }
        String codigoPabellon = pabellon.getCodigo();

        Recluso recluso;
        if (tipo.equals(Preventivo.TIPO)) {
            int dias = leerEntero(txtDias, "Los días hasta la audiencia");
            String custodia = cbCustodia.getValue();
            if (custodia == null) {
                throw new IllegalArgumentException("Selecciona el nivel de custodia.");
            }
            recluso = new Preventivo(codigo, nombre, edad, delito, codigoPabellon, dias, custodia);
        } else if (tipo.equals(Condenado.TIPO)) {
            int anios = leerEntero(txtAnios, "Los años de condena");
            String conducta = cbConducta.getValue();
            if (conducta == null) {
                throw new IllegalArgumentException("Selecciona la conducta.");
            }
            recluso = new Condenado(codigo, nombre, edad, delito, codigoPabellon, anios, conducta);
        } else {
            int ingresos = leerEntero(txtIngresos, "Los ingresos previos");
            String peligrosidad = cbPeligrosidad.getValue();
            if (peligrosidad == null) {
                throw new IllegalArgumentException("Selecciona la peligrosidad.");
            }
            recluso = new Reincidente(codigo, nombre, edad, delito, codigoPabellon, ingresos, peligrosidad);
        }

        if (reclusoEnEdicion != null) {
            recluso.setEstado(cbEstado.getValue());
        }
        return recluso;
    }

    private int leerEntero(TextField campo, String nombreCampo) {
        String texto = campo.getText();
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(nombreCampo + " no puede estar vacío.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombreCampo + " debe ser un número entero.");
        }
    }

    private void limpiarFormulario() {
        reclusoEnEdicion = null;
        cbTipo.setValue(null);
        cbTipo.setDisable(false);
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtNombre.clear();
        txtEdad.clear();
        cbDelito.setValue(null);
        cbPabellon.setValue(null);
        cbEstado.setValue(Recluso.ESTADOS.get(0));
        cbEstado.setDisable(true);
        txtDias.clear();
        cbCustodia.setValue(null);
        txtAnios.clear();
        cbConducta.setValue(null);
        txtIngresos.clear();
        cbPeligrosidad.setValue(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarPanelesPorTipo();
    }

    private void actualizarPanelesPorTipo() {
        String tipo = cbTipo.getValue();
        mostrarPanel(panelPreventivo, Preventivo.TIPO.equals(tipo));
        mostrarPanel(panelCondenado, Condenado.TIPO.equals(tipo));
        mostrarPanel(panelReincidente, Reincidente.TIPO.equals(tipo));
    }

    private void mostrarPanel(VBox panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    private void seleccionarPabellon(String codigoPabellon) {
        if (codigoPabellon == null) {
            return;
        }
        for (Pabellon pabellon : cbPabellon.getItems()) {
            if (pabellon.getCodigo().equals(codigoPabellon)) {
                cbPabellon.setValue(pabellon);
                return;
            }
        }
    }


    private void cargarPabellones() {
        try {
            cbPabellon.setItems(FXCollections.observableArrayList(pabellonRepository.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            List<Recluso> reclusos = reclusoRepository.buscar(txtBuscar.getText(), cbFiltroTipo.getValue());
            tabla.setItems(FXCollections.observableArrayList(reclusos));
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
