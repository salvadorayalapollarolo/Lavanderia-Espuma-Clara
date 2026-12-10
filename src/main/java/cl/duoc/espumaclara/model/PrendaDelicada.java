package cl.duoc.espumaclara.model;

import java.time.LocalDate;

public class PrendaDelicada extends Pedido implements CuidadoEspecial {

    public static final String TIPO = "Prenda delicada";
    public static final String[] TELAS = {"Seda", "Lana", "Cuero"};
    private static final double PRECIO_SEDA_LANA = 4500;
    private static final double PRECIO_CUERO = 9000;

    private int cantidad;
    private String tela;

    public PrendaDelicada(String codigo, LocalDate fechaRecepcion, String observaciones,
                          String modalidad, Cliente cliente, int cantidad, String tela) {
        super(codigo, fechaRecepcion, observaciones, modalidad, cliente);
        setCantidad(cantidad);
        setTela(tela);
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > 20) {
            throw new IllegalArgumentException("La cantidad de prendas debe estar entre 1 y 20.");
        }
        this.cantidad = cantidad;
    }

    public String getTela() {
        return tela;
    }

    public void setTela(String tela) {
        if (tela == null || tela.isBlank()) {
            throw new IllegalArgumentException("Selecciona la tela.");
        }
        this.tela = tela;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public char getLetra() {
        return 'D';
    }

    @Override
    public double calcularPrecioBase() {
        if ("Cuero".equals(tela)) {
            return cantidad * PRECIO_CUERO;
        }
        return cantidad * PRECIO_SEDA_LANA;
    }

    @Override
    public String instruccionesLavado() {
        if ("Cuero".equals(tela)) {
            return "Sin agua, limpieza especial en seco";
        }
        if ("Lana".equals(tela)) {
            return "30 °C, programa lana con centrifugado suave";
        }
        return "30 °C, programa delicado o lavado a mano";
    }
}
