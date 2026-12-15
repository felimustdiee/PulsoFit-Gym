package cl.duoc.pulsofit.model;

import java.time.LocalDate;

public class MembresiaPremium extends Membresia implements ConInvitados {

    public static final String TIPO = "PREMIUM";

    private int sesionesEntrenador;
    private boolean casilleroPersonal;

    public MembresiaPremium(String codigo, String sede, LocalDate fechaInicio, int duracionMeses,
                            String estado, Socio socio, int sesionesEntrenador, boolean casilleroPersonal) {
        super(codigo, sede, fechaInicio, duracionMeses, estado, socio);
        setSesionesEntrenador(sesionesEntrenador);
        setCasilleroPersonal(casilleroPersonal);
    }

    @Override
    public int calcularCostoMensual() {
        int costo = 35000 + (12000 * sesionesEntrenador);
        if (casilleroPersonal) {
            costo += 4000;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int invitadosPorMes() {
        return 4;
    }

    public int getSesionesEntrenador() {
        return sesionesEntrenador;
    }

    public void setSesionesEntrenador(int sesionesEntrenador) {
        if (sesionesEntrenador < 1 || sesionesEntrenador > 8) {
            throw new IllegalArgumentException("Las sesiones con entrenador al mes deben estar entre 1 y 8.");
        }
        this.sesionesEntrenador = sesionesEntrenador;
    }

    public boolean isCasilleroPersonal() {
        return casilleroPersonal;
    }

    public void setCasilleroPersonal(boolean casilleroPersonal) {
        this.casilleroPersonal = casilleroPersonal;
    }
}
