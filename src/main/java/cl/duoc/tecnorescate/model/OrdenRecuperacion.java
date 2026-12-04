package cl.duoc.tecnorescate.model;

public abstract class OrdenRecuperacion implements Resumible {
    private String codigo;
    private String descripcion;
    private int cantidadEquipos;
    private String estado;
    private Solicitante solicitante;

    public OrdenRecuperacion(String codigo, String descripcion, int cantidadEquipos, String estado, Solicitante solicitante) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadEquipos(cantidadEquipos);
        setEstado(estado == null || estado.isBlank() ? "Pendiente" : estado);
        setSolicitante(solicitante);
    }

    public abstract int calcularValor();

    public abstract String getTipo();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("^REC-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener el formato REC-0001.");
        }
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadEquipos() {
        return cantidadEquipos;
    }

    public void setCantidadEquipos(int cantidadEquipos) {
        if (cantidadEquipos < 1 || cantidadEquipos > 100) {
            throw new IllegalArgumentException("La cantidad de equipos debe estar entre 1 y 100.");
        }
        this.cantidadEquipos = cantidadEquipos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || (!estado.equals("Pendiente") && !estado.equals("En proceso") && !estado.equals("Finalizada"))) {
            throw new IllegalArgumentException("Estado inválido. Debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Solicitante solicitante) {
        if (solicitante == null) {
            throw new IllegalArgumentException("Toda solicitud debe estar asociada a un solicitante.");
        }
        this.solicitante = solicitante;
    }

    public String getNombreSolicitante() {
        return solicitante.getNombre();
    }
}