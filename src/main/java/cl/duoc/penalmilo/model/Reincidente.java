package cl.duoc.penalmilo.model;

import java.util.List;

public class Reincidente extends Recluso {

    public static final String TIPO = "Reincidente";
    public static final String PREFIJO = "REI";
    public static final int INGRESOS_MINIMOS = 1;
    public static final int INGRESOS_MAXIMOS = 10;
    public static final List<String> PELIGROSIDADES = List.of("Media", "Alta", "Extrema");

    private static final double COSTO_BASE = 400_000;
    private static final double RECARGO_POR_INGRESO = 25_000;

    private int ingresosPrevios;
    private String peligrosidad;

    public Reincidente(String codigo, String nombre, int edad, String delito, String codigoPabellon,
                       int ingresosPrevios, String peligrosidad) {
        super(codigo, PREFIJO, nombre, edad, delito, codigoPabellon);
        setIngresosPrevios(ingresosPrevios);
        setPeligrosidad(peligrosidad);
    }

    public Reincidente(String codigo, String nombre, int edad, String delito, String codigoPabellon,
                       int ingresosPrevios, String peligrosidad, String estado) {
        super(codigo, PREFIJO, nombre, edad, delito, codigoPabellon, estado);
        setIngresosPrevios(ingresosPrevios);
        setPeligrosidad(peligrosidad);
    }

    public int getIngresosPrevios() {
        return ingresosPrevios;
    }

    public void setIngresosPrevios(int ingresosPrevios) {
        if (ingresosPrevios < INGRESOS_MINIMOS || ingresosPrevios > INGRESOS_MAXIMOS) {
            throw new IllegalArgumentException("Los ingresos previos deben estar entre "
                    + INGRESOS_MINIMOS + " y " + INGRESOS_MAXIMOS + ".");
        }
        this.ingresosPrevios = ingresosPrevios;
    }

    public String getPeligrosidad() {
        return peligrosidad;
    }

    public void setPeligrosidad(String peligrosidad) {
        if (peligrosidad == null || !PELIGROSIDADES.contains(peligrosidad)) {
            throw new IllegalArgumentException("La peligrosidad debe ser: "
                    + String.join(", ", PELIGROSIDADES) + ".");
        }
        this.peligrosidad = peligrosidad;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    // $400.000, + $25.000 por cada ingreso previo.
    @Override
    public double calcularCostoMensual() {
        return COSTO_BASE + RECARGO_POR_INGRESO * ingresosPrevios;
    }
}
