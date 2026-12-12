package cl.duoc.espumaclara.repository;

import cl.duoc.espumaclara.dao.PedidoDAO;
import cl.duoc.espumaclara.dao.PersistenciaException;
import cl.duoc.espumaclara.model.Cliente;
import cl.duoc.espumaclara.model.Pedido;
import cl.duoc.espumaclara.model.PrendaDelicada;
import cl.duoc.espumaclara.model.RopaDeCama;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class LavanderiaRepository {

    private final PedidoDAO dao;
    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    public LavanderiaRepository(PedidoDAO dao) {
        this.dao = dao;
    }

    public ObservableList<Pedido> getPedidos() {
        return pedidos;
    }

    public ObservableList<Cliente> getClientes() {
        return clientes;
    }

    public void cargar() throws PersistenciaException {
        clientes.setAll(dao.obtenerClientes());
        pedidos.setAll(dao.obtenerTodos());
    }

    public void registrar(Pedido pedido) throws PersistenciaException {
        for (Pedido p : pedidos) {
            if (p.getCodigo().equals(pedido.getCodigo())) {
                throw new IllegalArgumentException("Ya existe un pedido con el código " + pedido.getCodigo() + ".");
            }
        }
        int capacidad = capacidadDe(pedido.getTipo());
        if (contarActivos(pedido.getTipo()) >= capacidad) {
            throw new IllegalArgumentException("No se puede registrar: ya hay " + capacidad + " pedidos de "
                    + pedido.getTipo() + " sin entregar (máximo " + capacidad + ").");
        }
        guardarClienteSiEsNuevo(pedido.getCliente());
        dao.insertar(pedido);
        cargar();
    }

    public void actualizar(Pedido pedido) throws PersistenciaException {
        guardarClienteSiEsNuevo(pedido.getCliente());
        dao.actualizar(pedido);
        cargar();
    }

    public void eliminar(Pedido pedido) throws PersistenciaException {
        dao.eliminar(pedido.getId());
        cargar();
    }

    public int contarActivos(String tipo) {
        int cantidad = 0;
        for (Pedido p : pedidos) {
            if (p.getTipo().equals(tipo) && !p.isEntregado()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private int capacidadDe(String tipo) {
        if (PrendaDelicada.TIPO.equals(tipo)) {
            return 10;
        }
        if (RopaDeCama.TIPO.equals(tipo)) {
            return 15;
        }
        return 30;
    }

    private void guardarClienteSiEsNuevo(Cliente cliente) throws PersistenciaException {
        if (cliente.getId() == 0) {
            dao.insertarCliente(cliente);
        }
    }
}
