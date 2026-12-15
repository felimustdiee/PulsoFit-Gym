package cl.duoc.pulsofit.model;

import java.time.LocalDate;
import java.util.List;

public abstract class Membresia {

    public static final String ESTADO_PENDIENTE = "Pendiente de pago";
    public static final String ESTADO_ACTIVA = "Activa";
    public static final String ESTADO_VENCIDA = "Vencida";

    public static final List<String> ESTADOS_VALIDOS = List.of(
            ESTADO_PENDIENTE, ESTADO_ACTIVA, ESTADO_VENCIDA
    );

    public static final List<String> SEDES_VALIDAS = List.of(
            "Norte", "Centro", "Sur"
    );

    private String codigo;
    private String sede;
    private LocalDate fechaInicio;
    private int duracionMeses;
    private String estado;
    private Socio socio;

    protected Membresia(String codigo, String sede, LocalDate fechaInicio, int duracionMeses, String estado, Socio socio) {
        setCodigo(codigo);
        setSede(sede);
        setFechaInicio(fechaInicio);
        setDuracionMeses(duracionMeses);
        setEstado(estado);
        setSocio(socio);
    }

    public abstract int calcularCostoMensual();
    public abstract String getTipo();

    public int calcularCostoTotal() {
        return calcularCostoMensual() * duracionMeses;
    }

    public int calcularCostoTotal(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        int total = calcularCostoTotal();
        return (int) Math.round(total * (1.0 - porcentajeDescuento / 100.0));
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de membresía es obligatorio.");
        }
        String limpio = codigo.trim().toUpperCase();
        char prefijoEsperado = getTipo().charAt(0);
        if (!limpio.matches("^[BPF]-[0-9]{4}$") || limpio.charAt(0) != prefijoEsperado) {
            throw new IllegalArgumentException(
                    "El código debe tener formato " + prefijoEsperado + "-0000 según el tipo seleccionado."
            );
        }
        this.codigo = limpio;
    }

    public String getSede() {
        return sede;
    }

    public void setSede(String sede) {
        if (sede == null || !SEDES_VALIDAS.contains(sede)) {
            throw new IllegalArgumentException("Debe seleccionar una sede válida (Norte, Centro o Sur).");
        }
        this.sede = sede;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        if (fechaInicio == null) {
            throw new IllegalArgumentException("La fecha de inicio es obligatoria.");
        }
        this.fechaInicio = fechaInicio;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        if (duracionMeses < 1 || duracionMeses > 12) {
            throw new IllegalArgumentException("La duración debe estar entre 1 y 12 meses.");
        }
        this.duracionMeses = duracionMeses;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException("El estado seleccionado no es válido.");
        }
        this.estado = estado;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        if (socio == null) {
            throw new IllegalArgumentException("Debe asociar un socio a la membresía.");
        }
        this.socio = socio;
    }

    public String getSocioDescripcion() {
        return socio != null ? socio.getNombreCompleto() + " (" + socio.getRut() + ")" : "";
    }
}
