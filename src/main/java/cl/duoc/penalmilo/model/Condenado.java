package cl.duoc.penalmilo.model;

import java.util.List;

public class Condenado extends Recluso implements Liberable {

    public static final String TIPO = "Condenado";
    public static final String PREFIJO = "CON";
    public static final int ANIOS_MINIMOS = 1;
    public static final int ANIOS_MAXIMOS = 40;
    public static final List<String> CONDUCTAS = List.of("Buena", "Regular", "Mala");

    private static final double COSTO_BASE = 300_000;
    private static final double RECARGO_CONDENA_LARGA = 15_000;
    private static final int ANIOS_CONDENA_LARGA = 10;

    private int aniosCondena;
    private String conducta;

    public Condenado(String codigo, String nombre, int edad, String delito, String codigoPabellon,
                     int aniosCondena, String conducta) {
        super(codigo, PREFIJO, nombre, edad, delito, codigoPabellon);
        setAniosCondena(aniosCondena);
        setConducta(conducta);
    }

    public Condenado(String codigo, String nombre, int edad, String delito, String codigoPabellon,
                     int aniosCondena, String conducta, String estado) {
        super(codigo, PREFIJO, nombre, edad, delito, codigoPabellon, estado);
        setAniosCondena(aniosCondena);
        setConducta(conducta);
    }

    public int getAniosCondena() {
        return aniosCondena;
    }

    public void setAniosCondena(int aniosCondena) {
        if (aniosCondena < ANIOS_MINIMOS || aniosCondena > ANIOS_MAXIMOS) {
            throw new IllegalArgumentException("Los años de condena deben estar entre "
                    + ANIOS_MINIMOS + " y " + ANIOS_MAXIMOS + ".");
        }
        this.aniosCondena = aniosCondena;
    }

    public String getConducta() {
        return conducta;
    }

    public void setConducta(String conducta) {
        if (conducta == null || !CONDUCTAS.contains(conducta)) {
            throw new IllegalArgumentException("La conducta debe ser: "
                    + String.join(", ", CONDUCTAS) + ".");
        }
        this.conducta = conducta;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    // $300.000, + $15.000 si la condena supera 10 años.
    @Override
    public double calcularCostoMensual() {
        double costo = COSTO_BASE;
        if (aniosCondena > ANIOS_CONDENA_LARGA) {
            costo += RECARGO_CONDENA_LARGA;
        }
        return costo;
    }

    @Override
    public boolean puedeSolicitarLibertad() {
        return conducta.equals("Buena");
    }
}
