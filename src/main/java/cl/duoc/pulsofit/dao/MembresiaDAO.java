package cl.duoc.pulsofit.dao;

import cl.duoc.pulsofit.model.Membresia;
import java.util.List;

public interface MembresiaDAO {
    List<Membresia> listarTodas() throws PersistenciaException;
    boolean guardar(Membresia membresia) throws PersistenciaException;
    boolean actualizar(Membresia membresia) throws PersistenciaException;
    boolean eliminar(String codigo) throws PersistenciaException;
    boolean existeCodigo(String codigo) throws PersistenciaException;
}
