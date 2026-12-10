package cl.duoc.espumaclara.model;

import java.time.LocalDate;

public class RopaPorKilo extends Pedido {

    public static final String TIPO = "Ropa por kilo";
    private static final double PRECIO_KILO = 1800;
    private static final double PRECIO_PLANCHADO = 700;

    private double kilos;
    private boolean planchado;

    public RopaPorKilo(String codigo, LocalDate fechaRecepcion, String observaciones,
                       String modalidad, Cliente cliente, double kilos, boolean planchado) {
        super(codigo, fechaRecepcion, observaciones, modalidad, cliente);
        setKilos(kilos);
        this.planchado = planchado;
    }

    public double getKilos() {
        return kilos;
    }

    public void setKilos(double kilos) {
        if (kilos < 1 || kilos > 50) {
            throw new IllegalArgumentException("Los kilos deben estar entre 1 y 50.");
        }
        this.kilos = kilos;
    }

    public boolean isPlanchado() {
        return planchado;
    }

    public void setPlanchado(boolean planchado) {
        this.planchado = planchado;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public char getLetra() {
        return 'K';
    }

    @Override
    public double calcularPrecioBase() {
        double precio = kilos * PRECIO_KILO;
        if (planchado) {
            precio += kilos * PRECIO_PLANCHADO;
        }
        return precio;
    }
}
