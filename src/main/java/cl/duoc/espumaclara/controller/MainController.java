package cl.duoc.espumaclara.controller;

import cl.duoc.espumaclara.dao.PersistenciaException;
import cl.duoc.espumaclara.model.Pedido;
import cl.duoc.espumaclara.repository.LavanderiaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;
    @FXML private TableView<Pedido> tabla;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, String> colPrecio;
    @FXML private Button btnAgregar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;

    private LavanderiaRepository repository;
    private FilteredList<Pedido> filtrados;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularPrecio())));
        tabla.setPlaceholder(new Label("No hay pedidos para mostrar."));
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrar());
    }

    public void setRepository(LavanderiaRepository repository) {
        this.repository = repository;
        filtrados = new FilteredList<>(repository.getPedidos(), p -> true);
        tabla.setItems(filtrados);
        try {
            repository.cargar();
        } catch (PersistenciaException e) {
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    @FXML
    private void onAgregar() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pedido de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pedido de la tabla para eliminar.");
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el pedido " + seleccionado.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText(null);
        if (alerta.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        try {
            repository.eliminar(seleccionado);
            mostrarExito("Pedido " + seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(Pedido pedido) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/espumaclara/view/pedido-form.fxml"));
            Stage ventana = new Stage();
            ventana.setScene(new Scene(loader.load()));
            ventana.setTitle(pedido == null ? "Registrar pedido" : "Editar pedido");
            ventana.initModality(Modality.APPLICATION_MODAL);
            PedidoFormController formulario = loader.getController();
            formulario.setRepository(repository);
            if (pedido != null) {
                formulario.setPedido(pedido);
            }
            ventana.showAndWait();
            if (formulario.isGuardado()) {
                mostrarExito("Pedido guardado correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario.");
        }
    }

    private void filtrar() {
        String texto = txtBuscar.getText().trim().toUpperCase();
        filtrados.setPredicate(p -> p.getCodigo().contains(texto)
                || p.getCliente().getRut().contains(texto.replace(".", ""))
                || p.getCliente().getNombreCompleto().toUpperCase().contains(texto));
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String clase) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-error");
        lblMensaje.getStyleClass().add(clase);
        lblMensaje.setText(mensaje);
    }
}
