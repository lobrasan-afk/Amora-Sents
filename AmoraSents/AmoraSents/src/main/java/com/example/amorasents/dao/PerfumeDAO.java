package com.example.amorasents.dao;

import com.example.amorasents.bbdd.PersistenciaException;
import com.example.amorasents.model.Perfume;

import java.util.List;

public interface PerfumeDAO {

    List<Perfume> obtenerTodos() throws PersistenciaException;

    Perfume buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(Perfume perfume) throws PersistenciaException;

    void actualizar(Perfume perfume) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    int contarPorProveedor(String rut) throws PersistenciaException;

    int contarNoDescontinuadosPorTipo(String tipo) throws PersistenciaException;
}
