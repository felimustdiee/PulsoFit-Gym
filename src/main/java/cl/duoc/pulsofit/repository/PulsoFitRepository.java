package cl.duoc.pulsofit.repository;

import cl.duoc.pulsofit.dao.MembresiaDAO;
import cl.duoc.pulsofit.dao.PersistenciaException;
import cl.duoc.pulsofit.dao.SocioDAO;
import cl.duoc.pulsofit.model.Membresia;
import cl.duoc.pulsofit.model.Socio;

import java.util.List;

public class PulsoFitRepository {

    private final MembresiaDAO membresiaDAO;
    private final SocioDAO socioDAO;

    public PulsoFitRepository(MembresiaDAO membresiaDAO, SocioDAO socioDAO) {
        this.membresiaDAO = membresiaDAO;
        this.socioDAO = socioDAO;
    }

    public List<Membresia> obtenerMembresias() throws PersistenciaException {
        return membresiaDAO.listarTodas();
    }

    public boolean registrarMembresia(Membresia membresia) throws PersistenciaException {
        if (membresiaDAO.existeCodigo(membresia.getCodigo())) {
            throw new PersistenciaException("Ya existe una membresía registrada con el código " + membresia.getCodigo() + ".");
        }
        return membresiaDAO.guardar(membresia);
    }

    public boolean actualizarMembresia(Membresia membresia) throws PersistenciaException {
        return membresiaDAO.actualizar(membresia);
    }

    public boolean eliminarMembresia(String codigo) throws PersistenciaException {
        return membresiaDAO.eliminar(codigo);
    }

    public List<Socio> obtenerSocios() throws PersistenciaException {
        return socioDAO.listarTodos();
    }

    public Socio buscarSocioPorRut(String rut) throws PersistenciaException {
        return socioDAO.buscarPorRut(rut);
    }

    public boolean registrarSocio(Socio socio) throws PersistenciaException {
        if (socioDAO.buscarPorRut(socio.getRut()) != null) {
            throw new PersistenciaException("Ya existe un socio registrado con el RUT " + socio.getRut() + ".");
        }
        return socioDAO.guardar(socio);
    }
}
