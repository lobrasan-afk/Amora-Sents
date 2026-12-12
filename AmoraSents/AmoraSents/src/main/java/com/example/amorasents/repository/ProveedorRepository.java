package com.example.amorasents.repository;

import com.example.amorasents.bbdd.PersistenciaException;
import com.example.amorasents.dao.PerfumeDAO;
import com.example.amorasents.dao.PerfumeDAOImpl;
import com.example.amorasents.dao.ProveedorDAO;
import com.example.amorasents.dao.ProveedorDAOImpl;
import com.example.amorasents.model.Proveedor;

import java.util.List;

/** PASO 6 - REPOSITORY de proveedores: reúne las operaciones y sus reglas. El controlador solo usa esta clase. */
public class ProveedorRepository {

    private final ProveedorDAO proveedorDao = new ProveedorDAOImpl();
    private final PerfumeDAO perfumeDao = new PerfumeDAOImpl();

    public List<Proveedor> obtenerTodos() throws PersistenciaException {
        return proveedorDao.obtenerTodos();
    }

    // metodo para buscar un proveedor por RUT (null si no existe)
    public Proveedor buscar(String rut) throws PersistenciaException {
        return proveedorDao.buscarPorRut(rut);
    }

    public void registrar(Proveedor proveedor) throws PersistenciaException {
        // C4: el RUT no puede repetirse
        if (proveedorDao.buscarPorRut(proveedor.getRut()) != null) {
            throw new IllegalArgumentException("RUT: ya existe un proveedor con el RUT " + proveedor.getRut() + ".");
        }
        proveedorDao.insertar(proveedor);
    }

    public void actualizar(Proveedor proveedor) throws PersistenciaException {
        if (proveedorDao.buscarPorRut(proveedor.getRut()) == null) {
            throw new IllegalArgumentException("RUT: no existe un proveedor con el RUT " + proveedor.getRut() + ".");
        }
        proveedorDao.actualizar(proveedor);
    }

    public void eliminar(String rut) throws PersistenciaException {
        if (proveedorDao.buscarPorRut(rut) == null) {
            throw new IllegalArgumentException("RUT: no existe un proveedor con el RUT " + rut + ".");
        }
        // No se puede eliminar un proveedor que tiene perfumes asociados
        if (perfumeDao.contarPorProveedor(rut) > 0) {
            throw new IllegalArgumentException("No se puede eliminar: el proveedor tiene perfumes asociados.");
        }
        proveedorDao.eliminar(rut);
    }

    public int contarPerfumes(String rut) throws PersistenciaException {
        return perfumeDao.contarPorProveedor(rut);
    }
}
