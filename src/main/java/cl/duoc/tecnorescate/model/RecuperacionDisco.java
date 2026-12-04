package cl.duoc.tecnorescate.model;

public class RecuperacionDisco extends OrdenRecuperacion {
    private int gigabytes;
    private String prioridad;

    public RecuperacionDisco(String codigo, String descripcion, int cantidadEquipos, String estado,
                             Solicitante solicitante, int gigabytes, String prioridad) {
        super(codigo, descripcion, cantidadEquipos, estado, solicitante);
        setGigabytes(gigabytes);
        setPrioridad(prioridad);
    }

    @Override
    public int calcularValor() {
        int tarifa = prioridad.equals("urgente") ? 150 : 50;
        return getCantidadEquipos() * gigabytes * tarifa;
    }

    @Override
    public String getTipo() {
        return "RecuperacionDisco";
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s] Disco (%d equipos, %d GB, prioridad %s) - Cliente: %s - Total: $%d",
                getCodigo(), getCantidadEquipos(), gigabytes, prioridad, getSolicitante().getNombre(), calcularValor());
    }

    public int getGigabytes() {
        return gigabytes;
    }

    public void setGigabytes(int gigabytes) {
        if (gigabytes < 1 || gigabytes > 500) {
            throw new IllegalArgumentException("Los gigabytes deben estar entre 1 y 500.");
        }
        this.gigabytes = gigabytes;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        if (prioridad == null || (!prioridad.equals("normal") && !prioridad.equals("urgente"))) {
            throw new IllegalArgumentException("La prioridad debe ser normal o urgente.");
        }
        this.prioridad = prioridad;
    }
}