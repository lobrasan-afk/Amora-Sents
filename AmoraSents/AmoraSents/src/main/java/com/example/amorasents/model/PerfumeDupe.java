package com.example.amorasents.model;

public class PerfumeDupe extends Perfume {

    public static final String TIPO = "Dupe";
    public static final double MARGEN = 0.30;
    public static final String[] FAMILIAS = {"Floral", "Amaderada", "Cítrica", "Dulce", "Oriental"};

    private String marcaInspiracion, fraganciaInspiracion, familiaOlfativa;

    public PerfumeDupe(String codigo, String nombre, String marca, int mililitros, double precioCompra,
                       int stock, String rutProveedor, String marcaInspiracion,
                       String fraganciaInspiracion, String familiaOlfativa) {
        super(codigo, nombre, marca, mililitros, precioCompra, stock, rutProveedor);
        setMarcaInspiracion(marcaInspiracion);
        setFraganciaInspiracion(fraganciaInspiracion);
        setFamiliaOlfativa(familiaOlfativa);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double getMargen() {
        return MARGEN;
    }

    public String getMarcaInspiracion() {
        return marcaInspiracion;
    }

    //obligatorias
    public void setMarcaInspiracion(String marcaInspiracion) {
        if (marcaInspiracion == null || marcaInspiracion.isBlank()) {
            throw new IllegalArgumentException("la marca de inspiración es obligatoria");
        }
        this.marcaInspiracion = marcaInspiracion.trim();
    }

    public String getFraganciaInspiracion() {
        return fraganciaInspiracion;
    }

    public void setFraganciaInspiracion(String fraganciaInspiracion) {
        if (fraganciaInspiracion == null || fraganciaInspiracion.isBlank()) {
            throw new IllegalArgumentException("la fragancia de inspiración es obligatorio");
        }
        this.fraganciaInspiracion = fraganciaInspiracion.trim();
    }

    public String getFamiliaOlfativa() {
        return familiaOlfativa;
    }

    public void setFamiliaOlfativa(String familiaOlfativa) {
        for (String familia : FAMILIAS) {
            if (familia.equals(familiaOlfativa)) {
                this.familiaOlfativa = familiaOlfativa;
                return;
            }
        }
        throw new IllegalArgumentException("Familia olfativa: elija Floral, Amaderada, Cítrica, Dulce u Oriental.");
    }
}
