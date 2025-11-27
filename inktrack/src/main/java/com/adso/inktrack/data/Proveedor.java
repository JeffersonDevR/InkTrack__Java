package ModuloProveedores;

import java.util.ArrayList;
import java.util.List;

public class Proveedor {

    private String idProveedor;
    private String nit;
    private String nombre;
    private String direccion;
    private String telefono;
    private String email;
    private List<String> productosSuministra;
    private String diaVisita;
    private List<Pedido> historialPedidos;

    public Proveedor(String idProveedor, String nit, String nombre, String direccion, String telefono, String email, String diaVisita) {
        this.idProveedor = idProveedor;
        this.nit = nit;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.diaVisita = diaVisita;
        this.productosSuministra = new ArrayList<>();
        this.historialPedidos = new ArrayList<>();
    }

    // Getters
    public String getId() { return idProveedor; }
    public String getNit() { return nit; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
    public String getEmail() { return email; }
    public String getDiaVisita() { return diaVisita; }

    // Setters con validaciones
    public void setNit(String nuevoNit) {
        if (nuevoNit == null || nuevoNit.trim().isEmpty()) {
            System.out.println("Error: El NIT no puede estar vacío.");
        } else {
            this.nit = nuevoNit;
            System.out.println("NIT del ID " + getId() + " actualizado.");
        }
    }

    public void setNombre(String nuevoNombre) {
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            System.out.println("Error: El nombre no puede estar vacío.");
        } else {
            this.nombre = nuevoNombre;
            System.out.println("Nombre del ID " + getId() + " actualizado.");
        }
    }

    public void setDireccion(String nuevaDireccion) {
        if (nuevaDireccion == null || nuevaDireccion.trim().isEmpty()) {
            System.out.println("Error: La dirección no puede estar vacía.");
        } else {
            this.direccion = nuevaDireccion;
            System.out.println("Dirección del ID " + getId() + " actualizada.");
        }
    }

    public void setTelefono(String nuevoTelefono) {
        if (nuevoTelefono == null || !nuevoTelefono.matches("\\d+")) {
            System.out.println("Error: El teléfono debe contener solo números.");
        } else {
            this.telefono = nuevoTelefono;
            System.out.println("Teléfono del ID " + getId() + " actualizado.");
        }
    }

    public void setEmail(String nuevoEmail) {
        if (nuevoEmail == null || !nuevoEmail.contains("@") || !nuevoEmail.contains(".")) {
            System.out.println("Error: El email no es válido.");
        } else {
            this.email = nuevoEmail;
            System.out.println("Email del ID " + getId() + " actualizado.");
        }
    }

    public void agregarProducto(String nombreProducto) {
        this.productosSuministra.add(nombreProducto);
        System.out.println("Producto '" + nombreProducto + "' añadido al proveedor " + getNombre() + ".");
    }

    public void eliminarProducto(String nombreProducto) {
        if (this.productosSuministra.contains(nombreProducto)) {
            this.productosSuministra.remove(nombreProducto);
            System.out.println("Producto '" + nombreProducto + "' eliminado del proveedor " + getNombre() + ".");
        } else {
            System.out.println("Error: El producto '" + nombreProducto + "' no está asociado al proveedor " + getNombre() + ".");
        }
    }

    // Métodos para el historial
    public void registrarPedido(String pedidoTexto) {
        Pedido nuevoPedido = new Pedido(pedidoTexto, "Pendiente");
        this.historialPedidos.add(nuevoPedido);
    }

    public List<Pedido> getHistorialCompleto() {
        return this.historialPedidos;
    }

    public boolean actualizarEstadoPedido(int indice, String nuevoEstado) {
        if (indice >= 0 && indice < this.historialPedidos.size()) {
            this.historialPedidos.get(indice).setEstado(nuevoEstado);
            return true;
        }
        return false;
    }

    // Método toString sin @Override
    public String toString() {
        return "Proveedor: " + getNombre() + " (NIT: " + getNit() + ", Dir: " + getDireccion() +
                ", Tel: " + getTelefono() + ", Email: " + getEmail() + ", Visita: " + getDiaVisita() + ")";
    }
}