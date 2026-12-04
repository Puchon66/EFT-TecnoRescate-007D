package cl.duoc.tecnorescate.model;

public class RecuperacionMemoria extends OrdenRecuperacion {
    private String medio;
    private String entrega;

    public RecuperacionMemoria(String codigo, String descripcion, int cantidadEquipos, String estado,
                               Solicitante solicitante, String medio, String entrega) {
        super(codigo, descripcion, cantidadEquipos, estado, solicitante);
        setMedio(medio);
        setEntrega(entrega);
    }

    @Override
    public int calcularValor() {
        int tarifaMedio = medio.equals("SD") ? 3500 : 2000;
        int recargoEntrega = entrega.equals("copia física") ? 500 : 0;
        return getCantidadEquipos() * (tarifaMedio + recargoEntrega);
    }

    @Override
    public String getTipo() {
        return "RecuperacionMemoria";
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s] Memoria (%d equipos, %s, entrega %s) - Cliente: %s - Total: $%d",
                getCodigo(), getCantidadEquipos(), medio, entrega, getSolicitante().getNombre(), calcularValor());
    }

    public String getMedio() {
        return medio;
    }

    public void setMedio(String medio) {
        if (medio == null || (!medio.equals("USB") && !medio.equals("SD"))) {
            throw new IllegalArgumentException("El medio debe ser USB o SD.");
        }
        this.medio = medio;
    }

    public String getEntrega() {
        return entrega;
    }

    public void setEntrega(String entrega) {
        if (entrega == null || (!entrega.equals("digital") && !entrega.equals("copia física"))) {
            throw new IllegalArgumentException("La entrega debe ser digital o copia física.");
        }
        this.entrega = entrega;
    }
}