package cl.duoc.espumaclara.model;

import java.time.LocalDate;

public abstract class Pedido {

    public static final String[] ESTADOS = {"Recibido", "Lavando", "Listo para retiro", "Entregado"};
    public static final String[] MODALIDADES = {"Retiro en local", "Despacho"};
    private static final double RECARGO_DESPACHO = 2500;

    private int id;
    private String codigo;
    private LocalDate fechaRecepcion;
    private String observaciones;
    private String modalidad;
    private String estado;
    private Cliente cliente;

    protected Pedido(String codigo, LocalDate fechaRecepcion, String observaciones,
                     String modalidad, Cliente cliente) {
        setCodigo(codigo);
        setFechaRecepcion(fechaRecepcion);
        setObservaciones(observaciones);
        setModalidad(modalidad);
        setCliente(cliente);
        this.estado = ESTADOS[0];
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        String valor = codigo.trim().toUpperCase();
        if (!valor.matches("L\\d{6}-[KDC]")) {
            throw new IllegalArgumentException("El código debe tener el formato L000145-K.");
        }
        if (valor.charAt(8) != getLetra()) {
            throw new IllegalArgumentException("El código de " + getTipo() + " debe terminar en -" + getLetra() + ".");
        }
        this.codigo = valor;
    }

    public LocalDate getFechaRecepcion() {
        return fechaRecepcion;
    }

    public void setFechaRecepcion(LocalDate fechaRecepcion) {
        if (fechaRecepcion == null) {
            throw new IllegalArgumentException("Selecciona la fecha de recepción.");
        }
        this.fechaRecepcion = fechaRecepcion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        String valor = (observaciones == null) ? "" : observaciones.trim();
        if (valor.length() > 200) {
            throw new IllegalArgumentException("Las observaciones no pueden superar los 200 caracteres.");
        }
        this.observaciones = valor;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        if (modalidad == null || modalidad.isBlank()) {
            throw new IllegalArgumentException("Selecciona la modalidad de entrega.");
        }
        this.modalidad = modalidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("Selecciona el estado del pedido.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona o registra el cliente.");
        }
        this.cliente = cliente;
    }

    public boolean isEntregado() {
        return ESTADOS[3].equals(estado);
    }

    public double calcularPrecio() {
        double precio = calcularPrecioBase();
        if (MODALIDADES[1].equals(modalidad)) {
            precio += RECARGO_DESPACHO;
        }
        return precio;
    }

    public abstract String getTipo();

    public abstract char getLetra();

    public abstract double calcularPrecioBase();
}
