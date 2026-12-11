package cl.fotoluz.dao;

import cl.fotoluz.model.Cliente;
import cl.fotoluz.model.SesionFotografica;
import cl.fotoluz.model.SesionRetrato;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SesionDAOImpl implements SesionDAO {

    @Override
    public boolean guardarClienteSiNoExiste(Cliente cliente) {
        String sqlCheck = "SELECT 1 FROM clientes WHERE rut = ?";
        String sqlInsert = "INSERT INTO clientes (rut, nombre) VALUES (?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {

            psCheck.setString(1, cliente.getRut());

            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next()) {
                    return true;
                }
            }

            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
                psInsert.setString(1, cliente.getRut());
                psInsert.setString(2, cliente.getNombreCompleto());
                return psInsert.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error al guardar cliente: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean insertar(SesionFotografica sesion) {
        String sql = "INSERT INTO sesiones_fotograficas (codigo, rut_cliente) VALUES (?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sesion.getCodigo());
            ps.setString(2, sesion.getCliente().getRut());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al insertar sesión: " + e.getMessage());
            return false;
        }
    }

    @Override
    public SesionFotografica buscarPorCodigo(String codigo) {
        String sql = "SELECT codigo, rut_cliente FROM sesiones_fotograficas WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearSesion(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar sesión: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<SesionFotografica> listarTodas() {
        String sql = "SELECT codigo, rut_cliente FROM sesiones_fotograficas";
        List<SesionFotografica> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearSesion(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error al listar sesiones: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizar(SesionFotografica sesion) {
        String sql = "UPDATE sesiones_fotograficas SET rut_cliente = ? WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sesion.getCliente().getRut());
            ps.setString(2, sesion.getCodigo());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar sesión: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminarPorCodigo(String codigo) {
        String sql = "DELETE FROM sesiones_fotograficas WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar sesión: " + e.getMessage());
            return false;
        }
    }

    private SesionFotografica mapearSesion(ResultSet rs) throws SQLException {
        SesionRetrato sesion = new SesionRetrato();
        rs.getString("codigo");
        return sesion;
    }
}