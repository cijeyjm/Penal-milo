package cl.duoc.penalmilo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pabellon {

    public static final List<String> NIVELES = List.of("Mínima", "Media", "Máxima");

    private final String codigo;
    private String nombre;
    private String nivelSeguridad;
    private final List<Recluso> reclusos = new ArrayList<>();

    public Pabellon(String codigo, String nombre, String nivelSeguridad) {
        validarCodigo(codigo);
        this.codigo = codigo.trim().toUpperCase();
        setNombre(nombre);
        setNivelSeguridad(nivelSeguridad);
    }

    public static void validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del pabellón no puede estar vacío. "
                    + "Usa el formato PAB01.");
        }
        if (!codigo.trim().toUpperCase().matches("PAB\\d{2}")) {
            throw new IllegalArgumentException("El código de pabellón '" + codigo.trim()
                    + "' no es válido. Debe ser PAB seguido de 2 dígitos (ejemplo: PAB01).");
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del pabellón no puede estar vacío.");
        }
        if (nombre.trim().length() > 60) {
            throw new IllegalArgumentException("El nombre del pabellón no puede superar los 60 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getNivelSeguridad() {
        return nivelSeguridad;
    }

    public void setNivelSeguridad(String nivelSeguridad) {
        if (nivelSeguridad == null || !NIVELES.contains(nivelSeguridad)) {
            throw new IllegalArgumentException("El nivel de seguridad debe ser: "
                    + String.join(", ", NIVELES) + ".");
        }
        this.nivelSeguridad = nivelSeguridad;
    }

    /** Colaboración entre objetos: el pabellón conoce a los reclusos que aloja. */
    public void agregarRecluso(Recluso recluso) {
        reclusos.add(recluso);
    }

    public List<Recluso> getReclusos() {
        return Collections.unmodifiableList(reclusos);
    }

    public int getCantidadReclusos() {
        return reclusos.size();
    }

    /** Suma el costo mensual de todos sus reclusos (cada uno calcula el suyo: polimorfismo). */
    public double calcularCostoMensualTotal() {
        double total = 0;
        for (Recluso recluso : reclusos) {
            total += recluso.calcularCostoMensual();
        }
        return total;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
