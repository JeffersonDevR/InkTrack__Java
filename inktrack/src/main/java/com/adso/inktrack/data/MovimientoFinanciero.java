package ModuloFinanzas;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MovimientoFinanciero {

    private double monto;
    private String descripcion;
    private String fecha;

    public MovimientoFinanciero(double monto, String descripcion, String fecha) {
        this.monto = monto;
        this.descripcion = descripcion;

        // Lógica de fecha vacía igual a Python
        if (fecha == null || fecha.trim().isEmpty()) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            this.fecha = LocalDateTime.now().format(dtf);
        } else {
            this.fecha = fecha;
        }
    }

    // --- Getters ---
    public double getMonto() { return monto; }
    public String getDescripcion() { return descripcion; }
    public String getFecha() { return fecha; }

    // --- Setters ---
    public void setMonto(String nuevoMontoStr) {
        try {
            double val = Double.parseDouble(nuevoMontoStr);
            if (val > 0) {
                this.monto = val;
                System.out.println("Monto actualizado.");
            } else {
                System.out.println("Error: El monto debe ser positivo.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Ingrese un número válido.");
        }
    }

    public void setDescripcion(String nuevaDesc) {
        if (nuevaDesc != null && !nuevaDesc.isEmpty()) {
            this.descripcion = nuevaDesc;
            System.out.println("Descripción actualizada.");
        }
    }

    // "Polimorfismo" manual
    public String getTipo() {
        return "Movimiento General";
    }

    // toString (equivalente a __str__)
    public String toString() {
        // Formato de moneda simple con 2 decimales
        return String.format("[%s] $%,.2f - %s", fecha, monto, descripcion);
    }
}