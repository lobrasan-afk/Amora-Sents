package com.example.amorasents.model;

public class Proveedor {

    private final String rut;
    private String nombreEmpresa, telefono;

    public Proveedor(String rut, String nombreEmpresa, String telefono) {
        validarRut(rut);
        this.rut = rut.trim().toUpperCase();
        setNombreEmpresa(nombreEmpresa);
        setTelefono(telefono);
    }

    public static void validarRut(String rut) {
        if (rut == null) {
            throw new IllegalArgumentException("use el formato 12345678-9 (sin puntos y con guion).");
        }
    }

    public String getRut() {
        return rut;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        if (nombreEmpresa == null || nombreEmpresa.isBlank()) {
            throw new IllegalArgumentException("el nombre de la empresa es obligatorio");
        }
        this.nombreEmpresa = nombreEmpresa.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null) {
            throw new IllegalArgumentException("Teléfono debe tener exactamente 9 dígitos (ej: 912345678).");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreEmpresa + " (" + rut + ")";
    }
}
