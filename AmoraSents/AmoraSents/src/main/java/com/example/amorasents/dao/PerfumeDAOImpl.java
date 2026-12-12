package com.example.amorasents.dao;

import com.example.amorasents.bbdd.ConexionBD;
import com.example.amorasents.bbdd.PersistenciaException;
import com.example.amorasents.model.Perfume;
import com.example.amorasents.model.PerfumeDupe;
import com.example.amorasents.model.PerfumeOriginal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PerfumeDAOImpl implements PerfumeDAO {

    private static final String COLUMNAS = "codigo, tipo, nombre, marca, mililitros, precio_compra, stock, estado, "
            + "pais_origen, casa_perfumista, marca_inspiracion, fragancia_inspiracion, familia_olfativa, rut_proveedor";

    // metodo para listar los perfumes
    @Override
    public List<Perfume> obtenerTodos() throws PersistenciaException {
        List<Perfume> perfumes = new ArrayList<>();
        String sql = "SELECT " + COLUMNAS + " FROM perfume ORDER BY codigo";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                perfumes.add(crearPerfume(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible listar los perfumes. Revise que MySQL esté iniciado en XAMPP.", e);
        }
        return perfumes;
    }

    // metodo buscar
    @Override
    public Perfume buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT " + COLUMNAS + " FROM perfume WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearPerfume(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible consultar el perfume.", e);
        }
        return null;
    }

    // metodo para insertar
    @Override
    public void insertar(Perfume perfume) throws PersistenciaException {
        String sql = "INSERT INTO perfume (" + COLUMNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, perfume.getCodigo());
            ps.setString(2, perfume.getTipo());
            ps.setString(3, perfume.getNombre());
            ps.setString(4, perfume.getMarca());
            ps.setInt(5, perfume.getMililitros());
            ps.setDouble(6, perfume.getPrecioCompra());
            ps.setInt(7, perfume.getStock());
            ps.setString(8, perfume.getEstado());
            ps.setString(14, perfume.getRutProveedor());
            if (perfume instanceof PerfumeOriginal original) {
                ps.setString(9, original.getPaisOrigen());
                ps.setString(10, original.getCasaPerfumista());
                ps.setNull(11, Types.VARCHAR);          // no es Dupe
                ps.setNull(12, Types.VARCHAR);
                ps.setNull(13, Types.VARCHAR);
            } else if (perfume instanceof PerfumeDupe dupe) {
                ps.setNull(9, Types.VARCHAR);           // no es Original
                ps.setNull(10, Types.VARCHAR);
                ps.setString(11, dupe.getMarcaInspiracion());
                ps.setString(12, dupe.getFraganciaInspiracion());
                ps.setString(13, dupe.getFamiliaOlfativa());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el perfume.", e);
        }
    }

    // metodo para modificar
    @Override
    public void actualizar(Perfume perfume) throws PersistenciaException {
        String sql = "UPDATE perfume SET nombre = ?, marca = ?, mililitros = ?, precio_compra = ?, stock = ?, estado = ?, "
                + "pais_origen = ?, casa_perfumista = ?, marca_inspiracion = ?, fragancia_inspiracion = ?, "
                + "familia_olfativa = ?, rut_proveedor = ? WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, perfume.getNombre());
            ps.setString(2, perfume.getMarca());
            ps.setInt(3, perfume.getMililitros());
            ps.setDouble(4, perfume.getPrecioCompra());
            ps.setInt(5, perfume.getStock());
            ps.setString(6, perfume.getEstado());
            ps.setString(12, perfume.getRutProveedor());
            ps.setString(13, perfume.getCodigo());
            if (perfume instanceof PerfumeOriginal original) {
                ps.setString(7, original.getPaisOrigen());
                ps.setString(8, original.getCasaPerfumista());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.VARCHAR);
            } else if (perfume instanceof PerfumeDupe dupe) {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, dupe.getMarcaInspiracion());
                ps.setString(10, dupe.getFraganciaInspiracion());
                ps.setString(11, dupe.getFamiliaOlfativa());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el perfume.", e);
        }
    }

    // metodo para eliminar
    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM perfume WHERE codigo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el perfume.", e);
        }
    }

    // metodos para contar
    @Override
    public int contarPorProveedor(String rut) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM perfume WHERE rut_proveedor = ?", rut);
    }

    @Override
    public int contarNoDescontinuadosPorTipo(String tipo) throws PersistenciaException {
        return contar("SELECT COUNT(*) FROM perfume WHERE tipo = ? AND estado <> 'Descontinuado'", tipo);
    }

    private int contar(String sql, String valor) throws PersistenciaException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible contar los perfumes.", e);
        }
    }

    // crear perfume
    private Perfume crearPerfume(ResultSet rs) throws SQLException {
        Perfume perfume;
        if (PerfumeOriginal.TIPO.equals(rs.getString("tipo"))) {
            perfume = new PerfumeOriginal(rs.getString("codigo"), rs.getString("nombre"), rs.getString("marca"),
                    rs.getInt("mililitros"), rs.getDouble("precio_compra"), rs.getInt("stock"),
                    rs.getString("rut_proveedor"), rs.getString("pais_origen"), rs.getString("casa_perfumista"));
        } else {
            perfume = new PerfumeDupe(rs.getString("codigo"), rs.getString("nombre"), rs.getString("marca"),
                    rs.getInt("mililitros"), rs.getDouble("precio_compra"), rs.getInt("stock"),
                    rs.getString("rut_proveedor"), rs.getString("marca_inspiracion"),
                    rs.getString("fragancia_inspiracion"), rs.getString("familia_olfativa"));
        }
        perfume.setEstado(rs.getString("estado"));
        return perfume;
    }
}
