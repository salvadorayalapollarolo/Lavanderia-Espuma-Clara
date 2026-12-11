package cl.duoc.espumaclara.dao;

import cl.duoc.espumaclara.model.Cliente;
import cl.duoc.espumaclara.model.Pedido;

import java.util.List;

public interface PedidoDAO {

    List<Pedido> obtenerTodos() throws PersistenciaException;

    void insertar(Pedido pedido) throws PersistenciaException;

    void actualizar(Pedido pedido) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    List<Cliente> obtenerClientes() throws PersistenciaException;

    void insertarCliente(Cliente cliente) throws PersistenciaException;
}
