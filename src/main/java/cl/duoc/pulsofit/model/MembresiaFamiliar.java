package cl.duoc.pulsofit.model;

import java.time.LocalDate;

public class MembresiaFamiliar extends Membresia implements ConInvitados {

    public static final String TIPO = "FAMILIAR";

    private int cantidadIntegrantes;
    private boolean salaJuegos;

    public MembresiaFamiliar(String codigo, String sede, LocalDate fechaInicio, int duracionMeses,
                             String estado, Socio socio, int cantidadIntegrantes, boolean salaJuegos) {
        super(codigo, sede, fechaInicio, duracionMeses, estado, socio);
        setCantidadIntegrantes(cantidadIntegrantes);
        setSalaJuegos(salaJuegos);
    }

    @Override
    public int calcularCostoMensual() {
        int costo = 30000 + (15000 * (cantidadIntegrantes - 1));
        if (salaJuegos) {
            costo += 5000;
        }
        return costo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int invitadosPorMes() {
        return cantidadIntegrantes;
    }

    public int getCantidadIntegrantes() {
        return cantidadIntegrantes;
    }

    public void setCantidadIntegrantes(int cantidadIntegrantes) {
        if (cantidadIntegrantes < 2 || cantidadIntegrantes > 5) {
            throw new IllegalArgumentException("La cantidad de integrantes debe estar entre 2 y 5.");
        }
        this.cantidadIntegrantes = cantidadIntegrantes;
    }

    public boolean isSalaJuegos() {
        return salaJuegos;
    }

    public void setSalaJuegos(boolean salaJuegos) {
        this.salaJuegos = salaJuegos;
    }
}
