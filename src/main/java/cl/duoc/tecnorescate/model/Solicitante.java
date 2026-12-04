package cl.duoc.tecnorescate.model;

public class Solicitante {
    private String codigo;
    private String nombre;
    private String correo;

    public Solicitante(String codigo, String nombre, String correo) {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("^ENT-\\d{4}$")) {
            throw new IllegalArgumentException("El código del solicitante debe tener el formato ENT-0001.");
        }
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del solicitante no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("El correo del solicitante debe tener un formato válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}