package cl.duoc.penalmilo.model;

import java.util.List;

public abstract class Recluso {

    public static final int EDAD_MINIMA = 18;
    public static final int EDAD_MAXIMA = 90;

    public static final List<String> DELITOS =
            List.of("Robo", "Fraude", "Contrabando", "Agresión", "Evasión");

    public static final List<String> ESTADOS =
            List.of("Ingresado", "En evaluación", "En custodia", "Liberado");

    private final String codigo;
    private String nombre;
    private int edad;
    private String delito;
    private String estado;
    private String codigoPabellon;

    protected Recluso(String codigo, String prefijo, String nombre, int edad,
                      String delito, String codigoPabellon) {
        this.codigo = validarCodigo(codigo, prefijo);
        setNombre(nombre);
        setEdad(edad);
        setDelito(delito);
        setCodigoPabellon(codigoPabellon);
        this.estado = ESTADOS.get(0);
    }

    protected Recluso(String codigo, String prefijo, String nombre, int edad,
                      String delito, String codigoPabellon, String estado) {
        this(codigo, prefijo, nombre, edad, delito, codigoPabellon);
        setEstado(estado);
    }

    private static String validarCodigo(String codigo, String prefijo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío. Usa el formato "
                    + prefijo + "0001.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.matches(prefijo + "\\d{4}")) {
            throw new IllegalArgumentException("El código '" + codigo.trim() + "' no es válido. Debe ser "
                    + prefijo + " seguido de 4 dígitos (ejemplo: " + prefijo + "0001).");
        }
        return limpio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        if (nombre.trim().length() > 80) {
            throw new IllegalArgumentException("El nombre no puede superar los 80 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < EDAD_MINIMA || edad > EDAD_MAXIMA) {
            throw new IllegalArgumentException("La edad debe estar entre " + EDAD_MINIMA
                    + " y " + EDAD_MAXIMA + " años.");
        }
        this.edad = edad;
    }

    public String getDelito() {
        return delito;
    }

    public void setDelito(String delito) {
        if (delito == null || !DELITOS.contains(delito)) {
            throw new IllegalArgumentException("El delito debe ser uno de la lista: "
                    + String.join(", ", DELITOS) + ".");
        }
        this.delito = delito;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("El estado debe ser uno de la lista: "
                    + String.join(", ", ESTADOS) + ".");
        }
        this.estado = estado;
    }

    public String getCodigoPabellon() {
        return codigoPabellon;
    }

    public void setCodigoPabellon(String codigoPabellon) {
        Pabellon.validarCodigo(codigoPabellon);
        this.codigoPabellon = codigoPabellon.trim().toUpperCase();
    }

    public abstract String getTipo();

    public abstract double calcularCostoMensual();
}
