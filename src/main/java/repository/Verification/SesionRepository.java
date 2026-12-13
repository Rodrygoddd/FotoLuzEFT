package repository.Verification;

import cl.fotoluz.dao.SesionDAO;
import cl.fotoluz.model.Cliente;
import cl.fotoluz.model.SesionFotografica;
import java.util.List;

public class SesionRepository {
    private final SesionDAO sesionDAO;

    public SesionRepository(SesionDAO sesionDAO) {
        if (sesionDAO == null) {
            throw new IllegalArgumentException("El DAO de sesiones no puede ser nulo");
        }
        this.sesionDAO = sesionDAO;
    }

    public boolean guardarClienteSiNoExiste(Cliente cliente) {
        return sesionDAO.guardarClienteSiNoExiste(cliente);
    }

    public boolean registrar(SesionFotografica sesion) {
        return sesionDAO.insertar(sesion);
    }

    public SesionFotografica buscarPorCodigo(String codigo) {
        return sesionDAO.buscarPorCodigo(codigo);
    }

    public List<SesionFotografica> obtenerTodas() {
        return sesionDAO.listarTodas();
    }

    public boolean actualizar(SesionFotografica sesion) {
        return sesionDAO.actualizar(sesion);
    }

    public boolean eliminarPorCodigo(String codigo) {
        return sesionDAO.eliminarPorCodigo(codigo);
    }
}