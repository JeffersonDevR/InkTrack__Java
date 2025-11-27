package ModuloProveedores;

public class Pedido {
    private String descripcion;
    private String estado;

    public Pedido(String descripcion, String estado) {
        this.descripcion = descripcion;
        this.estado = estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Método toString sin la anotación @Override
    public String toString() {
        return "[" + estado + "] - " + descripcion;
    }
}
