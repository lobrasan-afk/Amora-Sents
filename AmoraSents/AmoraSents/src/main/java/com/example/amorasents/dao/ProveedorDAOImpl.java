package com.example.amorasents.dao;

import com.example.amorasents.bbdd.ConexionBD;
import com.example.amorasents.bbdd.PersistenciaException;
import com.example.amorasents.model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAOImpl implements ProveedorDAO {

    @Override
    public List<Proveedor> obtenerTodos() throws PersistenciaException {
        List<Proveedor> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_empresa, telefono FROM proveedor ORDER BY nombre_empresa";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Proveedor(rs.getString("rut"), rs.getString("nombre_empresa"), rs.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible listar los proveedores.", e);
        }
        return lista;
    }

    @Override
    public Proveedor buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_empresa, telefono FROM proveedor WHERE rut = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Proveedor(rs.getString("rut"), rs.getString("nombre_empresa"), rs.getString("telefono"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible consultar el proveedor.", e);
        }
    }

    @Override
    public void insertar(Proveedor p) throws PersistenciaException {
        String sql = "INSERT INTO proveedor (rut, nombre_empresa, telefono) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getRut());
            ps.setString(2, p.getNombreEmpresa());
            ps.setString(3, p.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el proveedor.", e);
        }
    }

    @Override
    public void actualizar(Proveedor p) throws PersistenciaException {
        String sql = "UPDATE proveedor SET nombre_empresa = ?, telefono = ? WHERE rut = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombreEmpresa());
            ps.setString(2, p.getTelefono());
            ps.setString(3, p.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el proveedor.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM proveedor WHERE rut = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el proveedor.", e);
        }
    }
}
