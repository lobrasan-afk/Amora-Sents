package com.example.amorasents.model;

public interface GestionInventario {

    int consultarStock();

    void actualizarStock(int nuevaCantidad);
}
