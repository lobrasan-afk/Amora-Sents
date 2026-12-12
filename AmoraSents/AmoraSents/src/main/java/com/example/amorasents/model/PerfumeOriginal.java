package com.example.amorasents.model;

public class PerfumeOriginal extends Perfume {

    public static final String TIPO = "Original";
    public static final double MARGEN = 0.25;

    private String paisOrigen, casaPerfumista;

    public PerfumeOriginal(String codigo, String nombre, String marca, int mililitros, double precioCompra,
                           int stock, String rutProveedor, String paisOrigen, String casaPerfumista) {
        super(codigo, nombre, marca, mililitros, precioCompra, stock, rutProveedor);
        setPaisOrigen(paisOrigen);
        setCasaPerfumista(casaPerfumista);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double getMargen() {
        return MARGEN;
    }

    public String getPaisOrigen() {
        return paisOrigen;
    }

    public void setPaisOrigen(String paisOrigen) {
        if (paisOrigen == null || paisOrigen.isBlank()) {
            throw new IllegalArgumentException("el país es de origen obligatorio");
        }
        this.paisOrigen = paisOrigen.trim();
    }

    public String getCasaPerfumista() {
        return casaPerfumista;
    }

    public void setCasaPerfumista(String casaPerfumista) {
        if (casaPerfumista == null || casaPerfumista.isBlank()) {
            throw new IllegalArgumentException("la casa perfumista es obligatoria");
        }
        this.casaPerfumista = casaPerfumista.trim();
    }
}
