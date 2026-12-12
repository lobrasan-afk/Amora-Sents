package com.example.amorasents.repository;

import com.example.amorasents.bbdd.PersistenciaException;
import com.example.amorasents.dao.PerfumeDAO;
import com.example.amorasents.dao.PerfumeDAOImpl;
import com.example.amorasents.dao.ProveedorDAO;
import com.example.amorasents.dao.ProveedorDAOImpl;
import com.example.amorasents.model.Perfume;
import com.example.amorasents.model.PerfumeOriginal;

import java.util.List;

/**
 * PASO 6 - REPOSITORY de perfumes: aquí viven las reglas de negocio.
 *   R2: máximo 3 perfumes por proveedor.
 *   R3: máximo 3 Originales y 10 Dupes que no estén Descontinuados.
 *   R4: proveedor con 3 o más perfumes -> 10 % de descuento a todos sus perfumes.
 *   C6: estados (registro, reposición y descontinuado).
 */
public class PerfumeRepository {

    private static final int MAX_POR_PROVEEDOR = 3;
    private static final int MAX_ORIGINALES = 3;
    private static final int MAX_DUPES = 10;

    private final PerfumeDAO perfumeDao = new PerfumeDAOImpl();
    private final ProveedorDAO proveedorDao = new ProveedorDAOImpl();

    // metodo para listar: cada perfume sale con su descuento R4 ya calculado
    public List<Perfume> obtenerTodos() throws PersistenciaException {
        List<Perfume> lista = perfumeDao.obtenerTodos();
        for (Perfume perfume : lista) {
            aplicarDescuento(perfume);
        }
        return lista;
    }

    // metodo para buscar un perfume por código (null si no existe)
    public Perfume buscar(String codigo) throws PersistenciaException {
        Perfume perfume = perfumeDao.buscarPorCodigo(codigo);
        if (perfume != null) {
            aplicarDescuento(perfume);
        }
        return perfume;
    }

    // R4: se cuenta cuántos perfumes tiene el proveedor. Se recalcula cada vez, así se aplica o se quita solo.
    private void aplicarDescuento(Perfume perfume) throws PersistenciaException {
        int cantidad = perfumeDao.contarPorProveedor(perfume.getRutProveedor());
        if (cantidad >= Perfume.PERFUMES_PARA_DESCUENTO) {
            perfume.setDescuento(Perfume.DESCUENTO_PROVEEDOR);
        } else {
            perfume.setDescuento(0);
        }
    }

    public void registrar(Perfume perfume) throws PersistenciaException {
        // 1) C6: el perfume nuevo nace Disponible, así que necesita al menos 1 unidad
        if (perfume.getStock() < 1) {
            throw new IllegalArgumentException("Stock: un perfume nuevo se registra Disponible, por lo que necesita al menos "
                    + "1 unidad. Regístrelo cuando llegue su primer lote.");
        }
        // 2) C5: el código no puede repetirse
        if (perfumeDao.buscarPorCodigo(perfume.getCodigo()) != null) {
            throw new IllegalArgumentException("Código: " + perfume.getCodigo() + " ya existe. Ingrese uno distinto.");
        }
        // 3) R2: el proveedor existe y tiene menos de 3 perfumes
        validarProveedor(perfume.getRutProveedor());
        // 4) R3: límite por tipo (sin contar los Descontinuados)
        int limite = MAX_DUPES;
        if (PerfumeOriginal.TIPO.equals(perfume.getTipo())) {
            limite = MAX_ORIGINALES;
        }
        if (perfumeDao.contarNoDescontinuadosPorTipo(perfume.getTipo()) >= limite) {
            throw new IllegalArgumentException("Se alcanzó el máximo de " + limite + " perfumes " + perfume.getTipo()
                    + " no descontinuados. Descontinúe uno para registrar otro.");
        }
        perfumeDao.insertar(perfume);
    }

    public void actualizar(Perfume perfume) throws PersistenciaException {
        Perfume actual = perfumeDao.buscarPorCodigo(perfume.getCodigo());
        if (actual == null) {
            throw new IllegalArgumentException("Código: no existe un perfume con el código " + perfume.getCodigo() + ".");
        }
        if (!actual.getTipo().equals(perfume.getTipo())) {
            throw new IllegalArgumentException("Tipo: un perfume " + actual.getTipo() + " no puede cambiar de tipo.");
        }
        // C6: un Descontinuado no se puede modificar ni volver a comercializar
        if (Perfume.DESCONTINUADO.equals(actual.getEstado())) {
            throw new IllegalArgumentException("Un perfume Descontinuado no puede modificarse ni volver a comercializarse.");
        }
        // R2: solo si cambió de proveedor
        if (!actual.getRutProveedor().equals(perfume.getRutProveedor())) {
            validarProveedor(perfume.getRutProveedor());
        }
        perfumeDao.actualizar(perfume);
    }

    public void descontinuar(String codigo) throws PersistenciaException {
        Perfume perfume = perfumeDao.buscarPorCodigo(codigo);
        if (perfume == null) {
            throw new IllegalArgumentException("Código: no existe un perfume con el código " + codigo + ".");
        }
        perfume.descontinuar();
        perfumeDao.actualizar(perfume);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        if (perfumeDao.buscarPorCodigo(codigo) == null) {
            throw new IllegalArgumentException("Código: no existe un perfume con el código " + codigo + ".");
        }
        perfumeDao.eliminar(codigo);
    }

    // R2
    private void validarProveedor(String rut) throws PersistenciaException {
        if (proveedorDao.buscarPorRut(rut) == null) {
            throw new IllegalArgumentException("Proveedor: el proveedor seleccionado no existe.");
        }
        if (perfumeDao.contarPorProveedor(rut) >= MAX_POR_PROVEEDOR) {
            throw new IllegalArgumentException("Proveedor: ya tiene " + MAX_POR_PROVEEDOR
                    + " perfumes (máximo, sin importar tipo ni estado). Elija otro proveedor.");
        }
    }
}
