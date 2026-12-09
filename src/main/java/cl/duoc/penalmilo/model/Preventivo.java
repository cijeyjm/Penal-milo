package cl.duoc.penalmilo.model;

import java.util.List;

public class Preventivo extends Recluso implements Liberable {

    public static final String TIPO = "Preventivo";
    public static final String PREFIJO = "PRE";
    public static final int DIAS_MINIMOS = 1;
    public static final int DIAS_MAXIMOS = 180;
    public static final List<String> CUSTODIAS = List.of("Baja", "Media", "Alta");

    private static final double COSTO_BASE = 250_000;
    private static final double RECARGO_CUSTODIA_ALTA = 20_000;

    private int diasAudiencia;
    private String nivelCustodia;

    public Preventivo(String codigo, String nombre, int edad, String delito, String codigoPabellon,
                      int diasAudiencia, String nivelCustodia) {
        super(codigo, PREFIJO, nombre, edad, delito, codigoPabellon);
        setDiasAudiencia(diasAudiencia);
        setNivelCustodia(nivelCustodia);
    }

    public Preventivo(String codigo, String nombre, int edad, String delito, String codigoPabellon,
                      int diasAudiencia, String nivelCustodia, String estado) {
        super(codigo, PREFIJO, nombre, edad, delito, codigoPabellon, estado);
        setDiasAudiencia(diasAudiencia);
        setNivelCustodia(nivelCustodia);
    }

    public int getDiasAudiencia() {
        return diasAudiencia;
    }

    public void setDiasAudiencia(int diasAudiencia) {
        if (diasAudiencia < DIAS_MINIMOS || diasAudiencia > DIAS_MAXIMOS) {
            throw new IllegalArgumentException("Los días hasta la audiencia deben estar entre "
                    + DIAS_MINIMOS + " y " + DIAS_MAXIMOS + ".");
        }
        this.diasAudiencia = diasAudiencia;
    }

    public String getNivelCustodia() {
        return nivelCustodia;
    }

    public void setNivelCustodia(String nivelCustodia) {
        if (nivelCustodia == null || !CUSTODIAS.contains(nivelCustodia)) {
            throw new IllegalArgumentException("El nivel de custodia debe ser: "
                    + String.join(", ", CUSTODIAS) + ".");
        }
        this.nivelCustodia = nivelCustodia;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    // $250.000, + $20.000 si la custodia es alta.
    @Override
    public double calcularCostoMensual() {
        double costo = COSTO_BASE;
        if (nivelCustodia.equals("Alta")) {
            costo += RECARGO_CUSTODIA_ALTA;
        }
        return costo;
    }

    @Override
    public boolean puedeSolicitarLibertad() {
        return nivelCustodia.equals("Baja");
    }
}
