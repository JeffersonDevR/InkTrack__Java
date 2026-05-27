package com.adso.inktrack.domain.service;
import com.adso.inktrack.domain.model.Pedido;
import com.adso.inktrack.domain.model.Proveedor;
import java.util.ArrayList;
import java.util.List;

public class GestionProveedores {

    private List<Proveedor> listaProveedores;

    public GestionProveedores() {
        this.listaProveedores = new ArrayList<>();
    }

    public void agregarProveedor(String nit, String nombre, String direccion, String telefono, String email, String diaVisita) {
        String nuevoId = "PROV-" + (this.listaProveedores.size() + 1);
        Proveedor nuevoProveedor = new Proveedor(nuevoId, nit, nombre, direccion, telefono, email, diaVisita);
        this.listaProveedores.add(nuevoProveedor);
        System.out.println("¡Proveedor '" + nombre + "' agregado con éxito!");
    }

    public Proveedor buscarProveedorPorNombre(String nombreBuscar) {
        for (Proveedor prov : this.listaProveedores) {
            if (prov.getNombre().equalsIgnoreCase(nombreBuscar)) {
                System.out.println("Proveedor encontrado:");
                System.out.println(prov);
                return prov;
            }
        }
        System.out.println("Error: No se encontró un proveedor con el nombre '" + nombreBuscar + "'.");
        return null;
    }

    public void mostrarTodos() {
        if (this.listaProveedores.isEmpty()) {
            System.out.println("No hay proveedores registrados.");
            return;
        }
        System.out.println("--- Lista de Proveedores Registrados ---");
        for (Proveedor prov : this.listaProveedores) {
            System.out.println(prov);
        }
    }

    public void eliminarProveedor(String nombreBuscar) {
        boolean eliminado = this.listaProveedores.removeIf(p -> p.getNombre().equalsIgnoreCase(nombreBuscar));

        if (eliminado) {
            System.out.println("¡Proveedor '" + nombreBuscar + "' eliminado con éxito!");
        } else {
            System.out.println("Error: No se encontró un proveedor con el nombre '" + nombreBuscar + "'.");
        }
    }

    public boolean realizarPedido(String nombreProveedor, List<String> listaProductos) {
        Proveedor prov = buscarProveedorPorNombre(nombreProveedor);
        if (prov != null) {
            String resumenPedido = String.join(", ", listaProductos);
            prov.registrarPedido(resumenPedido);
            System.out.println("Pedido registrado exitosamente a " + prov.getNombre() + ": " + resumenPedido);
            return true;
        }
        return false;
    }

    public void mostrarHistorialDeProveedor(String nombreProveedor) {
        Proveedor prov = buscarProveedorPorNombre(nombreProveedor);
        if (prov != null) {
            List<Pedido> historial = prov.getHistorialCompleto();
            if (historial.isEmpty()) {
                System.out.println("El proveedor '" + prov.getNombre() + "' no tiene pedidos registrados.");
            } else {
                System.out.println("\n=== Historial de Pedidos de " + prov.getNombre() + " ===");
                for (int i = 0; i < historial.size(); i++) {
                    System.out.println(" " + (i + 1) + ". " + historial.get(i).toString());
                }
            }
        }
    }

    public void actualizarEstadoPedidoProveedor(String nombreProveedor, String numeroPedido, String nuevoEstado) {
        Proveedor prov = buscarProveedorPorNombre(nombreProveedor);
        if (prov != null) {
            try {
                int indice = Integer.parseInt(numeroPedido) - 1;
                if (prov.actualizarEstadoPedido(indice, nuevoEstado)) {
                    System.out.println("Estado del pedido #" + numeroPedido + " actualizado a '" + nuevoEstado + "'.");
                } else {
                    System.out.println("Error: Número de pedido inválido.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Debe ingresar un número válido.");
            }
        }
    }
}