package cl.duoc.pulsofit.model;

import java.time.LocalDate;
import java.util.List;

public class MembresiaBasica extends Membresia {

    public static final String TIPO = "BASICA";
    public static final List<String> HORARIOS_VALIDOS = List.of("Mañana", "Tarde");

    private String horarioAcceso;
    private int clasesGrupales;

    public MembresiaBasica(String codigo, String sede, LocalDate fechaInicio, int duracionMeses,
                           String estado, Socio socio, String horarioAcceso, int clasesGrupales) {
        super(codigo, sede, fechaInicio, duracionMeses, estado, socio);
        setHorarioAcceso(horarioAcceso);
        setClasesGrupales(clasesGrupales);
    }

    @Override
    public int calcularCostoMensual() {
        return 19000 + (2500 * clasesGrupales);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public String getHorarioAcceso() {
        return horarioAcceso;
    }

    public void setHorarioAcceso(String horarioAcceso) {
        if (horarioAcceso == null || !HORARIOS_VALIDOS.contains(horarioAcceso)) {
            throw new IllegalArgumentException("Seleccione un horario de acceso válido (Mañana o Tarde).");
        }
        this.horarioAcceso = horarioAcceso;
    }

    public int getClasesGrupales() {
        return clasesGrupales;
    }

    public void setClasesGrupales(int clasesGrupales) {
        if (clasesGrupales < 0 || clasesGrupales > 8) {
            throw new IllegalArgumentException("Las clases grupales al mes deben estar entre 0 y 8.");
        }
        this.clasesGrupales = clasesGrupales;
    }
}
