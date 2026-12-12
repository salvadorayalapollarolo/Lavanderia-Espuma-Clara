package cl.duoc.espumaclara.controller;

import cl.duoc.espumaclara.dao.PersistenciaException;
import cl.duoc.espumaclara.model.Cliente;
import cl.duoc.espumaclara.model.CuidadoEspecial;
import cl.duoc.espumaclara.model.Pedido;
import cl.duoc.espumaclara.model.PrendaDelicada;
import cl.duoc.espumaclara.model.RopaDeCama;
import cl.duoc.espumaclara.model.RopaPorKilo;
import cl.duoc.espumaclara.repository.LavanderiaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;

import java.time.LocalDate;

public class PedidoFormController {

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cbModalidad;
    @FXML private ComboBox<String> cbEstado;
    @FXML private TextArea txtObservaciones;
    @FXML private ToggleGroup grupoCliente;
    @FXML private RadioButton rbExistente;
    @FXML private RadioButton rbNuevo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtKilos;
    @FXML private CheckBox chkPlanchado;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cbTela;
    @FXML private TextField txtPiezas;
    @FXML private ComboBox<String> cbTamano;
    @FXML private Label lblInstrucciones;
    @FXML private Label lblMensaje;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private LavanderiaRepository repository;
    private Pedido pedidoEnEdicion;
    private boolean guardado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(RopaPorKilo.TIPO, PrendaDelicada.TIPO, RopaDeCama.TIPO));
        cbModalidad.setItems(FXCollections.observableArrayList(Pedido.MODALIDADES));
        cbEstado.setItems(FXCollections.observableArrayList(Pedido.ESTADOS));
        cbTela.setItems(FXCollections.observableArrayList(PrendaDelicada.TELAS));
        cbTamano.setItems(FXCollections.observableArrayList(RopaDeCama.TAMANOS));
        cbModalidad.setValue(Pedido.MODALIDADES[0]);
        cbEstado.setValue(Pedido.ESTADOS[0]);
        cbEstado.setDisable(true);
        dpFecha.setValue(LocalDate.now());
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        grupoCliente.selectedToggleProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());
        actualizarCamposPorTipo();
        actualizarCamposCliente();
    }

    public void setRepository(LavanderiaRepository repository) {
        this.repository = repository;
        cbCliente.setItems(repository.getClientes());
    }

    public void setPedido(Pedido pedido) {
        pedidoEnEdicion = pedido;
        cbTipo.setValue(pedido.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(pedido.getCodigo());
        txtCodigo.setDisable(true);
        dpFecha.setValue(pedido.getFechaRecepcion());
        cbModalidad.setValue(pedido.getModalidad());
        cbEstado.setValue(pedido.getEstado());
        cbEstado.setDisable(false);
        txtObservaciones.setText(pedido.getObservaciones());
        for (Cliente cliente : repository.getClientes()) {
            if (cliente.getId() == pedido.getCliente().getId()) {
                cbCliente.setValue(cliente);
            }
        }
        if (pedido instanceof RopaPorKilo kilo) {
            txtKilos.setText(String.valueOf(kilo.getKilos()));
            chkPlanchado.setSelected(kilo.isPlanchado());
        } else if (pedido instanceof PrendaDelicada delicada) {
            txtCantidad.setText(String.valueOf(delicada.getCantidad()));
            cbTela.setValue(delicada.getTela());
        } else if (pedido instanceof RopaDeCama cama) {
            txtPiezas.setText(String.valueOf(cama.getPiezas()));
            cbTamano.setValue(cama.getTamano());
        }
        if (pedido instanceof CuidadoEspecial especial) {
            lblInstrucciones.setText("Lavado: " + especial.instruccionesLavado());
        }
        btnGuardar.setText("Guardar cambios");
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onGuardar() {
        try {
            Pedido pedido = crearPedidoDesdeFormulario();
            if (pedidoEnEdicion == null) {
                repository.registrar(pedido);
            } else {
                pedido.setId(pedidoEnEdicion.getId());
                pedido.setEstado(cbEstado.getValue());
                repository.actualizar(pedido);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblMensaje.getStyleClass().add("mensaje-error");
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Pedido crearPedidoDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de pedido.");
        }
        String codigo = txtCodigo.getText();
        LocalDate fecha = dpFecha.getValue();
        String observaciones = txtObservaciones.getText();
        String modalidad = cbModalidad.getValue();
        Cliente cliente = obtenerCliente();

        if (RopaPorKilo.TIPO.equals(tipo)) {
            double kilos = leerDecimal(txtKilos.getText(), "Los kilos deben ser un número.");
            return new RopaPorKilo(codigo, fecha, observaciones, modalidad, cliente, kilos,
                    chkPlanchado.isSelected());
        }
        if (PrendaDelicada.TIPO.equals(tipo)) {
            int cantidad = leerEntero(txtCantidad.getText(), "La cantidad de prendas debe ser un número entero.");
            return new PrendaDelicada(codigo, fecha, observaciones, modalidad, cliente, cantidad,
                    cbTela.getValue());
        }
        int piezas = leerEntero(txtPiezas.getText(), "La cantidad de piezas debe ser un número entero.");
        return new RopaDeCama(codigo, fecha, observaciones, modalidad, cliente, piezas, cbTamano.getValue());
    }

    private Cliente obtenerCliente() {
        if (rbExistente.isSelected()) {
            return cbCliente.getValue();
        }
        return new Cliente(txtRut.getText(), txtNombre.getText(), txtDireccion.getText());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esKilo = RopaPorKilo.TIPO.equals(cbTipo.getValue());
        boolean esDelicada = PrendaDelicada.TIPO.equals(cbTipo.getValue());
        boolean esCama = RopaDeCama.TIPO.equals(cbTipo.getValue());
        txtKilos.setDisable(!esKilo);
        chkPlanchado.setDisable(!esKilo);
        txtCantidad.setDisable(!esDelicada);
        cbTela.setDisable(!esDelicada);
        txtPiezas.setDisable(!esCama);
        cbTamano.setDisable(!esCama);
    }

    private void actualizarCamposCliente() {
        boolean existente = rbExistente.isSelected();
        cbCliente.setDisable(!existente);
        txtRut.setDisable(existente);
        txtNombre.setDisable(existente);
        txtDireccion.setDisable(existente);
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}
