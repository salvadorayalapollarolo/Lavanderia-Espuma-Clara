package cl.duoc.espumaclara.dao;

import cl.duoc.espumaclara.conexion.ConexionBD;
import cl.duoc.espumaclara.model.Cliente;
import cl.duoc.espumaclara.model.Pedido;
import cl.duoc.espumaclara.model.PrendaDelicada;
import cl.duoc.espumaclara.model.RopaDeCama;
import cl.duoc.espumaclara.model.RopaPorKilo;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    private static final int TIPO_KILO = 1;
    private static final int TIPO_DELICADA = 2;
    private static final int TIPO_CAMA = 3;
    private static final String SQL_OBTENER_TODOS =
            "SELECT p.id, p.id_tipo, p.codigo, p.fecha_recepcion, p.observaciones, p.modalidad, "
                    + "p.estado, p.kilos, p.planchado, p.cantidad_prendas, p.tela, p.piezas, p.tamano, "
                    + "c.id AS id_cliente, c.rut, c.nombre_completo, c.direccion "
                    + "FROM pedido p JOIN cliente c ON c.id = p.id_cliente ORDER BY p.codigo";
    private static final String SQL_INSERTAR =
            "INSERT INTO pedido (id_tipo, id_cliente, codigo, fecha_recepcion, observaciones, "
                    + "modalidad, estado, kilos, planchado, cantidad_prendas, tela, piezas, tamano) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE pedido SET id_cliente = ?, codigo = ?, fecha_recepcion = ?, observaciones = ?, "
                    + "modalidad = ?, estado = ?, kilos = ?, planchado = ?, cantidad_prendas = ?, "
                    + "tela = ?, piezas = ?, tamano = ? WHERE id = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM pedido WHERE id = ?";
    private static final String SQL_OBTENER_CLIENTES =
            "SELECT id, rut, nombre_completo, direccion FROM cliente ORDER BY nombre_completo";
    private static final String SQL_INSERTAR_CLIENTE =
            "INSERT INTO cliente (rut, nombre_completo, direccion) VALUES (?, ?, ?)";

    private Pedido crearDesdeFila(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                rs.getString("direccion"));
        cliente.setId(rs.getInt("id_cliente"));
        int idTipo = rs.getInt("id_tipo");
        String codigo = rs.getString("codigo");
        LocalDate fecha = rs.getDate("fecha_recepcion").toLocalDate();
        String observaciones = rs.getString("observaciones");
        String modalidad = rs.getString("modalidad");
        Pedido pedido;
        if (idTipo == TIPO_KILO) {
            pedido = new RopaPorKilo(codigo, fecha, observaciones, modalidad, cliente,
                    rs.getDouble("kilos"), rs.getBoolean("planchado"));
        } else if (idTipo == TIPO_DELICADA) {
            pedido = new PrendaDelicada(codigo, fecha, observaciones, modalidad, cliente,
                    rs.getInt("cantidad_prendas"), rs.getString("tela"));
        } else if (idTipo == TIPO_CAMA) {
            pedido = new RopaDeCama(codigo, fecha, observaciones, modalidad, cliente,
                    rs.getInt("piezas"), rs.getString("tamano"));
        } else {
            throw new SQLException("Tipo de pedido desconocido: " + idTipo);
        }
        pedido.setEstado(rs.getString("estado"));
        pedido.setId(rs.getInt("id"));
        return pedido;
    }

    private void asignarDatos(PreparedStatement ps, Pedido p, int inicio) throws SQLException {
        ps.setInt(inicio, p.getCliente().getId());
        ps.setString(inicio + 1, p.getCodigo());
        ps.setDate(inicio + 2, Date.valueOf(p.getFechaRecepcion()));
        ps.setString(inicio + 3, p.getObservaciones());
        ps.setString(inicio + 4, p.getModalidad());
        ps.setString(inicio + 5, p.getEstado());
        ps.setNull(inicio + 6, Types.DECIMAL);
        ps.setNull(inicio + 7, Types.BOOLEAN);
        ps.setNull(inicio + 8, Types.INTEGER);
        ps.setNull(inicio + 9, Types.VARCHAR);
        ps.setNull(inicio + 10, Types.INTEGER);
        ps.setNull(inicio + 11, Types.VARCHAR);
        if (p instanceof RopaPorKilo kilo) {
            ps.setDouble(inicio + 6, kilo.getKilos());
            ps.setBoolean(inicio + 7, kilo.isPlanchado());
        } else if (p instanceof PrendaDelicada delicada) {
            ps.setInt(inicio + 8, delicada.getCantidad());
            ps.setString(inicio + 9, delicada.getTela());
        } else if (p instanceof RopaDeCama cama) {
            ps.setInt(inicio + 10, cama.getPiezas());
            ps.setString(inicio + 11, cama.getTamano());
        }
    }

    private int idTipoDe(Pedido pedido) {
        if (pedido instanceof RopaPorKilo) {
            return TIPO_KILO;
        }
        return (pedido instanceof PrendaDelicada) ? TIPO_DELICADA : TIPO_CAMA;
    }

    @Override
    public List<Pedido> obtenerTodos() throws PersistenciaException {
        List<Pedido> pedidos = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pedidos.add(crearDesdeFila(rs));
            }
            return pedidos;
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible obtener los pedidos. "
                            + "Verifica la conexión con la base de datos.", e);
        }
    }

    @Override
    public void insertar(Pedido pedido) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setInt(1, idTipoDe(pedido));
            asignarDatos(ps, pedido, 2);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No fue posible registrar el pedido " + pedido.getCodigo() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar el pedido " + pedido.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            asignarDatos(ps, pedido, 1);
            ps.setInt(13, pedido.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No fue posible actualizar el pedido: ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible actualizar el pedido " + pedido.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        Connection con = null;
        PreparedStatement ps = null;
        try {
            con = ConexionBD.getConnection();
            ps = con.prepareStatement(SQL_ELIMINAR);
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No fue posible eliminar el pedido: ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el pedido.", e);
        } finally {
            ConexionBD.cerrar(ps, con);
        }
    }

    @Override
    public List<Cliente> obtenerClientes() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_CLIENTES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                        rs.getString("direccion"));
                cliente.setId(rs.getInt("id"));
                clientes.add(cliente);
            }
            return clientes;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los clientes.", e);
        }
    }

    @Override
    public void insertarCliente(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_CLIENTE,
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getDireccion());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No fue posible registrar al cliente " + cliente.getRut() + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar al cliente " + cliente.getRut()
                            + ". Verifica que el RUT no esté repetido.", e);
        }
    }
}
