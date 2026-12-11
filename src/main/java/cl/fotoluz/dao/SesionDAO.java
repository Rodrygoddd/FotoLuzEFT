package cl.fotoluz.dao;

import cl.fotoluz.model.Cliente;
import cl.fotoluz.model.SesionFotografica;
import java.util.List;

public interface SesionDAO {
    boolean guardarClienteSiNoExiste(Cliente cliente);
    boolean insertar(SesionFotografica sesion);
    SesionFotografica buscarPorCodigo(String codigo);
    List<SesionFotografica> listarTodas();
    boolean actualizar(SesionFotografica sesion);
    boolean eliminarPorCodigo(String codigo);
}