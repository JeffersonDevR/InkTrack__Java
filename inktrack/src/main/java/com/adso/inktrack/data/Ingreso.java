package ModuloFinanzas;

public class Ingreso extends MovimientoFinanciero {

    private String origen;

    public Ingreso(double monto, String descripcion, String origen, String fecha) {
        super(monto, descripcion, fecha);
        this.origen = origen;
    }

    public String getOrigen() { return origen; }

    public void setOrigen(String nuevoOrigen) {
        if (nuevoOrigen != null && !nuevoOrigen.isEmpty()) {
            this.origen = nuevoOrigen;
        }
    }

    // Sobrescritura de método sin @Override
    public String getTipo() {
        return "Ingreso";
    }

    public String toString() {
        String base = super.toString();
        return base + " (Tipo: " + getTipo() + " | Origen: " + getOrigen() + ")";
    }
}