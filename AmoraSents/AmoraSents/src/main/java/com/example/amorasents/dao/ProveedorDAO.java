package com.example.amorasents.dao;

import com.example.amorasents.bbdd.PersistenciaException;
import com.example.amorasents.model.Proveedor;

import java.util.List;

public interface ProveedorDAO {

    List<Proveedor> obtenerTodos() throws PersistenciaException;

    Proveedor buscarPorRut(String rut) throws PersistenciaException;

    void insertar(Proveedor proveedor) throws PersistenciaException;

    void actualizar(Proveedor proveedor) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}
