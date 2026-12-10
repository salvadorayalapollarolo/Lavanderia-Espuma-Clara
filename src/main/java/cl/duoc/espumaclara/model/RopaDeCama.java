package cl.duoc.espumaclara.model;

import java.time.LocalDate;

public class RopaDeCama extends Pedido implements CuidadoEspecial {

    public static final String TIPO = "Ropa de cama";
    public static final String[] TAMANOS = {"1 plaza", "2 plazas", "King"};
    private static final double PRECIO_UNA_PLAZA = 3000;
    private static final double PRECIO_DOS_PLAZAS = 4000;
    private static final double PRECIO_KING = 5500;

    private int piezas;
    private String tamano;

    public RopaDeCama(String codigo, LocalDate fechaRecepcion, String observaciones,
                      String modalidad, Cliente cliente, int piezas, String tamano) {
        super(codigo, fechaRecepcion, observaciones, modalidad, cliente);
        setPiezas(piezas);
        setTamano(tamano);
    }

    public int getPiezas() {
        return piezas;
    }

    public void setPiezas(int piezas) {
        if (piezas < 1 || piezas > 10) {
            throw new IllegalArgumentException("La cantidad de piezas debe estar entre 1 y 10.");
        }
        this.piezas = piezas;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (tamano == null || tamano.isBlank()) {
            throw new IllegalArgumentException("Selecciona el tamaño.");
        }
        this.tamano = tamano;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public char getLetra() {
        return 'C';
    }

    @Override
    public double calcularPrecioBase() {
        if ("King".equals(tamano)) {
            return piezas * PRECIO_KING;
        }
        if ("2 plazas".equals(tamano)) {
            return piezas * PRECIO_DOS_PLAZAS;
        }
        return piezas * PRECIO_UNA_PLAZA;
    }

    @Override
    public String instruccionesLavado() {
        if ("King".equals(tamano)) {
            return "60 °C, programa algodón carga pesada";
        }
        return "60 °C, programa algodón";
    }
}
