package cl.duoc.pulsofit.dao;

import cl.duoc.pulsofit.model.Socio;
import java.util.List;

public interface SocioDAO {
    List<Socio> listarTodos() throws PersistenciaException;
    Socio buscarPorRut(String rut) throws PersistenciaException;
    boolean guardar(Socio socio) throws PersistenciaException;
}
