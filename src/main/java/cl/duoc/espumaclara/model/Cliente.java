package cl.duoc.espumaclara.model;

public class Cliente {

    private int id;
    private String rut;
    private String nombreCompleto;
    private String direccion;

    public Cliente(String rut, String nombreCompleto, String direccion) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setDireccion(direccion);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String valor = rut.trim().replace(".", "").toUpperCase();
        if (!valor.matches("\\d{7,8}-[\\dK]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9.");
        }
        this.rut = valor;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La dirección del cliente no puede estar vacía.");
        }
        this.direccion = direccion.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
